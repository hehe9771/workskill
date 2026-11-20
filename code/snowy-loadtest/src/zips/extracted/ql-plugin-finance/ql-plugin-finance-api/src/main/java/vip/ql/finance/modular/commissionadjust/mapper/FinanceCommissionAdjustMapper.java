/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.commissionadjust.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;
import vip.ql.finance.modular.commissionadjust.entity.FinanceCommissionAdjust;

import java.math.BigDecimal;

/**
 * 佣金补扣操作单 Mapper
 */
public interface FinanceCommissionAdjustMapper extends BaseMapper<FinanceCommissionAdjust> {

    @Select("SELECT IFNULL(SUM(balance_amount), 0) FROM finance_commission_adjust "
            + "WHERE delete_flag = 'NOT_DELETE' AND IFNULL(balance_amount, 0) > 0")
    BigDecimal sumBalanceAmount();
}
