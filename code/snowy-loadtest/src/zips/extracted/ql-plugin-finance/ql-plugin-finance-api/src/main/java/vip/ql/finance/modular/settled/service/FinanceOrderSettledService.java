/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.settled.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import vip.ql.finance.modular.settled.entity.FinanceOrderSettled;
import vip.ql.finance.modular.settled.param.FinanceOrderSettledIdParam;
import vip.ql.finance.modular.settled.param.FinanceOrderSettledPageParam;
import vip.ql.finance.modular.settled.result.FinanceSupplierSettleSummaryResult;
import vip.ql.order.modular.manage.entity.ShopOrder;

import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 订单结算快照Service
 * @author lyq
 */
public interface FinanceOrderSettledService extends IService<FinanceOrderSettled> {

    Page<FinanceOrderSettled> page(FinanceOrderSettledPageParam pageParam);

    void export(FinanceOrderSettledPageParam pageParam, HttpServletResponse response) throws IOException;

    FinanceOrderSettled detail(FinanceOrderSettledIdParam idParam);

    BigDecimal calcSupplierMoney(Long orderId);

    void createOnConfirmReceipt(ShopOrder order, BigDecimal agentMoney, BigDecimal supplierMoney);

    FinanceOrderSettled queryEntity(Serializable id);

    /**
     * 供应商结算概览统计
     */
    FinanceSupplierSettleSummaryResult summary();

    /**
     * 账期到期结算：扫描 PENDING 且 settleAt<=now 的快照，置已结算并写供应商收入流水
     */
    FinanceOrderSettledService.SettleDueResult settleDue();

    /**
     * 售后退款回冲结算单：待结算作废（REFUNDED），已结算写负向收入流水从供应商资金扣回
     * （余额不足扣至负数，待后续结算抵扣）。按件部分退按 ratio 冲减结算金额。
     *
     * @param orderId     订单ID
     * @param fullRefund  是否全额退款：true 整单作废/全额扣回，false 按 ratio 冲减
     * @param ratio       部分退款冲减比例（0-1），fullRefund 为 true 时忽略
     * @param refundKey   幂等键（退款单标识），写入供应商流水描述防止重复扣回
     */
    void reverseOnRefund(Long orderId, boolean fullRefund, java.math.BigDecimal ratio, String refundKey);

    /**
     * 账期结算执行结果
     */
    @lombok.Getter
    @lombok.Setter
    class SettleDueResult {

        /** 到期待结算总数 */
        private int total = 0;

        /** 结算成功数 */
        private int successCount = 0;

        /** 结算异常数 */
        private int errorCount = 0;

        /** 本次结算供应商应结总额 */
        private BigDecimal settledSupplierMoney = BigDecimal.ZERO;
    }
}
