/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.commissionadjust.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.finance.modular.commissionadjust.entity.FinanceCommissionAdjust;
import vip.ql.finance.modular.commissionadjust.param.FinanceCommissionAdjustIdParam;
import vip.ql.finance.modular.commissionadjust.param.FinanceCommissionAdjustPageParam;
import vip.ql.finance.modular.commissionadjust.param.FinanceCommissionAdjustParam;
import vip.ql.finance.modular.roleaccount.result.FinanceRoleAccountSummaryResult;

import java.util.List;

/**
 * 佣金补扣 Service
 * @author lyq
 */
public interface FinanceCommissionAdjustService extends IService<FinanceCommissionAdjust> {

    String BIZ_TYPE = "COMMISSION_ADJUST";

    FinanceCommissionAdjust add(FinanceCommissionAdjustParam param);

    FinanceCommissionAdjust deduct(FinanceCommissionAdjustParam param);

    Page<FinanceCommissionAdjust> page(FinanceCommissionAdjustPageParam param);

    FinanceCommissionAdjust detail(FinanceCommissionAdjustIdParam param);

    /**
     * 用户可用招商角色（active / pending_payment）对应的角色账户摘要。
     */
    List<FinanceRoleAccountSummaryResult> roles(Long userId);
}
