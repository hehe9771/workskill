/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.commissionadjust.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.dromara.trans.service.impl.TransService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.auth.api.AuthApi;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.biz.modular.investment.mapper.BizRoleMapper;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.finance.modular.commissionadjust.entity.FinanceCommissionAdjust;
import vip.ql.finance.modular.commissionadjust.enums.FinanceCommissionAdjustDirectionEnum;
import vip.ql.finance.modular.commissionadjust.mapper.FinanceCommissionAdjustMapper;
import vip.ql.finance.modular.commissionadjust.param.FinanceCommissionAdjustIdParam;
import vip.ql.finance.modular.commissionadjust.param.FinanceCommissionAdjustPageParam;
import vip.ql.finance.modular.commissionadjust.param.FinanceCommissionAdjustParam;
import vip.ql.finance.modular.commissionadjust.service.FinanceCommissionAdjustService;
import vip.ql.finance.modular.commissionadjust.support.CommissionAdjustSplit;
import vip.ql.finance.modular.debt.entity.FinanceDebt;
import vip.ql.finance.modular.debt.enums.FinanceDebtStatusEnum;
import vip.ql.finance.modular.debt.service.FinanceDebtService;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleAccount;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleFlow;
import vip.ql.finance.modular.roleaccount.enums.FinanceRoleFlowSceneEnum;
import vip.ql.finance.modular.roleaccount.mapper.FinanceRoleFlowMapper;
import vip.ql.finance.modular.roleaccount.result.FinanceRoleAccountSummaryResult;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleAccountService;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleResolveService;
import vip.ql.member.api.MemberWalletApi;
import vip.ql.member.api.param.MemberWalletChangeParam;
import vip.ql.member.api.result.MemberWalletSnapshot;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.order.api.OrderApi;
import vip.ql.order.modular.business.entity.ShopOrderAllocDetail;
import vip.ql.order.modular.manage.entity.ShopOrder;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 佣金补扣 Service 实现（当前角色账户 → 管理员选中的其他角色账户 → 会员余额 → 欠款）
 *
 * @author lyq
 */
