/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import org.springframework.stereotype.Component;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.biz.modular.investment.enums.BizRoleCategoryEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.api.FinanceMemberSupportApi;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.member.modular.balance.result.MemberBalanceGiftConfigResult;
import vip.ql.member.modular.balance.service.MemberClientGiftGuard;

import java.util.ArrayList;
import java.util.List;

/**
 * 会员C端礼Guard实现
 *
 * @author lyq
 */
@Component
public class MemberClientGiftGuardImpl implements MemberClientGiftGuard {

    private final FinanceMemberSupportApi financeMemberSupportApi;

    public MemberClientGiftGuardImpl(FinanceMemberSupportApi financeMemberSupportApi) {
        this.financeMemberSupportApi = financeMemberSupportApi;
    }

    @Override
    public void assertAllowed(Long loginUserId, Long fromRoleId) {
        FinanceTransferFeeRulesResult rules = financeMemberSupportApi.getTransferFeeRules();
        if (rules == null || !Boolean.TRUE.equals(rules.getGiftEnabled())) {
            throw new CommonException("余额转赠未开启");
        }
        List<String> codes = rules.getGiftRoleCodes() == null ? new ArrayList<>() : rules.getGiftRoleCodes();
        if (fromRoleId == null) {
            if (!codes.contains(CODE_USER)) {
                throw new CommonException("当前身份不允许转赠");
            }
            return;
        }
        BizRole role = financeMemberSupportApi.requireOwnedActiveRole(loginUserId, fromRoleId);
        String beneficiaryCode = BizRoleCategoryEnum.resolveBeneficiaryCode(role);
        if (StrUtil.isBlank(beneficiaryCode) || !codes.contains(beneficiaryCode)) {
            throw new CommonException("当前身份不允许转赠");
        }
    }

    @Override
    public MemberBalanceGiftConfigResult giftConfig() {
        FinanceTransferFeeRulesResult rules = financeMemberSupportApi.getTransferFeeRules();
        MemberBalanceGiftConfigResult result = new MemberBalanceGiftConfigResult();
        if (rules == null) {
            result.setGiftEnabled(false);
            result.setGiftRoleCodes(new ArrayList<>());
            result.setBalanceWithdrawEnabled(false);
            return result;
        }
        result.setGiftEnabled(Boolean.TRUE.equals(rules.getGiftEnabled()));
        result.setGiftRoleCodes(CollUtil.isEmpty(rules.getGiftRoleCodes())
                ? new ArrayList<>()
                : new ArrayList<>(rules.getGiftRoleCodes()));
        result.setBalanceWithdrawEnabled(Boolean.TRUE.equals(rules.getBalanceWithdrawEnabled()));
        return result;
    }
}
