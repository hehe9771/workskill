/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.provider;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import vip.ql.legacy.sync.fund.persist.LegacyFundExitHook;
import vip.ql.member.api.MemberWalletApi;
import vip.ql.member.api.param.MemberBalanceLogQueryParam;
import vip.ql.member.api.param.MemberWalletChangeParam;
import vip.ql.member.api.param.MemberWalletFlowQueryParam;
import vip.ql.member.api.result.MemberAmountCountResult;
import vip.ql.member.api.result.MemberBalanceLogPageView;
import vip.ql.member.api.result.MemberBalanceLogView;
import vip.ql.member.api.result.MemberBalanceTransferPageView;
import vip.ql.member.api.result.MemberBalanceTransferView;
import vip.ql.member.api.result.MemberLogTableStats;
import vip.ql.member.api.result.MemberMonthAmountResult;
import vip.ql.member.api.result.MemberWalletFlowAggregateView;
import vip.ql.member.api.result.MemberWalletFlowView;
import vip.ql.member.api.result.MemberWalletSnapshot;
import vip.ql.member.modular.balance.entity.MemberBalanceLog;
import vip.ql.member.modular.balance.entity.MemberBalanceTransfer;
import vip.ql.member.modular.balance.mapper.MemberBalanceLogMapper;
import vip.ql.member.modular.balance.param.MemberBalanceAsyncTransferParam;
import vip.ql.member.modular.balance.param.MemberBalanceLogPageParam;
import vip.ql.member.modular.balance.param.MemberBalanceTransferPageParam;
import vip.ql.member.modular.balance.result.MemberBalanceLookupResult;
import vip.ql.member.modular.balance.result.MemberUserBalanceSummaryResult;
import vip.ql.member.modular.balance.service.MemberBalanceAsyncTransferService;
import vip.ql.member.modular.balance.service.MemberBalanceLogService;
import vip.ql.member.modular.balance.service.MemberBalanceTransferService;
import vip.ql.member.modular.balance.service.MemberClientGiftGuard;
import vip.ql.member.modular.rechargefund.service.MemberRechargeFundLogService;
import vip.ql.member.modular.rechargefund.service.MemberRechargeFundService;
import vip.ql.member.modular.refundfund.service.MemberRefundFundLogService;
import vip.ql.member.modular.subsidy.entity.MemberSubsidyLog;
import vip.ql.member.modular.subsidy.service.MemberSubsidyLogService;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.enums.MemberBalanceSceneEnum;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;
import vip.ql.member.modular.user.service.MemberUserExtService;
import vip.ql.member.modular.voucher.service.MemberVoucherLogService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 会员钱包 API 实现。只委托现有账本服务，不在此层做幂等 skip。
 *
 * @author lyq
 */
@Component("memberWalletApiProvider")
public class MemberWalletApiProvider implements MemberWalletApi {

    @Resource
    private MemberUserExtService memberUserExtService;
    @Resource
    private ObjectProvider<LegacyFundExitHook> legacyFundExit;
    @Resource
    private MemberUserExtMapper memberUserExtMapper;
    @Resource
    private MemberVoucherLogService memberVoucherLogService;
    @Resource
    private MemberSubsidyLogService memberSubsidyLogService;
    @Resource
    private MemberBalanceLogService memberBalanceLogService;
    @Resource
    private MemberBalanceLogMapper memberBalanceLogMapper;
    @Resource
    private MemberBalanceTransferService memberBalanceTransferService;
    @Resource
    private MemberBalanceAsyncTransferService memberBalanceAsyncTransferService;
    @Resource
    private MemberClientGiftGuard memberClientGiftGuard;
    @Resource
    private MemberRechargeFundService memberRechargeFundService;
    @Resource
    private MemberRefundFundLogService memberRefundFundLogService;
    @Resource
    private MemberRechargeFundLogService memberRechargeFundLogService;
    @org.springframework.beans.factory.annotation.Autowired
    private org.springframework.beans.factory.ObjectProvider<vip.ql.member.modular.log.td.TdengineAssetReader> tdengineAssetReader;

    @Override
    public MemberWalletSnapshot getSnapshot(Long userId) {
        MemberUserExt ext = memberUserExtService.getById(userId);
        if (ext == null) {
            return null;
        }
        MemberWalletSnapshot snapshot = new MemberWalletSnapshot();
        BeanUtil.copyProperties(ext, snapshot);
        return snapshot;
    }

    @Override
    public int creditCommission(Long userId, BigDecimal amount) {
        int updated = memberUserExtMapper.creditCommission(userId, amount);
        if (updated == 1) {
            pauseLegacy(userId, "COMMISSION", null);
        }
        return updated;
    }