@Service
public class FinanceCommissionAdjustServiceImpl extends ServiceImpl<FinanceCommissionAdjustMapper, FinanceCommissionAdjust>
        implements FinanceCommissionAdjustService {

    private static final BigDecimal MIN_AMOUNT = new BigDecimal("0.01");
    private static final String BIZ_ORDER_NO_PREFIX = "BIZ";
    private static final List<String> ROLE_ACTIVE_STATUSES = List.of("active", "pending_payment");

    @Resource
    private FinanceRoleResolveService financeRoleResolveService;

    @Resource
    private FinanceRoleAccountService financeRoleAccountService;

    @Resource
    private MemberWalletApi memberWalletApi;

    @Resource
    private FinanceDebtService financeDebtService;

    @Resource
    private OrderApi orderApi;

    @Resource
    private BizRoleMapper bizRoleMapper;

    @Resource
    private FinanceRoleFlowMapper financeRoleFlowMapper;

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private TransService transService;

    @Resource
    private AuthApi authApi;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public FinanceCommissionAdjust add(FinanceCommissionAdjustParam param) {
        validateAmount(param);
        BizRole role = financeRoleResolveService.requireOwnedActiveRole(param.getUserId(), param.getRoleId());
        ShopOrder order = resolveOrder(param);
        financeRoleAccountService.ensureAccount(role);

        FinanceCommissionAdjust adjust = newAdjust(param, role, order, FinanceCommissionAdjustDirectionEnum.ADD.getValue());
        adjust.setRoleAmount(param.getAmount());
        adjust.setBalanceAmount(BigDecimal.ZERO);
        adjust.setDebtAmount(BigDecimal.ZERO);
        this.save(adjust);

        financeRoleAccountService.credit(param.getRoleId(), param.getAmount(),
                FinanceRoleFlowSceneEnum.ADJUST.getValue(), BIZ_TYPE, String.valueOf(adjust.getId()), param.getRemark());

        if (order != null) {
            insertAlloc(adjust, role, order, param.getAmount());
        }
        return adjust;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public FinanceCommissionAdjust deduct(FinanceCommissionAdjustParam param) {
        validateAmount(param);
        verifyDeductCaptcha(param);
        BizRole role = financeRoleResolveService.requireOwnedActiveRole(param.getUserId(), param.getRoleId());
        ShopOrder order = resolveOrder(param);
        FinanceRoleAccount account = financeRoleAccountService.ensureAccount(role);
        MemberWalletSnapshot ext = memberWalletApi.getSnapshot(param.getUserId());
        BigDecimal memberBalance = ext == null ? BigDecimal.ZERO : ObjectUtil.defaultIfNull(ext.getBalance(), BigDecimal.ZERO);

        BigDecimal remain = nz(param.getAmount());
        BigDecimal primaryTake = nz(account.getBalance()).max(BigDecimal.ZERO).min(remain);
        remain = remain.subtract(primaryTake);

        List<ExtraTake> extraTakes = new ArrayList<>();
        if (remain.signum() > 0) {
            for (Long extraRoleId : distinctExtraRoleIds(param.getRoleId(), param.getExtraRoleIds())) {
                BizRole extraRole = financeRoleResolveService.requireOwnedActiveRole(param.getUserId(), extraRoleId);
                FinanceRoleAccount extraAccount = financeRoleAccountService.ensureAccount(extraRole);
                BigDecimal take = nz(extraAccount.getBalance()).max(BigDecimal.ZERO).min(remain);
                if (take.signum() <= 0) {
                    continue;
                }
                extraTakes.add(new ExtraTake(extraRole, take));
                remain = remain.subtract(take);
                if (remain.signum() <= 0) {
                    break;
                }
            }
        }

        // 角色账户只扣到 0。选中的其他角色扣完后，剩下的仍走会员余额，再不够记欠款。
        CommissionAdjustSplit.Result rest = CommissionAdjustSplit.split(BigDecimal.ZERO, memberBalance, remain);
        BigDecimal primaryRowAmount = primaryTake.add(rest.balanceAmount()).add(rest.debtAmount());

        FinanceCommissionAdjust primary = null;
        if (primaryRowAmount.signum() > 0) {
            primary = newAdjust(param, role, order, FinanceCommissionAdjustDirectionEnum.DEDUCT.getValue());
            primary.setAmount(primaryRowAmount);
            primary.setRoleAmount(primaryTake);
            primary.setBalanceAmount(rest.balanceAmount());
            primary.setDebtAmount(rest.debtAmount());
            this.save(primary);
            debitRole(role.getId(), primaryTake, primary.getId(), param.getRemark());
            if (rest.balanceAmount().signum() > 0) {
                MemberWalletChangeParam walletParam = new MemberWalletChangeParam();
                walletParam.setUserId(param.getUserId());
                walletParam.setAmount(rest.balanceAmount());
                walletParam.setRemark(param.getRemark());
                walletParam.setOrderId(primary.getOrderId());
                walletParam.setOrderNo(primary.getOrderNo());
                memberWalletApi.debitBalanceAdjust(walletParam);
            }
            if (rest.debtAmount().signum() > 0) {
                FinanceDebt debt = new FinanceDebt();
                debt.setId(IdWorker.getId());
                debt.setTenantId("-1");
                debt.setUserId(param.getUserId());
                debt.setDebtAmount(rest.debtAmount());
                debt.setSourceType(BIZ_TYPE);
                debt.setSourceId(primary.getId());
                debt.setStatus(FinanceDebtStatusEnum.UNPAID.getValue());
                financeDebtService.save(debt);
                primary.setDebtId(debt.getId());
                this.updateById(primary);
            }
            if (order != null) {
                insertAlloc(primary, role, order, primaryRowAmount.negate());
            }
        }

        FinanceCommissionAdjust firstExtra = null;
        for (ExtraTake extraTake : extraTakes) {
            FinanceCommissionAdjust extra = newAdjust(param, extraTake.role(), order,
                    FinanceCommissionAdjustDirectionEnum.DEDUCT.getValue());
            extra.setAmount(extraTake.amount());
            extra.setRoleAmount(extraTake.amount());
            extra.setBalanceAmount(BigDecimal.ZERO);
            extra.setDebtAmount(BigDecimal.ZERO);
            this.save(extra);
            debitRole(extraTake.role().getId(), extraTake.amount(), extra.getId(), param.getRemark());
            if (order != null) {
                insertAlloc(extra, extraTake.role(), order, extraTake.amount().negate());
            }
            if (firstExtra == null) {
                firstExtra = extra;
            }
        }
        if (primary != null) {
            return primary;
        }
        if (firstExtra != null) {
            return firstExtra;
        }
        throw new CommonException("变动金额不能小于0.01");
    }

    /**
     * 其他角色按管理员勾选顺序扣，去掉空值和当前角色，同一个角色只扣一次。
     */
    private List<Long> distinctExtraRoleIds(Long primaryRoleId, List<Long> extraRoleIds) {
        if (extraRoleIds == null || extraRoleIds.isEmpty()) {
            return List.of();
        }
        LinkedHashSet<Long> ids = new LinkedHashSet<>();
        for (Long extraRoleId : extraRoleIds) {
            if (extraRoleId == null || extraRoleId.equals(primaryRoleId)) {
                continue;
            }
            ids.add(extraRoleId);
        }
        return new ArrayList<>(ids);
    }

    private void debitRole(Long roleId, BigDecimal amount, Long adjustId, String remark) {
        if (amount == null || amount.signum() <= 0) {
            return;
        }
        financeRoleAccountService.debit(roleId, amount,
                FinanceRoleFlowSceneEnum.ADJUST.getValue(), BIZ_TYPE, String.valueOf(adjustId), remark);
    }

    private static BigDecimal nz(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private record ExtraTake(BizRole role, BigDecimal amount) {
    }

    @Override
    public Page<FinanceCommissionAdjust> page(FinanceCommissionAdjustPageParam param) {
        QueryWrapper<FinanceCommissionAdjust> qw = new QueryWrapper<FinanceCommissionAdjust>().checkSqlInjection();
        if (param.getUserId() != null) {
            qw.lambda().eq(FinanceCommissionAdjust::getUserId, param.getUserId());
        }
        if (ObjectUtil.isNotEmpty(param.getDirection())) {
            qw.lambda().eq(FinanceCommissionAdjust::getDirection, param.getDirection());
        }
        if (ObjectUtil.isNotEmpty(param.getOrderNo())) {
            qw.lambda().eq(FinanceCommissionAdjust::getOrderNo, param.getOrderNo());
        }
        qw.lambda().orderByDesc(FinanceCommissionAdjust::getCreateTime);
        Page<FinanceCommissionAdjust> page = this.page(CommonPageRequest.defaultPage(), qw);
        fillUserInfo(page.getRecords());
        fillRoleInfo(page.getRecords());
        transBatch(page.getRecords());
        return page;
    }

    @Override
    public FinanceCommissionAdjust detail(FinanceCommissionAdjustIdParam param) {
        FinanceCommissionAdjust entity = this.getById(param.getId());
        if (ObjectUtil.isEmpty(entity)) {
            throw new CommonException("佣金调整单不存在，id值为：{}", param.getId());
        }
        fillUserInfo(List.of(entity));
        fillRoleInfo(List.of(entity));
        transBatch(List.of(entity));
        return entity;
    }

    @Override
    public List<FinanceRoleAccountSummaryResult> roles(Long userId) {
        if (userId == null) {
            return List.of();
        }
        List<BizRole> roles = bizRoleMapper.selectList(new LambdaQueryWrapper<BizRole>()
                .eq(BizRole::getUserId, userId)
                .in(BizRole::getStatus, ROLE_ACTIVE_STATUSES)
                .orderByDesc(BizRole::getCreateTime));
        List<FinanceRoleAccountSummaryResult> results = new ArrayList<>();
        for (BizRole role : roles) {
            financeRoleAccountService.ensureAccount(role);
            FinanceRoleAccountSummaryResult summary = financeRoleAccountService.summary(role.getId() == null ? null : role.getId());
            summary.setProvince(role.getProvince());
            summary.setCity(role.getCity());
            summary.setDistrict(role.getDistrict());
            results.add(summary);
        }
        return results;
    }

    private void validateAmount(FinanceCommissionAdjustParam param) {
        if (param.getAmount() == null || param.getAmount().compareTo(MIN_AMOUNT) < 0) {
            throw new CommonException("变动金额不能小于0.01");
        }
    }

    /**
     * 扣佣金必须先通过登录同一套图形验证码。校验成功会立刻作废这张码，失败时不扣款。
     */
    private void verifyDeductCaptcha(FinanceCommissionAdjustParam param) {
        if (StrUtil.isBlank(param.getValidCode()) || StrUtil.isBlank(param.getValidCodeReqNo())) {
            throw new CommonException("请输入图形验证码");
        }
        try {
            authApi.validValidCode("", param.getValidCode().trim(), param.getValidCodeReqNo().trim());
        } catch (CommonException e) {
            throw new CommonException(captchaHint(e.getMsg()));
        } catch (RuntimeException e) {
            throw new CommonException(captchaHint(e.getMessage()));
        }
    }

    private String captchaHint(String raw) {
        String text = StrUtil.blankToDefault(raw, "");
        if (StrUtil.containsAny(text, "过期", "失效")) {
            return "图形验证码已失效，请刷新后重试";
        }
        return "图形验证码错误";
    }

    /**
     * 解析补扣单号：空白返回 null；BIZ 前缀按招商业务单号校验并仅做登记关联；
     * 其余按商城订单号查询校验，关联订单与分账。
     */
    private ShopOrder resolveOrder(FinanceCommissionAdjustParam param) {
        String orderNo = StrUtil.trimToNull(param.getOrderNo());
        if (orderNo == null) {
            return null;
        }
        param.setOrderNo(orderNo);
        if (StrUtil.startWith(orderNo, BIZ_ORDER_NO_PREFIX)) {
            Long count = bizRoleMapper.selectCount(new LambdaQueryWrapper<BizRole>()
                    .eq(BizRole::getOrderNo, orderNo));
            if (count == null || count == 0) {
                throw new CommonException("业务单不存在，单号：{}", orderNo);
            }
            return null;
        }
        ShopOrder order = orderApi.getByOrderNo(orderNo);
        if (order == null) {
            throw new CommonException("订单不存在，订单号：{}", orderNo);
        }
        return order;
    }

    private FinanceCommissionAdjust newAdjust(FinanceCommissionAdjustParam param, BizRole role, ShopOrder order,
                                              String direction) {
        FinanceCommissionAdjust adjust = new FinanceCommissionAdjust();
        adjust.setId(IdWorker.getId());
        adjust.setTenantId("-1");
        adjust.setUserId(param.getUserId());
        adjust.setRoleId(role.getId());
        adjust.setRoleCode(role.getBeneficiaryCode());
        adjust.setDirection(direction);
        adjust.setAmount(param.getAmount());
        adjust.setRemark(param.getRemark());
        if (order != null) {
            adjust.setOrderId(order.getId());
            adjust.setOrderNo(order.getOrderNo());
        } else {
            // BIZ 前缀业务单号：仅登记单号关联，不落商城订单ID，也不参与商城分账
            adjust.setOrderNo(StrUtil.trimToNull(param.getOrderNo()));
        }
        return adjust;
    }

    private void insertAlloc(FinanceCommissionAdjust adjust, BizRole role, ShopOrder order, BigDecimal allocAmount) {
        ShopOrderAllocDetail detail = new ShopOrderAllocDetail();
        detail.setId(IdWorker.getId());
        detail.setTenantId("-1");
        detail.setOrderId(order.getId());
        detail.setOrderNo(order.getOrderNo());
        detail.setBeneficiaryUserId(adjust.getUserId());
        detail.setRoleCode(role.getBeneficiaryCode());
        detail.setRevenueType(BIZ_TYPE);
        detail.setAllocAmount(allocAmount);
        detail.setSettleStatus("SETTLED");
        detail.setRemark("佣金调整:" + adjust.getId());
        orderApi.insertAllocDetail(detail);
        adjust.setAllocDetailId(detail.getId());
        this.updateById(adjust);
    }

    private void fillUserInfo(List<FinanceCommissionAdjust> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        List<Long> userIds = records.stream().map(FinanceCommissionAdjust::getUserId).distinct().collect(Collectors.toList());
        Map<Long, MemberClientUser> userMap = memberClientUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(MemberClientUser::getId, u -> u, (a, b) -> a));
        records.forEach(record -> {
            MemberClientUser user = userMap.get(record.getUserId());
            if (ObjectUtil.isNotEmpty(user)) {
                record.setCid(user.getCid());
                record.setAccount(user.getAccount());
                record.setUserName(user.getName());
            }
        });
    }

    /**
     * 回填角色账户展示信息：账户区域（身份标识）与补扣后余额快照（取自资金流水）。
     */
    private void fillRoleInfo(List<FinanceCommissionAdjust> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        List<String> bizIds = records.stream().map(r -> String.valueOf(r.getId())).collect(Collectors.toList());
        Map<String, BigDecimal> afterMap = financeRoleFlowMapper
                .selectList(new LambdaQueryWrapper<FinanceRoleFlow>()
                        .eq(FinanceRoleFlow::getBizType, BIZ_TYPE)
                        .in(FinanceRoleFlow::getBizId, bizIds))
                .stream()
                .collect(Collectors.toMap(FinanceRoleFlow::getBizId, FinanceRoleFlow::getAfterBalance, (a, b) -> a));
        List<Long> roleIds = records.stream().map(FinanceCommissionAdjust::getRoleId).filter(Objects::nonNull)
                .distinct().collect(Collectors.toList());
        Map<Long, BizRole> roleMap = roleIds.isEmpty() ? Map.of()
                : bizRoleMapper.selectBatchIds(roleIds).stream().collect(Collectors.toMap(BizRole::getId, r -> r, (a, b) -> a));
        records.forEach(record -> {
            record.setRoleBalanceAfter(afterMap.get(String.valueOf(record.getId())));
            BizRole role = roleMap.get(record.getRoleId());
            if (role != null) {
                String region = Stream.of(role.getProvince(), role.getCity(), role.getDistrict())
                        .filter(StrUtil::isNotBlank)
                        .collect(Collectors.joining());
                record.setRoleRegion(region);
            }
        });
    }

    private void transBatch(List<FinanceCommissionAdjust> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        transService.transBatch(records);
    }
}
