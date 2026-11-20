/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.waterpurchase.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletResponse;
import vip.ql.finance.modular.waterpurchase.param.FinanceWaterPurchaseBatchFillFreightParam;
import vip.ql.finance.modular.waterpurchase.param.FinanceWaterPurchaseBatchSettleParam;
import vip.ql.finance.modular.waterpurchase.param.FinanceWaterPurchaseFillFreightParam;
import vip.ql.finance.modular.waterpurchase.param.FinanceWaterPurchaseSettleParam;
import vip.ql.logistics.modular.purchaseorder.entity.LogisticsPurchaseOrder;
import vip.ql.logistics.modular.purchaseorder.param.LogisticsPurchaseOrderPageParam;

import java.io.IOException;

/**
 * 财务Water购买服务
 *
 * @author lyq
 */
public interface FinanceWaterPurchaseService {

    Page<LogisticsPurchaseOrder> page(LogisticsPurchaseOrderPageParam pageParam);

    void fillFreight(FinanceWaterPurchaseFillFreightParam param);

    void settleFreight(String operatorName, FinanceWaterPurchaseSettleParam param);

    void batchFillFreight(FinanceWaterPurchaseBatchFillFreightParam param);

    void batchSettleFreight(String operatorName, FinanceWaterPurchaseBatchSettleParam param);

    void export(LogisticsPurchaseOrderPageParam pageParam, HttpServletResponse response) throws IOException;
}