    @Override
    public void consumeVoucherForOrder(MemberWalletChangeParam param) {
        memberUserExtService.consumeVoucherForOrder(param.getUserId(), param.getAmount(),
                param.getOrderId(), param.getOrderNo(), param.getRemark());
        pauseLegacy(param.getUserId(), "VOUCHER", param.getOrderNo());
    }

    @Override
    public void freezeVoucher(MemberWalletChangeParam param) {
        memberUserExtService.freezeVoucher(param.getUserId(), param.getAmount(), param.getScene(),
                param.getOrderId(), param.getOrderNo(), param.getRemark());
    }

    @Override
    public void unfreezeVoucher(MemberWalletChangeParam param) {
        memberUserExtService.unfreezeVoucher(param.getUserId(), param.getAmount(), param.getScene(),
                param.getOrderId(), param.getOrderNo(), param.getRemark());
    }

    @Override
    public void rollbackVoucherHold(MemberWalletChangeParam param) {
        memberUserExtService.rollbackVoucherHold(param.getUserId(), param.getAmount(),
                param.getOrderId(), param.getOrderNo(), param.getRemark());
    }

    @Override
    public void captureOrderVoucherHold(MemberWalletChangeParam param) {
        memberUserExtService.captureOrderVoucherHold(param.getUserId(), param.getAmount(),
                param.getOrderId(), param.getOrderNo(), param.getRemark());
    }

    @Override
    public boolean voucherSceneExists(Long orderId, String scene) {
        return memberVoucherLogService.existsSceneForOrder(orderId, scene);
    }

    @Override
    public void debitSubsidy(MemberWalletChangeParam param) {
        memberUserExtService.debitSubsidy(param.getUserId(), param.getAmount(),
                param.getOrderId(), param.getOrderNo(), param.getScene(), param.getRefundId());
        pauseLegacy(param.getUserId(), "BTQ", param.getOrderNo());
    }

    @Override
    public void freezeSubsidy(MemberWalletChangeParam param) {
        memberUserExtService.freezeSubsidy(param.getUserId(), param.getAmount(), param.getScene(),
                param.getOrderId(), param.getOrderNo(), param.getRemark());
        pauseLegacy(param.getUserId(), "BTQ_FREEZE", param.getOrderNo());
    }

    @Override
    public void unfreezeSubsidy(MemberWalletChangeParam param) {
        memberUserExtService.unfreezeSubsidy(param.getUserId(), param.getAmount(), param.getScene(),
                param.getOrderId(), param.getOrderNo(), param.getRemark());
    }

    @Override
    public void rollbackSubsidyHold(MemberWalletChangeParam param) {
        memberUserExtService.rollbackSubsidyHold(param.getUserId(), param.getAmount(),
                param.getOrderId(), param.getOrderNo(), param.getRemark());
    }

    @Override
    public void captureOrderSubsidyHold(MemberWalletChangeParam param) {
        memberUserExtService.captureOrderSubsidyHold(param.getUserId(), param.getAmount(),
                param.getOrderId(), param.getOrderNo(), param.getRemark());
        pauseLegacy(param.getUserId(), "BTQ", param.getOrderNo());
    }

    @Override
    public boolean subsidySceneExists(Long orderId, String scene) {
        return memberSubsidyLogService.existsSceneForOrder(orderId, scene);
    }

    @Override
    public void consumeHealthVoucherForOrder(MemberWalletChangeParam param) {
        memberUserExtService.consumeHealthVoucherForOrder(param.getUserId(), param.getAmount(),
                param.getOrderId(), param.getOrderNo(), param.getRemark());
    }

    @Override
    public void creditHealthVoucherForOrder(MemberWalletChangeParam param) {
        memberUserExtService.creditHealthVoucherForOrder(param.getUserId(), param.getAmount(),
                param.getOrderId(), param.getOrderNo(), param.getRemark());
    }

    @Override
    public void grantVoucherForOrder(MemberWalletChangeParam param) {
        memberUserExtService.grantVoucherForOrder(param.getUserId(), param.getAmount(),
                param.getOrderId(), param.getOrderNo(), param.getProductId(), param.getRemark());
    }

    @Override
    public BigDecimal clawbackVoucherGrant(MemberWalletChangeParam param) {
        return memberUserExtService.clawbackVoucherGrant(param.getUserId(), param.getAmount(),
                param.getOrderId(), param.getOrderNo(), param.getProductId(), param.getRefundId(),
                param.getRemark());
    }

