/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.benefitadjust.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.biz.modular.investment.result.BenefitAdjustOptionResult;
import vip.ql.finance.modular.benefitadjust.entity.FinanceBenefitAdjust;
import vip.ql.finance.modular.benefitadjust.param.FinanceBenefitAdjustIdParam;
import vip.ql.finance.modular.benefitadjust.param.FinanceBenefitAdjustPageParam;
import vip.ql.finance.modular.benefitadjust.param.FinanceBenefitAdjustParam;
import vip.ql.finance.modular.roleaccount.result.FinanceRoleAccountSummaryResult;

import java.util.List;

/**
 * 权益调整 Service
 * @author lyq
 */
public interface FinanceBenefitAdjustService extends IService<FinanceBenefitAdjust> {

    FinanceBenefitAdjust add(FinanceBenefitAdjustParam param);

    FinanceBenefitAdjust deduct(FinanceBenefitAdjustParam param);

    Page<FinanceBenefitAdjust> page(FinanceBenefitAdjustPageParam param);

    FinanceBenefitAdjust detail(FinanceBenefitAdjustIdParam param);

    /**
     * 用户可用招商角色（active / pending_payment），规则与佣金调整相同。
     */
    List<FinanceRoleAccountSummaryResult> roles(Long userId);

    List<BenefitAdjustOptionResult> options(Long roleId);
}
