/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.settled.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import vip.ql.finance.modular.settled.entity.FinanceOrderSettled;
import vip.ql.finance.modular.settled.result.FinanceSupplierSettleGroupResult;

import java.util.Date;
import java.util.List;

/**
 * 订单结算快照Mapper
 */
public interface FinanceOrderSettledMapper extends BaseMapper<FinanceOrderSettled> {

    /**
     * 待结算 -> 已结算 条件更新（防并发）
     */
    int markSettled(@Param("id") Long id, @Param("settleTime") Date settleTime);

    /**
     * 结算单冲销：PENDING/SETTLED -> REFUNDED 条件更新（防并发、防重复冲销）
     */
    int markRefunded(@Param("id") Long id, @Param("fromStatus") String fromStatus);

    /**
     * 按供应商分组统计待结算/已结算订单数、金额与最近结算时间
     */
    List<FinanceSupplierSettleGroupResult> supplierSettleGroupSummary();
}