    @Override
    public void clawbackLotteryGrant(MemberWalletChangeParam param) {
        memberUserExtService.clawbackLotteryGrant(param.getUserId(), param.getBalance(),
                param.getVoucher(), param.getSubsidy(), param.getOrderId(), param.getOrderNo());
    }

    @Override
    public void creditBalancePlain(MemberWalletChangeParam param) {
        memberUserExtService.creditBalancePlain(param.getUserId(), param.getAmount(),
                param.getScene(), param.getOrderId(), param.getOrderNo(), param.getRemark(), param.getBizId());
    }

    @Override
    public void creditRefundCredit(MemberWalletChangeParam param) {
        memberUserExtService.creditRefundCredit(param.getUserId(), param.getAmount(),
                param.getScene(), param.getOrderId(), param.getOrderNo(), param.getBizId(),
                param.getRemark());
    }

    @Override
    public void debitRefundCredit(MemberWalletChangeParam param) {
        memberUserExtService.debitRefundCredit(param.getUserId(), param.getAmount(),
                param.getScene(), param.getOrderId(), param.getOrderNo(), param.getBizId(),
                param.getRemark());
    }

    @Override
    public void freezeBalance(MemberWalletChangeParam param) {
        memberUserExtService.freezeBalance(param.getUserId(), param.getAmount(), param.getScene(),
                param.getOrderId(), param.getOrderNo(), param.getBizId(), param.getRemark());
        if (param.getScene() == null || !"WITHDRAW".equals(param.getScene())) {
            pauseLegacy(param.getUserId(), StrUtil.blankToDefault(param.getScene(), "FREEZE"), param.getOrderNo());
        }
    }

    @Override
    public void unfreezeBalance(MemberWalletChangeParam param) {
        memberUserExtService.unfreezeBalance(param.getUserId(), param.getAmount(), param.getScene(),
                param.getOrderId(), param.getOrderNo(), param.getBizId(), param.getRemark());
    }

    @Override
    public void rollbackBalanceHold(MemberWalletChangeParam param) {
        memberUserExtService.rollbackBalanceHold(param.getUserId(), param.getAmount(),
                param.getOrderId(), param.getOrderNo(), param.getBizId(), param.getRemark());
    }

    @Override
    public void voidBalanceHold(MemberWalletChangeParam param) {
        memberUserExtService.voidBalanceHold(param.getUserId(), param.getBizId());
    }

    @Override
    public void confirmFrozenBalance(MemberWalletChangeParam param) {
        memberUserExtService.confirmFrozenBalance(param.getUserId(), param.getAmount(), param.getScene(),
                param.getOrderId(), param.getOrderNo(), param.getBizId(), param.getRemark());
    }

    @Override
    public void captureOrderBalanceHold(MemberWalletChangeParam param) {
        memberUserExtService.captureOrderBalanceHold(param.getUserId(), param.getAmount(),
                param.getOrderId(), param.getOrderNo(), param.getBizId(), param.getRemark());
    }

    @Override
    public boolean balanceLogExists(String scene, String bizId) {
        return memberBalanceLogService.exists(scene, bizId);
    }

    @Override
    public void freezeRefundCredit(MemberWalletChangeParam param) {
        memberUserExtService.freezeRefundCredit(param.getUserId(), param.getAmount(), param.getScene(),
                param.getOrderId(), param.getOrderNo(), param.getBizId(), param.getRemark());
    }

    @Override
    public void unfreezeRefundCredit(MemberWalletChangeParam param) {
        memberUserExtService.unfreezeRefundCredit(param.getUserId(), param.getAmount(), param.getScene(),
                param.getOrderId(), param.getOrderNo(), param.getBizId(), param.getRemark());
    }

    @Override
    public void confirmFrozenRefundCredit(MemberWalletChangeParam param) {
        memberUserExtService.confirmFrozenRefundCredit(param.getUserId(), param.getAmount(), param.getScene(),
                param.getOrderId(), param.getOrderNo(), param.getBizId(), param.getRemark());
    }

    @Override
    public void consumeBalanceForOrder(MemberWalletChangeParam param) {
        memberUserExtService.consumeBalanceForOrder(param.getUserId(), param.getAmount(),
                param.getOrderId(), param.getOrderNo(), param.getRemark());
    }

    @Override
    public void debitBalanceAdjust(MemberWalletChangeParam param) {
        memberUserExtService.debitBalanceAdjust(param.getUserId(), param.getAmount(),
                param.getRemark(), param.getOrderId(), param.getOrderNo());
    }

