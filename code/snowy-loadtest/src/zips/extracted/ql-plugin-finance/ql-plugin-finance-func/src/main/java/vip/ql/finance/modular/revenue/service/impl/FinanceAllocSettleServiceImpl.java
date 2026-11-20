/**
 * 青蓝集团3.0系统开发 **/

package vip.ql.finance.modular.revenue.service.impl;



import cn.hutool.core.date.DateUtil;

import cn.hutool.core.util.ObjectUtil;

import cn.hutool.core.util.StrUtil;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Lazy;

import org.springframework.scheduling.annotation.Scheduled;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Propagation;

import org.springframework.transaction.annotation.Transactional;

import vip.ql.legacy.sync.fund.persist.LegacyFundExitHook;
import vip.ql.biz.modular.investment.entity.BizRole;

import vip.ql.biz.modular.investment.mapper.BizRoleMapper;

import vip.ql.common.exception.CommonException;

import vip.ql.finance.modular.commissionadjust.service.FinanceCommissionAdjustService;

import vip.ql.finance.modular.revenue.enums.FinanceRevenueTypeEnum;

import vip.ql.finance.modular.revenue.service.FinanceAllocSettleService;

import vip.ql.finance.modular.currency.service.FinanceCurrencyAccountService;
import vip.ql.finance.modular.roleaccount.enums.FinanceRoleFlowSceneEnum;

import vip.ql.finance.modular.roleaccount.entity.FinanceRoleAccount;

import vip.ql.finance.modular.roleaccount.service.FinanceRoleAccountService;

import vip.ql.finance.modular.roleaccount.service.FinanceRoleResolveService;

import vip.ql.finance.modular.todo.enums.FinanceTodoSourceTypeEnum;

import vip.ql.finance.modular.todo.service.FinanceTodoService;

import vip.ql.order.api.OrderApi;

import vip.ql.order.modular.business.entity.ShopOrderAllocDetail;

import vip.ql.order.modular.manage.entity.ShopOrder;



import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Date;



/**
 * 财务分佣Settle服务实现
 *
 * @author lyq
 */
@Slf4j
@Service

public class FinanceAllocSettleServiceImpl implements FinanceAllocSettleService {

    private static final String BIZ_TYPE_ORDER_ALLOC_REVERSAL = "ORDER_ALLOC_REVERSAL";
    private static final String SETTLE_LOCK_NAME = "finance_alloc_auto_settle";

    /** 每分钟扫描已过冷静期的商城佣金，单条失败互不影响并进入原有待办/重试流程。 */
    @Scheduled(cron = "0 * * * * *")
    public void settleDueDetails() {
        try (Connection lockConnection = dataSource.getConnection()) {
            if (!acquireSettleLock(lockConnection)) {
                log.info("商城佣金入账已有实例执行，本次跳过");
                return;
            }
            try {
                for (ShopOrderAllocDetail detail : orderApi.listDuePendingAllocDetails(new Date())) {
                    if ("SHAREHOLDER".equals(detail.getRoleCode()) || "COFOUNDER".equals(detail.getRoleCode())) {
                        continue;
                    }
                    if (isStationOrWarehouseAwaitingReceipt(detail)) {
                        continue;
                    }
                    try {
                        self.settleDetail(detail.getId(), "佣金冷静期结束自动结算", false);
                    } catch (Exception ignored) {
                        // settleDetail 已负责记录失败原因及财务待办。
                    }
                }
            } finally {
                releaseSettleLock(lockConnection);
            }
        } catch (Exception e) {
            log.error("商城佣金到期入账失败", e);
        }
    }



    @Resource

    private OrderApi orderApi;



    @Resource

    private FinanceRoleResolveService financeRoleResolveService;



    @Resource

    private FinanceRoleAccountService financeRoleAccountService;

    @Resource
    private FinanceCurrencyAccountService financeCurrencyAccountService;



    @Resource

    private BizRoleMapper bizRoleMapper;



    @Lazy

    @Resource

