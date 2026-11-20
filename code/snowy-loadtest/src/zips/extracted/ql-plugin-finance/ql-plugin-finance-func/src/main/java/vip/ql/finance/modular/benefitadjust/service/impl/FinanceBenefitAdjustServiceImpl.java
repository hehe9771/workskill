/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.benefitadjust.service.impl;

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
import vip.ql.biz.modular.investment.api.BenefitAdjustApi;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.biz.modular.investment.param.BenefitAdjustApplyParam;
import vip.ql.biz.modular.investment.result.BenefitAdjustApplyResult;
import vip.ql.biz.modular.investment.result.BenefitAdjustOptionResult;
import vip.ql.biz.modular.investment.mapper.BizRoleMapper;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.finance.modular.benefitadjust.entity.FinanceBenefitAdjust;
import vip.ql.finance.modular.benefitadjust.enums.FinanceBenefitAdjustDirectionEnum;
import vip.ql.finance.modular.benefitadjust.mapper.FinanceBenefitAdjustMapper;
import vip.ql.finance.modular.benefitadjust.param.FinanceBenefitAdjustIdParam;
import vip.ql.finance.modular.benefitadjust.param.FinanceBenefitAdjustPageParam;
import vip.ql.finance.modular.benefitadjust.param.FinanceBenefitAdjustParam;
import vip.ql.finance.modular.benefitadjust.service.FinanceBenefitAdjustService;
import vip.ql.finance.modular.roleaccount.result.FinanceRoleAccountSummaryResult;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleAccountService;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleResolveService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 权益调整 Service 实现。
 * <p>
 * 先 {@code applyAdjust} 再 {@code save}：同一事务内履约失败不会留下脏调整单。
 * Spec「先落调整单再履约」的语义是同一事务回滚；实现用先履约再落单更安全。
 *
 * @author lyq
 */