    @Override
    public void adminAdjustPoints(MemberWalletChangeParam param) {
        memberUserExtService.adminAdjustPoints(param.getUserId(),
                param.getPoints() == null ? 0 : param.getPoints(),
                param.getRemark(), param.getPayMethod());
    }

    @Override
    public void adminAdjustVoucher(MemberWalletChangeParam param) {
        memberUserExtService.adminAdjustVoucher(param.getUserId(), param.getAmount(),
                param.getRemark(), param.getPayMethod(), param.getOrderId(), param.getOrderNo());
    }

    @Override
    public void adminAdjustRefundCredit(MemberWalletChangeParam param) {
        memberUserExtService.adminAdjustRefundCredit(param.getUserId(), param.getAmount(),
                param.getRemark(), param.getPayMethod());
    }

    @Override
    public void adminAdjustSubsidy(MemberWalletChangeParam param) {
        memberUserExtService.adminAdjustSubsidy(param.getUserId(), param.getAmount(),
                param.getRemark(), param.getPayMethod());
    }

    @Override
    public void creditRechargeCredit(MemberWalletChangeParam param) {
        memberRechargeFundService.credit(param);
        if (param == null || "RECHARGE".equals(param.getScene()) || "ADJUST".equals(param.getScene())) {
            return;
        }
        pauseLegacy(param.getUserId(), "CZJ_CREDIT", param.getOrderNo());
    }

    @Override
    public void debitRechargeCredit(MemberWalletChangeParam param) {
        memberRechargeFundService.debit(param);
        if (param == null || "WITHDRAW".equals(param.getScene())) {
            return;
        }
        pauseLegacy(param.getUserId(), "CZJ", param.getOrderNo());
    }

    @Override
    public void freezeRechargeCredit(MemberWalletChangeParam param) {
        memberRechargeFundService.freeze(param);
        if (param == null || "WITHDRAW".equals(param.getScene())) {
            return;
        }
        pauseLegacy(param.getUserId(), "CZJ_FREEZE", param.getOrderNo());
    }

    @Override
    public void unfreezeRechargeCredit(MemberWalletChangeParam param) {
        memberRechargeFundService.unfreeze(param);
    }

    @Override
    public void rollbackRechargeCreditHold(MemberWalletChangeParam param) {
        memberRechargeFundService.rollbackHold(param);
    }

    @Override
    public void voidRechargeCreditHold(MemberWalletChangeParam param) {
        memberRechargeFundService.voidHold(param);
    }

    @Override
    public void captureOrderRechargeHold(MemberWalletChangeParam param) {
        memberRechargeFundService.captureOrderHold(param);
        pauseLegacy(param.getUserId(), "CZJ", param.getOrderNo());
    }

    @Override
    public boolean rechargeFundLogExists(String scene, String bizId) {
        return memberRechargeFundService.logExists(scene, bizId);
    }

    @Override
    public boolean refundFundLogExists(String scene, String bizId) {
        return memberRefundFundLogService.exists(scene, bizId);
    }

    @Override
    public MemberWalletFlowView rechargeFundLogInfo(String scene, String bizId) {
        return memberRechargeFundService.logInfo(scene, bizId);
    }

    @Override
    public MemberWalletFlowView balanceLogInfo(String scene, String bizId) {
        vip.ql.member.modular.balance.entity.MemberBalanceLog log = memberBalanceLogService.findActive(scene, bizId);
        if (log == null) {
            return null;
        }
        MemberWalletFlowView view = new MemberWalletFlowView();
        view.setUserId(log.getUserId());
        view.setAmount(log.getAmount());
        view.setScene(log.getScene());
        view.setBizId(log.getBizId());
        return view;
    }

    @Override
    public void adminAdjustRechargeCredit(MemberWalletChangeParam param) {
        memberRechargeFundService.adminAdjust(param);
    }

    @Override
    public void creditSubsidy(MemberWalletChangeParam param) {
        memberUserExtService.creditSubsidy(param.getUserId(), param.getAmount(),
                param.getOrderId(), param.getOrderNo(), param.getScene(), param.getSignPackageId(),
                param.getRefundId(), param.getBizId());
        if (param != null && "COMMISSION_CONVERT".equals(param.getScene())) {
            return;
        }
        pauseLegacy(param.getUserId(), StrUtil.blankToDefault(param.getScene(), "SUBSIDY"), param.getOrderNo());
    }