    private FinanceTodoService financeTodoService;



    @Lazy

    @Resource

    private FinanceAllocSettleServiceImpl self;

    @Resource
    private DataSource dataSource;

    @Resource
    private ObjectProvider<LegacyFundExitHook> legacyFundExit;



    /**
     * 分佣明细入账：PENDING 才入，已入账且流水在则幂等返回，重试只接受 FAILED。
     */
    @Transactional(rollbackFor = Exception.class)

    @Override

    public void settleDetail(Long detailId, String remark, boolean fromRetry) {

        ShopOrderAllocDetail detail = orderApi.getAllocDetailById(detailId);

        if (detail == null) {

            throw new CommonException("分账明细不存在，id值为：{}", detailId);

        }

        String status = detail.getSettleStatus();

        if (fromRetry) {

            if (!"FAILED".equals(status)) {

                throw new CommonException("该记录非入账失败状态，无法重试");

            }

        } else if ("SETTLED".equals(status)) {

            // 已入账但流水缺失时继续补入，避免漏账
            if (financeRoleAccountService.existsFlow(BIZ_TYPE_ORDER_ALLOC, String.valueOf(detail.getId()))) {

                return;

            }

        } else if (!"PENDING".equals(status)) {

            throw new CommonException("该记录非待入账状态，无法确认入账");

        }

        if (isStationOrWarehouseAwaitingReceipt(detail)) {
            return;
        }



        BigDecimal amount = ObjectUtil.defaultIfNull(detail.getAllocAmount(), BigDecimal.ZERO);

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {

            // 0 元明细只改状态，不写资金流水
            markSettled(detail, remark);

            return;

        }



        if (financeRoleAccountService.existsFlow(BIZ_TYPE_ORDER_ALLOC, String.valueOf(detail.getId()))) {

            // 流水已在，只把明细标成已入账
            markSettled(detail, remark);

            return;

        }



        Long roleId = financeRoleResolveService.resolveRoleId(
                detail.getBeneficiaryUserId(),
                detail.getRoleCode());

        if (roleId == null) {
            if (isSignInCommission(detail)) {
                financeCurrencyAccountService.creditSubsidyGold(detail.getBeneficiaryUserId(), amount,
                        BIZ_TYPE_ORDER_ALLOC, String.valueOf(detail.getId()), flowRemark(detail, remark));
                markSettled(detail, remark);
                return;
            }
            // 找不到角色用独立事务打失败，避免把本次入账事务一起回滚
            self.markFailedInNewTx(detail.getId(), FAIL_REASON_NO_ROLE);

            throw new CommonException(FAIL_REASON_NO_ROLE);

        }



        BizRole role = bizRoleMapper.selectById(roleId);

        if (role == null) {

            self.markFailedInNewTx(detail.getId(), FAIL_REASON_NO_ROLE);

            throw new CommonException(FAIL_REASON_NO_ROLE);

        }



        financeRoleAccountService.ensureAccount(role);

        String flowRemark = flowRemark(detail, remark);
        if (isSignInCommission(detail)) {
            financeRoleAccountService.creditSubsidyGoldIfAbsent(roleId, amount, FinanceRoleFlowSceneEnum.SETTLE.getValue(),
                    BIZ_TYPE_ORDER_ALLOC, String.valueOf(detail.getId()), flowRemark);
        } else {
            financeRoleAccountService.creditIfAbsent(roleId, amount, FinanceRoleFlowSceneEnum.SETTLE.getValue(),
                    BIZ_TYPE_ORDER_ALLOC, String.valueOf(detail.getId()), flowRemark);
        }

        markSettled(detail, remark);

        financeTodoService.resolveBySource(FinanceTodoSourceTypeEnum.REVENUE_FAIL.getValue(), detailId);

        LegacyFundExitHook hook = legacyFundExit == null ? null : legacyFundExit.getIfAvailable();
        if (hook != null) {
            hook.pause(detail.getBeneficiaryUserId(), "COMMISSION", String.valueOf(detail.getId()));
        }

    }