@Service
public class FinanceBenefitAdjustServiceImpl extends ServiceImpl<FinanceBenefitAdjustMapper, FinanceBenefitAdjust>
        implements FinanceBenefitAdjustService {

    private static final BigDecimal MIN_AMOUNT = new BigDecimal("0.01");
    private static final Set<String> PAY_METHODS = Set.of("WECHAT", "ALIPAY", "CASH", "BANK", "OFFLINE");
    private static final List<String> ROLE_ACTIVE_STATUSES = List.of("active", "pending_payment");

    @Resource
    private FinanceRoleResolveService financeRoleResolveService;

    @Resource
    private BenefitAdjustApi benefitAdjustApi;

    @Resource
    private BizRoleMapper bizRoleMapper;

    @Resource
    private FinanceRoleAccountService financeRoleAccountService;

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private TransService transService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public FinanceBenefitAdjust add(FinanceBenefitAdjustParam param) {
        validateOptionalPay(param);
        return persist(param, FinanceBenefitAdjustDirectionEnum.ADD.getValue());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public FinanceBenefitAdjust deduct(FinanceBenefitAdjustParam param) {
        validateOptionalPay(param);
        return persist(param, FinanceBenefitAdjustDirectionEnum.DEDUCT.getValue());
    }

    @Override
    public Page<FinanceBenefitAdjust> page(FinanceBenefitAdjustPageParam param) {
        QueryWrapper<FinanceBenefitAdjust> qw = new QueryWrapper<FinanceBenefitAdjust>().checkSqlInjection();
        if (param.getUserId() != null) {
            qw.lambda().eq(FinanceBenefitAdjust::getUserId, param.getUserId());
        }
        if (ObjectUtil.isNotEmpty(param.getDirection())) {
            qw.lambda().eq(FinanceBenefitAdjust::getDirection, param.getDirection());
        }
        if (ObjectUtil.isNotEmpty(param.getBenefitType())) {
            qw.lambda().eq(FinanceBenefitAdjust::getBenefitType, param.getBenefitType());
        }
        qw.lambda().orderByDesc(FinanceBenefitAdjust::getCreateTime);
        Page<FinanceBenefitAdjust> page = this.page(CommonPageRequest.defaultPage(), qw);
        fillUserInfo(page.getRecords());
        transBatch(page.getRecords());
        return page;
    }

    @Override
    public FinanceBenefitAdjust detail(FinanceBenefitAdjustIdParam param) {
        FinanceBenefitAdjust entity = this.getById(param.getId());
        if (ObjectUtil.isEmpty(entity)) {
            throw new CommonException("权益调整单不存在，id值为：{}", param.getId());
        }
        fillUserInfo(List.of(entity));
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

    @Override
    public List<BenefitAdjustOptionResult> options(Long roleId) {
        return benefitAdjustApi.listAdjustOptions(roleId);
    }

    private FinanceBenefitAdjust persist(FinanceBenefitAdjustParam param, String direction) {
        BizRole role = financeRoleResolveService.requireOwnedActiveRole(param.getUserId(), param.getRoleId());
        BenefitAdjustApplyResult applied = benefitAdjustApi.applyAdjust(toApply(param, direction));
        FinanceBenefitAdjust adjust = newAdjust(param, role, applied, direction);
        this.save(adjust);
        return adjust;
    }

    private void validateOptionalPay(FinanceBenefitAdjustParam param) {
        if (StrUtil.isNotBlank(param.getPayMethod()) && !PAY_METHODS.contains(param.getPayMethod())) {
            throw new CommonException("支付方式不正确");
        }
    }

    private static boolean hasAmount(BigDecimal amount) {
        return amount != null && amount.compareTo(MIN_AMOUNT) >= 0;
    }

    private static boolean validPayMethod(String payMethod) {
        return StrUtil.isNotBlank(payMethod) && PAY_METHODS.contains(payMethod);
    }

    private BenefitAdjustApplyParam toApply(FinanceBenefitAdjustParam param, String direction) {
        BenefitAdjustApplyParam apply = new BenefitAdjustApplyParam();
        apply.setUserId(param.getUserId());
        apply.setRoleId(param.getRoleId());
        apply.setBenefitType(param.getBenefitType());
        apply.setQuotaKind(param.getQuotaKind());
        apply.setItemId(param.getItemId());
        apply.setDirection(direction);
        apply.setQty(param.getQty());
        return apply;
    }

    private FinanceBenefitAdjust newAdjust(FinanceBenefitAdjustParam param, BizRole role,
                                           BenefitAdjustApplyResult applied, String direction) {
        FinanceBenefitAdjust adjust = new FinanceBenefitAdjust();
        adjust.setId(IdWorker.getId());
        adjust.setTenantId("-1");
        adjust.setUserId(param.getUserId());
        adjust.setRoleId(param.getRoleId());
        adjust.setRoleCode(role.getBeneficiaryCode());
        adjust.setBenefitType(StrUtil.blankToDefault(applied.getBenefitType(), param.getBenefitType()));
        adjust.setQuotaKind(StrUtil.blankToDefault(applied.getQuotaKind(), param.getQuotaKind()));
        adjust.setItemId(applied.getItemId() == null ? param.getItemId() : Long.valueOf(applied.getItemId()));
        adjust.setItemName(applied.getItemName());
        adjust.setBindingId(applied.getBindingId() == null ? null : Long.valueOf(applied.getBindingId()));
        adjust.setDirection(direction);
        adjust.setQty(param.getQty());
        adjust.setQtyBefore(applied.getQtyBefore());
        adjust.setQtyAfter(applied.getQtyAfter());
        adjust.setRemark(param.getRemark());
        if (hasAmount(param.getAmount())) {
            adjust.setAmount(param.getAmount());
        }
        if (validPayMethod(param.getPayMethod())) {
            adjust.setPayMethod(param.getPayMethod());
        }
        return adjust;
    }

    private void fillUserInfo(List<FinanceBenefitAdjust> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        List<Long> userIds = records.stream().map(FinanceBenefitAdjust::getUserId).distinct().collect(Collectors.toList());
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

    private void transBatch(List<FinanceBenefitAdjust> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        transService.transBatch(records);
    }
}