    @Override
    public void refundVoucherForOrder(MemberWalletChangeParam param) {
        memberUserExtService.refundVoucherForOrder(param.getUserId(), param.getAmount(),
                param.getOrderId(), param.getOrderNo(), param.getRemark(), param.getRefundId());
        pauseLegacy(param.getUserId(), "VOUCHER_REFUND", param.getOrderNo());
    }

    @Override
    public BigDecimal sumGrantedVoucher(Long orderId) {
        return memberVoucherLogService.sumGrantedAmount(orderId);
    }

    @Override
    public BigDecimal sumSubsidyScene(Long orderId, String scene) {
        return memberSubsidyLogService.sumSceneAmount(orderId, scene);
    }

    @Override
    public boolean hasConsumeBalanceLog(Long userId, Long orderId) {
        return memberBalanceLogService.count(new LambdaQueryWrapper<MemberBalanceLog>()
                .eq(MemberBalanceLog::getUserId, userId)
                .eq(MemberBalanceLog::getOrderId, orderId)
                .eq(MemberBalanceLog::getScene, MemberBalanceSceneEnum.CONSUME.getValue())) > 0;
    }

    @Override
    public void assertGiftAllowed(Long loginUserId, Long fromRoleId) {
        memberClientGiftGuard.assertAllowed(loginUserId, fromRoleId);
    }

    @Override
    public MemberUserBalanceSummaryResult transferSummary(Long userId, String roleId) {
        return memberBalanceAsyncTransferService.summary(userId, roleId);
    }

    @Override
    public MemberBalanceLookupResult transferLookup(Long fromUserId, Long toUserId) {
        return memberBalanceAsyncTransferService.lookup(fromUserId, toUserId);
    }

    @Override
    public MemberBalanceTransferView submitRoleToUserTransfer(Long fromUserId, MemberBalanceAsyncTransferParam param) {
        return toTransferView(memberBalanceAsyncTransferService.submit(fromUserId, param));
    }

    @Override
    public MemberBalanceTransferPageView pageRoleToUserTransfer(Long userId, MemberBalanceTransferPageParam pageParam) {
        var page = memberBalanceAsyncTransferService.page(userId, pageParam);
        MemberBalanceTransferPageView view = new MemberBalanceTransferPageView();
        if (page != null) {
            view.setCurrent(page.getCurrent());
            view.setSize(page.getSize());
            view.setTotal(page.getTotal());
            view.setRecords(toTransferViews(page.getRecords()));
        }
        return view;
    }

    @Override
    public MemberBalanceTransferView roleToUserTransferDetail(Long userId, String id) {
        return toTransferView(memberBalanceAsyncTransferService.detail(userId, id));
    }

    @Override
    public void appendBalanceLog(MemberBalanceLogView log) {
        if (log == null) {
            return;
        }
        memberBalanceLogService.appendLog(log.getUserId(), log.getTenantId(), log.getScene(), log.getAmount(),
                log.getAfterBalance(), log.getDescription(), log.getRemark(), log.getOrderId(), log.getOrderNo(),
                log.getSignPackageId());
    }

    @Override
    public boolean hasBalanceLog(Long userId, Long orderId, String scene) {
        return memberBalanceLogService.count(buildLogWrapper(query(userId, orderId, scene))) > 0;
    }

    @Override
    public MemberBalanceLogPageView pageBalanceLog(MemberBalanceLogPageParam pageParam) {
        var page = memberBalanceLogService.page(pageParam);
        MemberBalanceLogPageView view = new MemberBalanceLogPageView();
        if (page != null) {
            view.setCurrent(page.getCurrent());
            view.setSize(page.getSize());
            view.setTotal(page.getTotal());
            view.setRecords(toLogViews(page.getRecords()));
        }
        return view;
    }

    @Override
    public List<MemberBalanceLogView> listBalanceLogs(MemberBalanceLogQueryParam param) {
        LambdaQueryWrapper<MemberBalanceLog> wrapper = buildLogWrapper(param);
        wrapper.orderByDesc(MemberBalanceLog::getCreateTime).orderByDesc(MemberBalanceLog::getId);
        if (param != null && Boolean.TRUE.equals(param.getLastOne())) {
            wrapper.last("LIMIT 1");
            MemberBalanceLog one = memberBalanceLogService.getOne(wrapper, false);
            return one == null ? Collections.emptyList() : List.of(toLogView(one));
        }
        int limit = param == null || param.getLimit() == null ? 0 : Math.max(0, Math.min(param.getLimit(), 2000));
        if (limit > 0) {
            wrapper.last("LIMIT " + limit);
        }
        return toLogViews(memberBalanceLogService.list(wrapper));
    }