    /**
     * 已入账分佣冲正：补/扣佣金不回扣，其余（含首单抽奖）扣回角色账户。
     * 首单抽奖同样入过角色账户，不冲正会造成退款后资金漏损；「不进分润看板」由统计侧按
     * revenueType 排除实现，不依赖此处跳过。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void reverseSettledDetail(Long detailId, String reason) {
        ShopOrderAllocDetail detail = orderApi.getAllocDetailById(detailId);
        if (detail == null || "REVERSED".equals(detail.getSettleStatus())) {
            return;
        }
        // 补/扣佣金独立于原分佣，退款冲正不得回扣或改状态
        if (FinanceCommissionAdjustService.BIZ_TYPE.equals(detail.getRevenueType())) {
            return;
        }
        if (!"SETTLED".equals(detail.getSettleStatus())) {
            throw new CommonException("该记录非已入账状态，无法冲正");
        }
        Long roleId = financeRoleResolveService.resolveRoleId(
                detail.getBeneficiaryUserId(),
                detail.getRoleCode());
        if (roleId == null) {
            throw new CommonException(FAIL_REASON_NO_ROLE);
        }
        BigDecimal amount = ObjectUtil.defaultIfNull(detail.getAllocAmount(), BigDecimal.ZERO);
        if (amount.compareTo(BigDecimal.ZERO) > 0) {
            clawback(detail, roleId, amount, String.valueOf(detail.getId()), StrUtil.blankToDefault(reason, "订单退款冲正"));
        }
        detail.setSettleStatus("REVERSED");
        detail.setFailReason(StrUtil.blankToDefault(reason, "订单退款冲正"));
        detail.setRemark("订单退款，已入账收益冲正");
        detail.setUpdateTime(new Date());
        orderApi.updateAllocDetail(detail);
    }

    /**
     * 部分退款冲正一部分：扣回角色账户并调低明细金额，之后整单冲正只扣剩下的。
     * 业务键为 明细ID:bizKey，已扣过则整步跳过，防止重复调低金额。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void reverseSettledPart(Long detailId, BigDecimal amount, String bizKey, String reason) {
        ShopOrderAllocDetail detail = orderApi.getAllocDetailById(detailId);
        if (detail == null || !"SETTLED".equals(detail.getSettleStatus())
                || FinanceCommissionAdjustService.BIZ_TYPE.equals(detail.getRevenueType())) {
            return;
        }
        BigDecimal current = ObjectUtil.defaultIfNull(detail.getAllocAmount(), BigDecimal.ZERO);
        BigDecimal part = ObjectUtil.defaultIfNull(amount, BigDecimal.ZERO).min(current);
        String bizId = detail.getId() + ":" + bizKey;
        if (part.compareTo(BigDecimal.ZERO) <= 0
                || financeRoleAccountService.existsFlow(BIZ_TYPE_ORDER_ALLOC_REVERSAL, bizId)) {
            return;
        }
        Long roleId = financeRoleResolveService.resolveRoleId(detail.getBeneficiaryUserId(), detail.getRoleCode());
        if (roleId == null && !isSignInCommission(detail)) {
            throw new CommonException(FAIL_REASON_NO_ROLE);
        }
        String text = StrUtil.blankToDefault(reason, "订单部分退款冲正");
        clawback(detail, roleId, part, bizId, text);
        detail.setAllocAmount(current.subtract(part));
        detail.setRemark(StrUtil.format("{}，冲正{}", text, part.toPlainString()));
        detail.setUpdateTime(new Date());
        orderApi.updateAllocDetail(detail);
    }

    /**
     * 冲正预判：不需扣款的情形一律视为可冲正，只在确实要扣款时比对角色账户余额。
     */
    @Override
    public boolean canReverseSettledDetail(Long detailId) {
        ShopOrderAllocDetail detail = orderApi.getAllocDetailById(detailId);
        if (detail == null || !"SETTLED".equals(detail.getSettleStatus())) {
            return true;
        }
        if (FinanceCommissionAdjustService.BIZ_TYPE.equals(detail.getRevenueType())) {
            return true;
        }
        BigDecimal amount = ObjectUtil.defaultIfNull(detail.getAllocAmount(), BigDecimal.ZERO);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return true;
        }
        // 已冲正过的业务键再冲正会被幂等跳过，不会真扣款
        if (financeRoleAccountService.existsFlow(BIZ_TYPE_ORDER_ALLOC_REVERSAL, String.valueOf(detail.getId()))) {
            return true;
        }
        Long roleId = financeRoleResolveService.resolveRoleId(
                detail.getBeneficiaryUserId(),
                detail.getRoleCode());
        if (roleId == null) {
            return isSignInCommission(detail)
                    && financeCurrencyAccountService.subsidyGoldBalance(detail.getBeneficiaryUserId()).compareTo(amount) >= 0;
        }
        FinanceRoleAccount account = financeRoleAccountService.getByRoleId(roleId);
        if (account == null) {
            return false;
        }
        BigDecimal available = isSignInCommission(detail) ? account.getSubsidyGold() : account.getBalance();
        return ObjectUtil.defaultIfNull(available, BigDecimal.ZERO).compareTo(amount) >= 0;
    }

    @Override
    public BigDecimal roleBalanceOfSettledDetail(Long detailId) {
        ShopOrderAllocDetail detail = orderApi.getAllocDetailById(detailId);
        if (detail == null || !"SETTLED".equals(detail.getSettleStatus())
                || FinanceCommissionAdjustService.BIZ_TYPE.equals(detail.getRevenueType())) {
            return BigDecimal.ZERO;
        }
        if (ObjectUtil.defaultIfNull(detail.getAllocAmount(), BigDecimal.ZERO).signum() <= 0) {
            return BigDecimal.ZERO;
        }
        Long roleId = financeRoleResolveService.resolveRoleId(detail.getBeneficiaryUserId(), detail.getRoleCode());
        if (roleId == null) {
            return BigDecimal.ZERO;
        }
        if (roleId == null) {
            return isSignInCommission(detail)
                    ? financeCurrencyAccountService.subsidyGoldBalance(detail.getBeneficiaryUserId())
                    : BigDecimal.ZERO;
        }
        FinanceRoleAccount account = financeRoleAccountService.getByRoleId(roleId);
        if (account == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal available = isSignInCommission(detail) ? account.getSubsidyGold() : account.getBalance();
        if (available == null || available.signum() < 0) {
            return BigDecimal.ZERO;
        }
        return available;
    }

    private void clawback(ShopOrderAllocDetail detail, Long roleId, BigDecimal amount, String bizId, String reason) {
        if (isSignInCommission(detail)) {
            if (roleId == null) {
                financeCurrencyAccountService.debitSubsidyGold(detail.getBeneficiaryUserId(), amount,
                        BIZ_TYPE_ORDER_ALLOC_REVERSAL, bizId, reason);
                return;
            }
            // 冲正走专用通道：同步回减 total_earned，避免「总收入」虚高（曾出现省代理总收入比可提现高 3.97）
            financeRoleAccountService.debitSubsidyGoldReversal(roleId, amount, FinanceRoleFlowSceneEnum.SETTLE.getValue(),
                    BIZ_TYPE_ORDER_ALLOC_REVERSAL, bizId, reason);
            return;
        }
        if (roleId == null) {
            throw new CommonException(FAIL_REASON_NO_ROLE);
        }
        financeRoleAccountService.debitReversal(roleId, amount, FinanceRoleFlowSceneEnum.SETTLE.getValue(),
                BIZ_TYPE_ORDER_ALLOC_REVERSAL, bizId, reason);
    }

    private static boolean isSignInCommission(ShopOrderAllocDetail detail) {
        return detail != null
                && FinanceRevenueTypeEnum.FIRST_ORDER_LOTTERY.getValue().equals(detail.getRevenueType());
    }

    private static String flowRemark(ShopOrderAllocDetail detail, String remark) {
        if (isSignInCommission(detail)) {
            return StrUtil.blankToDefault(remark, "签到佣金入账");
        }
        return StrUtil.blankToDefault(remark, "确认收货入账");
    }

    /**
     * 仓储中心、配送站佣金在买家确认收货前不入账。
     * 送达时已经写过计划时间的旧明细，也要等收货时间出现。
     */
    private boolean isStationOrWarehouseAwaitingReceipt(ShopOrderAllocDetail detail) {
        if (!isStationOrWarehouseCommission(detail)) {
            return false;
        }
        if (detail.getOrderId() == null) {
            return true;
        }
        ShopOrder order = orderApi.getById(detail.getOrderId());
        return order == null || order.getReceiptTime() == null;
    }

    private static boolean isStationOrWarehouseCommission(ShopOrderAllocDetail detail) {
        if (detail == null) {
            return false;
        }
        String revenueType = StrUtil.blankToDefault(detail.getRevenueType(), "");
        if (FinanceRevenueTypeEnum.DELIVERY_ORDER.getValue().equals(revenueType)
                || FinanceRevenueTypeEnum.DELIVERY_FEE.getValue().equals(revenueType)) {
            return true;
        }
        String roleCode = StrUtil.blankToDefault(detail.getRoleCode(), "");
        return "DELIVERY_STATION".equals(roleCode) || "WAREHOUSE".equals(roleCode);
    }

    /** 明细标已入账，并清掉失败原因和下次重试时间。 */
    private void markSettled(ShopOrderAllocDetail detail, String remark) {

        detail.setSettleStatus("SETTLED");

        detail.setFailReason(null);

        detail.setNextRetryTime(null);

        detail.setSettleAt(null);

        if (ObjectUtil.isNotEmpty(remark)) {

            detail.setRemark(remark);

        } else if (StrUtil.isBlank(detail.getRemark()) || "待收货结算".equals(detail.getRemark())

                || (detail.getRemark() != null && detail.getRemark().contains("待收货"))) {

            detail.setRemark("确认收货结算");

        }

        detail.setUpdateTime(new Date());

        orderApi.updateAllocDetail(detail);

    }



    /**
     * 新事务打失败标并推待办，调用方事务回滚也不丢失败记录。
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)

    public void markFailedInNewTx(Long detailId, String failReason) {

        ShopOrderAllocDetail detail = orderApi.getAllocDetailById(detailId);

        if (detail == null) {

            return;

        }

        detail.setSettleStatus("FAILED");

        detail.setFailReason(StrUtil.maxLength(StrUtil.blankToDefault(failReason, "未知错误"), 256));

        detail.setRetryCount(ObjectUtil.defaultIfNull(detail.getRetryCount(), 0) + 1);

        detail.setNextRetryTime(DateUtil.offsetMinute(new Date(), 30));

        detail.setUpdateTime(new Date());

        orderApi.updateAllocDetail(detail);

        financeTodoService.pushTodo(FinanceTodoSourceTypeEnum.REVENUE_FAIL.getValue(), detail.getId(),

                "入账失败：" + StrUtil.blankToDefault(failReason, "未知错误"));

    }

    /** MySQL GET_LOCK 互斥，0 秒超时拿不到就跳过本轮。 */
    private boolean acquireSettleLock(Connection connection) throws Exception {
        try (PreparedStatement statement = connection.prepareStatement("SELECT GET_LOCK(?, 0)")) {
            statement.setString(1, SETTLE_LOCK_NAME);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) == 1;
            }
        }
    }

    /** 释放入账锁，失败只打日志不抛回定时任务。 */
    private void releaseSettleLock(Connection connection) {
        try (PreparedStatement statement = connection.prepareStatement("SELECT RELEASE_LOCK(?)")) {
            statement.setString(1, SETTLE_LOCK_NAME);
            statement.executeQuery();
        } catch (Exception e) {
            log.warn("释放商城佣金入账锁失败", e);
        }
    }

}