    @Override
    public BigDecimal sumBalanceLog(MemberBalanceLogQueryParam param) {
        QueryWrapper<MemberBalanceLog> qw = new QueryWrapper<>();
        if (param != null && Boolean.TRUE.equals(param.getPositiveAmountOnly())) {
            qw.select("IFNULL(SUM(CASE WHEN amount > 0 THEN amount ELSE 0 END), 0) AS total");
        } else {
            qw.select("IFNULL(SUM(amount), 0) AS total");
        }
        applyLogQuery(qw, param);
        Map<String, Object> map = memberBalanceLogService.getMap(qw);
        Object total = map == null ? null : map.get("total");
        return total == null ? BigDecimal.ZERO : new BigDecimal(String.valueOf(total));
    }

    @Override
    public long countBalanceLogs(MemberBalanceLogQueryParam param) {
        return memberBalanceLogService.count(buildLogWrapper(param));
    }

    @Override
    public Long lastBalanceLogTime(MemberBalanceLogQueryParam param) {
        LambdaQueryWrapper<MemberBalanceLog> wrapper = buildLogWrapper(param);
        wrapper.orderByDesc(MemberBalanceLog::getCreateTime).last("LIMIT 1");
        MemberBalanceLog one = memberBalanceLogService.getOne(wrapper, false);
        return one == null || one.getCreateTime() == null ? null : one.getCreateTime().getTime();
    }

    @Override
    public Long lastSubsidyLogTime(MemberBalanceLogQueryParam param) {
        LambdaQueryWrapper<MemberSubsidyLog> wrapper = new LambdaQueryWrapper<>();
        if (param != null) {
            if (param.getUserId() != null) {
                wrapper.eq(MemberSubsidyLog::getUserId, param.getUserId());
            }
            if (StrUtil.isNotBlank(param.getScene())) {
                wrapper.eq(MemberSubsidyLog::getScene, param.getScene());
            }
            if (param.getSignPackageId() != null) {
                wrapper.eq(MemberSubsidyLog::getSignPackageId, param.getSignPackageId());
            }
        }
        wrapper.orderByDesc(MemberSubsidyLog::getCreateTime).last("LIMIT 1");
        MemberSubsidyLog one = memberSubsidyLogService.getOne(wrapper, false);
        return one == null || one.getCreateTime() == null ? null : one.getCreateTime().getTime();
    }

    @Override
    public MemberLogTableStats balanceLogTableStats() {
        Map<String, Object> map = memberBalanceLogService.getMap(new QueryWrapper<MemberBalanceLog>()
                .select("MAX(create_time) AS lastTime", "COUNT(1) AS cnt"));
        MemberLogTableStats stats = new MemberLogTableStats();
        stats.setCount(0L);
        if (map == null) {
            return stats;
        }
        Object cnt = map.get("cnt");
        stats.setCount(cnt instanceof Number ? ((Number) cnt).longValue() : 0L);
        Object lastTime = map.get("lastTime");
        if (lastTime instanceof Date date) {
            stats.setLastTimeMillis(date.getTime());
        } else if (lastTime != null) {
            String text = String.valueOf(lastTime);
            try {
                stats.setLastTimeMillis(Date.parse(text.contains("T") ? text.replace('T', ' ') : text));
            } catch (Exception ignored) {
                // leave null when the DB driver returns an unparsed timestamp string
            }
        }
        return stats;
    }

    @Override
    public List<String> listBalanceLogUserIds(Long startMillis, Long endMillis) {
        QueryWrapper<MemberBalanceLog> qw = new QueryWrapper<MemberBalanceLog>().select("DISTINCT user_id");
        if (startMillis != null) {
            qw.ge("create_time", new Date(startMillis));
        }
        if (endMillis != null) {
            qw.le("create_time", new Date(endMillis));
        }
        List<Map<String, Object>> rows = memberBalanceLogMapper.selectMaps(qw);
        if (CollUtil.isEmpty(rows)) {
            return Collections.emptyList();
        }
        return rows.stream()
                .map(row -> Objects.toString(row.get("user_id"), null))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public List<MemberMonthAmountResult> sumPositiveBalanceLogByMonth(Long startMillis, Long endMillis) {
        // 涛思可用时优先走时序库聚合：member_balance_log 已超 1 亿行，MySQL 聚合需 80s+ 且触发连接超时；
        // 涛思 INTERVAL 聚合约 1.5s。失败或不可用时回退 MySQL。
        try {
            vip.ql.member.modular.log.td.TdengineAssetReader reader = tdengineAssetReader.getIfAvailable();
            if (reader != null) {
                List<MemberMonthAmountResult> tdResult = reader.sumPositiveBalanceByMonth(startMillis, endMillis);
                if (tdResult != null) {
                    return tdResult;
                }
            }
        } catch (Exception ignore) {
            // 涛思异常时回退 MySQL，不阻断业务
        }
        Date start = startMillis == null ? new Date(0L) : new Date(startMillis);
        Date end = endMillis == null ? new Date() : new Date(endMillis);
        List<Map<String, Object>> rows = memberBalanceLogMapper.sumPositiveAmountGroupByMonth(start, end);
        if (CollUtil.isEmpty(rows)) {
            return Collections.emptyList();
        }
        List<MemberMonthAmountResult> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            if (row == null) {
                continue;
            }
            MemberMonthAmountResult item = new MemberMonthAmountResult();
            Object ym = row.get("ym") != null ? row.get("ym") : row.get("YM");
            item.setYm(ym == null ? null : String.valueOf(ym));
            Object total = row.get("total") != null ? row.get("total") : row.get("TOTAL");
            item.setTotal(total == null ? BigDecimal.ZERO : new BigDecimal(String.valueOf(total)));
            result.add(item);
        }
        return result;
    }

    @Override
    public List<MemberWalletFlowAggregateView> aggregateWalletFlows(MemberWalletFlowQueryParam param) {
        return MemberWalletFlowQuery.aggregate(param, memberVoucherLogService, memberSubsidyLogService,
                memberRefundFundLogService, memberRechargeFundLogService);
    }

    @Override
    public List<MemberWalletFlowView> listWalletFlows(MemberWalletFlowQueryParam param) {
        return MemberWalletFlowQuery.list(param, memberVoucherLogService, memberSubsidyLogService,
                memberRefundFundLogService, memberRechargeFundLogService);
    }

    @Override
    public MemberAmountCountResult aggregateBalanceLogs(MemberBalanceLogQueryParam param) {
        QueryWrapper<MemberBalanceLog> qw = new QueryWrapper<MemberBalanceLog>()
                .select("IFNULL(SUM(amount), 0) AS total", "COUNT(*) AS cnt");
        applyLogQuery(qw, param);
        Map<String, Object> map = memberBalanceLogService.getMap(qw);
        MemberAmountCountResult result = new MemberAmountCountResult();
        result.setTotal(BigDecimal.ZERO);
        result.setCount(0L);
        if (map == null) {
            return result;
        }
        Object total = map.get("total");
        result.setTotal(total == null ? BigDecimal.ZERO : new BigDecimal(String.valueOf(total)));
        Object cnt = map.get("cnt");
        result.setCount(cnt instanceof Number ? ((Number) cnt).longValue() : 0L);
        return result;
    }

    @Override
    public MemberBalanceTransferView getTransfer(Long id) {
        return id == null ? null : toTransferView(memberBalanceTransferService.getById(id));
    }

    @Override
    public void saveTransfer(MemberBalanceTransferView transfer) {
        if (transfer != null) {
            memberBalanceTransferService.saveOrUpdate(toTransferEntity(transfer));
        }
    }

    private MemberBalanceLogQueryParam query(Long userId, Long orderId, String scene) {
        MemberBalanceLogQueryParam param = new MemberBalanceLogQueryParam();
        param.setUserId(userId);
        param.setOrderId(orderId);
        param.setScene(scene);
        return param;
    }

    private LambdaQueryWrapper<MemberBalanceLog> buildLogWrapper(MemberBalanceLogQueryParam param) {
        LambdaQueryWrapper<MemberBalanceLog> wrapper = new LambdaQueryWrapper<>();
        if (param == null) {
            return wrapper;
        }
        if (param.getUserId() != null) {
            wrapper.eq(MemberBalanceLog::getUserId, param.getUserId());
        }
        if (StrUtil.isNotBlank(param.getScene())) {
            wrapper.eq(MemberBalanceLog::getScene, param.getScene());
        }
        if (CollUtil.isNotEmpty(param.getScenes())) {
            wrapper.in(MemberBalanceLog::getScene, param.getScenes());
        }
        if (param.getSignPackageId() != null) {
            wrapper.eq(MemberBalanceLog::getSignPackageId, param.getSignPackageId());
        }
        if (Boolean.TRUE.equals(param.getOrderIdOrNo()) && param.getOrderId() != null
                && StrUtil.isNotBlank(param.getOrderNo())) {
            wrapper.and(w -> w.eq(MemberBalanceLog::getOrderId, param.getOrderId())
                    .or().eq(MemberBalanceLog::getOrderNo, param.getOrderNo()));
        } else {
            if (param.getOrderId() != null) {
                wrapper.eq(MemberBalanceLog::getOrderId, param.getOrderId());
            }
            if (StrUtil.isNotBlank(param.getOrderNo())) {
                wrapper.eq(MemberBalanceLog::getOrderNo, param.getOrderNo());
            }
        }
        if (param.getStartMillis() != null) {
            wrapper.ge(MemberBalanceLog::getCreateTime, new Date(param.getStartMillis()));
        }
        if (param.getEndMillis() != null) {
            wrapper.le(MemberBalanceLog::getCreateTime, new Date(param.getEndMillis()));
        }
        if (Boolean.TRUE.equals(param.getAmountGtZero())) {
            wrapper.gt(MemberBalanceLog::getAmount, BigDecimal.ZERO);
        }
        return wrapper;
    }

    private void applyLogQuery(QueryWrapper<MemberBalanceLog> qw, MemberBalanceLogQueryParam param) {
        if (param == null) {
            return;
        }
        if (param.getUserId() != null) {
            qw.eq("user_id", param.getUserId());
        }
        if (StrUtil.isNotBlank(param.getScene())) {
            qw.eq("scene", param.getScene());
        }
        if (CollUtil.isNotEmpty(param.getScenes())) {
            qw.in("scene", param.getScenes());
        }
        if (param.getSignPackageId() != null) {
            qw.eq("sign_package_id", param.getSignPackageId());
        }
        if (Boolean.TRUE.equals(param.getOrderIdOrNo()) && param.getOrderId() != null
                && StrUtil.isNotBlank(param.getOrderNo())) {
            qw.and(w -> w.eq("order_id", param.getOrderId()).or().eq("order_no", param.getOrderNo()));
        } else {
            if (param.getOrderId() != null) {
                qw.eq("order_id", param.getOrderId());
            }
            if (StrUtil.isNotBlank(param.getOrderNo())) {
                qw.eq("order_no", param.getOrderNo());
            }
        }
        if (param.getStartMillis() != null) {
            qw.ge("create_time", new Date(param.getStartMillis()));
        }
        if (param.getEndMillis() != null) {
            qw.le("create_time", new Date(param.getEndMillis()));
        }
        if (Boolean.TRUE.equals(param.getAmountGtZero())) {
            qw.gt("amount", BigDecimal.ZERO);
        }
    }

    private List<MemberBalanceLogView> toLogViews(List<MemberBalanceLog> logs) {
        if (CollUtil.isEmpty(logs)) {
            return Collections.emptyList();
        }
        List<MemberBalanceLogView> views = new ArrayList<>(logs.size());
        for (MemberBalanceLog log : logs) {
            MemberBalanceLogView view = toLogView(log);
            if (view != null) {
                views.add(view);
            }
        }
        return views;
    }

    private MemberBalanceLogView toLogView(MemberBalanceLog log) {
        if (log == null) {
            return null;
        }
        log.setBeforeBalance(vip.ql.member.modular.log.support.AssetFlowSnapshot.before(
                log.getAfterBalance(), log.getAmount()));
        MemberBalanceLogView view = new MemberBalanceLogView();
        BeanUtil.copyProperties(log, view);
        return view;
    }

    private List<MemberBalanceTransferView> toTransferViews(List<MemberBalanceTransfer> transfers) {
        if (CollUtil.isEmpty(transfers)) {
            return Collections.emptyList();
        }
        List<MemberBalanceTransferView> views = new ArrayList<>(transfers.size());
        for (MemberBalanceTransfer transfer : transfers) {
            MemberBalanceTransferView view = toTransferView(transfer);
            if (view != null) {
                views.add(view);
            }
        }
        return views;
    }

    private MemberBalanceTransferView toTransferView(MemberBalanceTransfer transfer) {
        if (transfer == null) {
            return null;
        }
        MemberBalanceTransferView view = new MemberBalanceTransferView();
        BeanUtil.copyProperties(transfer, view);
        return view;
    }

    private MemberBalanceTransfer toTransferEntity(MemberBalanceTransferView view) {
        MemberBalanceTransfer entity = new MemberBalanceTransfer();
        BeanUtil.copyProperties(view, entity);
        return entity;
    }

    private void pauseLegacy(Long userId, String scene, String bizKey) {
        LegacyFundExitHook hook = legacyFundExit == null ? null : legacyFundExit.getIfAvailable();
        if (hook != null) {
            hook.pause(userId, scene, bizKey);
        }
    }
}
