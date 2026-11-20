/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.order.feign;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.common.consts.FeignConstant;
import vip.ql.order.api.OrderApi;
import vip.ql.order.api.param.ShopProductAccessLine;
import vip.ql.order.api.result.CsOrderCardResult;
import vip.ql.order.modular.business.entity.ShopOrderAllocDetail;
import vip.ql.order.modular.business.entity.ShopProductAllocRule;
import vip.ql.order.modular.business.entity.ShopUserProductFirst;
import vip.ql.order.modular.manage.entity.ShopOrder;
import vip.ql.order.modular.manage.entity.ShopOrderAddress;
import vip.ql.order.modular.manage.entity.ShopOrderProduct;
import vip.ql.order.modular.perf.ProductPerfQuotaSnapshot;
import vip.ql.order.modular.manage.param.ShopOrderIdParam;
import vip.ql.order.modular.manage.param.ShopOrderPageParam;
import vip.ql.order.modular.manage.param.ShopOrderShipParam;
import vip.ql.order.modular.manage.param.ShopOrderBatchPrintLabelParam;
import vip.ql.order.modular.manage.param.ShopOrderBatchShipImportFileParam;
import vip.ql.order.modular.manage.result.ShopOrderBatchPrintLabelResult;
import vip.ql.order.modular.manage.result.ShopOrderBatchShipImportResult;
import vip.ql.order.modular.manage.result.ShopOrderManageDetailResult;
import vip.ql.order.modular.manage.result.ShopOrderManagePageWrapResult;
import vip.ql.order.modular.manage.result.ShopOrderTrendResult;
import vip.ql.order.modular.refund.entity.ShopOrderRefund;
import vip.ql.order.modular.refund.param.ShopOrderRefundPageParam;
import vip.ql.order.modular.refund.result.ShopOrderRefundPageWrapResult;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 订单 Feign：其它服务依赖本接口访问 ql-order-app。
 * <p>仅应在调用方进程注册为 Feign Client；ql-order-app 自身通过 {@code @EnableFeignClients}
 * 排除本包，避免自调用。
 *
 * @author lyq
 */
@FeignClient(name = FeignConstant.ORDER_APP, contextId = "OrderFeign", primary = false)
public interface OrderFeign extends OrderApi {

    @Override
    @PostMapping("/feign/order/acquisitionSummary")
    vip.ql.order.modular.acquisition.result.AcquisitionSummaryResult acquisitionSummary(
            @RequestParam(value = "userId", required = false) Long userId);

    @Override
    @PostMapping("/feign/order/acquisitionBuyerIds")
    java.util.Set<Long> acquisitionBuyerIds(@RequestBody java.util.Collection<Long> userIds);

    @Override
    @PostMapping("/feign/order/acquisitionBenefitViews")
    List<vip.ql.order.modular.acquisition.result.AcquisitionBenefitView> acquisitionBenefitViews(
            @RequestParam(value = "userId", required = false) Long userId);

    @Override
    @PostMapping("/feign/order/acquisitionRemain")
    int acquisitionRemain(@RequestParam(value = "userId", required = false) Long userId,
                          @RequestParam(value = "benefitItemId", required = false) Long benefitItemId);

    @Override
    @PostMapping("/feign/order/acquisitionAdjustRemain")
    void acquisitionAdjustRemain(@RequestParam(value = "userId", required = false) Long userId,
                                 @RequestParam(value = "benefitItemId", required = false) Long benefitItemId,
                                 @RequestParam(value = "delta", required = false) int delta);

    @Override
    @PostMapping("/feign/order/grantCustomerAcquisition")
    void grantCustomerAcquisition(@RequestParam(value = "userId", required = false) Long userId,
                                  @RequestParam(value = "orderId", required = false) Long orderId,
                                  @RequestParam(value = "benefitItemId", required = false) String benefitItemId,
                                  @RequestParam(value = "params", required = false) String params,
                                  @RequestParam(value = "qtyOverride", required = false) Integer qtyOverride,
                                  @RequestParam(value = "lineQuantity", required = false) Integer lineQuantity);

    @Override
    @PostMapping("/feign/order/getById")
    ShopOrder getById(@RequestParam(value = "orderId", required = false) Long orderId);

    @Override
    @PostMapping("/feign/order/getRefund")
    ShopOrderRefund getRefund(@RequestParam(value = "refundId", required = false) Long refundId);

    @Override
    @PostMapping("/feign/order/getByOrderNo")
    ShopOrder getByOrderNo(@RequestParam(value = "orderNo", required = false) String orderNo);

    @Override
    @PostMapping("/feign/order/listByIds")
    List<ShopOrder> listByIds(@RequestBody(required = false) Collection<Long> orderIds);

    @Override
    @PostMapping("/feign/order/onOrderReceipt")
    void onOrderReceipt(@RequestBody(required = false) ShopOrder order);

    @Override
    @PostMapping("/feign/order/onPaySuccessByOutTradeNo")
    void onPaySuccessByOutTradeNo(@RequestParam(value = "outTradeNo", required = false) String outTradeNo,
                                 @RequestParam(value = "payTime", required = false) Date payTime);

    @Override
    @PostMapping("/feign/order/settleShareholderCofounderDividend")
    int settleShareholderCofounderDividend(@RequestBody(required = false) ShopOrder order);

    @Override
    @PostMapping("/feign/order/avgRepurchaseRate")
    BigDecimal avgRepurchaseRate(@RequestParam(value = "period", required = false) String period);

    @Override
    @PostMapping("/feign/order/countAbnormalDelivery")
    long countAbnormalDelivery(@RequestParam(value = "period", required = false) String period);

    @Override
    @PostMapping("/feign/order/countByUserId")
    long countByUserId(@RequestParam(value = "userId", required = false) Long userId);

    @Override
    @PostMapping("/feign/order/countPaidByUserId")
    long countPaidByUserId(@RequestParam(value = "userId", required = false) Long userId);

    @Override
    @PostMapping("/feign/order/listProductsByOrderId")
    List<ShopOrderProduct> listProductsByOrderId(@RequestParam(value = "orderId", required = false) Long orderId);

    @Override
    @PostMapping("/feign/order/listProductsByOrderIds")
    List<ShopOrderProduct> listProductsByOrderIds(@RequestBody(required = false) Collection<Long> orderIds);

    @Override
    @PostMapping("/feign/order/listAddressesByOrderIds")
    List<ShopOrderAddress> listAddressesByOrderIds(@RequestBody(required = false) Collection<Long> orderIds);

    @Override
    @PostMapping("/feign/order/listAllocDetailsByOrderId")
    List<ShopOrderAllocDetail> listAllocDetailsByOrderId(@RequestParam(value = "orderId", required = false) Long orderId);

    @Override
    @PostMapping("/feign/order/listAllocDetailsByOrderIds")
    List<ShopOrderAllocDetail> listAllocDetailsByOrderIds(@RequestBody(required = false) Collection<Long> orderIds);

    @Override
    @PostMapping("/feign/order/countBySupplierId")
    long countBySupplierId(@RequestParam(value = "supplierId", required = false) Long supplierId);

    @Override
    @PostMapping("/feign/order/userPurchasedProduct")
    boolean userPurchasedProduct(@RequestParam(value = "userId", required = false) Long userId,
                                 @RequestParam(value = "productId", required = false) Long productId);

    @Override
    @PostMapping("/feign/order/countPaidByUserIds")
    long countPaidByUserIds(@RequestBody(required = false) Collection<Long> userIds);

    @Override
    @PostMapping("/feign/order/listPaidIncomeMonthly")
    List<Map<String, Object>> listPaidIncomeMonthly();

    @Override
    @PostMapping("/feign/order/listAddressesByRegion")
    List<ShopOrderAddress> listAddressesByRegion(@RequestParam(value = "provinceId", required = false) String provinceId,
                                                 @RequestParam(value = "cityId", required = false) String cityId,
                                                 @RequestParam(value = "districtId", required = false) String districtId,
                                                 @RequestParam(value = "limit", required = false) int limit);

    @Override
    @PostMapping("/feign/order/requireById")
    ShopOrder requireById(@RequestParam(value = "orderId", required = false) Long orderId);

    @Override
    @PostMapping("/feign/order/updateOrder")
    void updateOrder(@RequestBody(required = false) ShopOrder order);

    @Override
    @PostMapping("/feign/order/cancelOrder")
    void cancelOrder(@RequestParam(value = "orderId", required = false) Long orderId);

    @PostMapping("/feign/order/cancelUnpaidOrder")
    void cancelUnpaidOrder(@RequestParam(value = "orderId", required = false) Long orderId);

    @Override
    @PostMapping("/feign/order/compensateCombinedOnChannelClose")
    void compensateCombinedOnChannelClose(
            @RequestParam(value = "outTradeNo", required = false) String outTradeNo);

    @Override
    @PostMapping("/feign/order/countByOrderStatus")
    long countByOrderStatus(@RequestParam(value = "orderStatus", required = false) String orderStatus);

    @Override
    @PostMapping("/feign/order/countByCreateTimeRange")
    long countByCreateTimeRange(@RequestParam(value = "start", required = false) Date start,
                                @RequestParam(value = "end", required = false) Date end,
                                @RequestParam(value = "excludePayStatus", required = false) String excludePayStatus);

    @Override
    @PostMapping("/feign/order/sumPayAmountByCreateTimeRange")
    BigDecimal sumPayAmountByCreateTimeRange(@RequestParam(value = "start", required = false) Date start,
                                             @RequestParam(value = "end", required = false) Date end);

    @Override
    @PostMapping("/feign/order/countFirstAndRepurchaseByCreateTimeRange")
    Map<String, Long> countFirstAndRepurchaseByCreateTimeRange(@RequestParam(value = "start", required = false) Date start,
                                                               @RequestParam(value = "end", required = false) Date end);

    @Override
    @PostMapping("/feign/order/listOrderStatsGrouped")
    List<Map<String, Object>> listOrderStatsGrouped(@RequestParam(value = "start", required = false) Date start,
                                                    @RequestParam(value = "end", required = false) Date end,
                                                    @RequestParam(value = "grain", required = false) String grain);

    @Override
    @PostMapping("/feign/order/listRecentOrders")
    List<ShopOrder> listRecentOrders(@RequestParam(value = "limit", required = false) int limit);

    @Override
    @PostMapping("/feign/order/sumAllocAmountGroupByRoleCode")
    List<Map<String, Object>> sumAllocAmountGroupByRoleCode(@RequestParam(value = "monthStart", required = false) Date monthStart,
                                                            @RequestParam(value = "monthEnd", required = false) Date monthEnd);

    @Override
    @PostMapping("/feign/order/listOrderStatsByUserIds")
    List<Map<String, Object>> listOrderStatsByUserIds(@RequestBody(required = false) Collection<Long> userIds);

    @Override
    @PostMapping("/feign/order/listAllocDetailsByBeneficiaryUserIds")
    List<ShopOrderAllocDetail> listAllocDetailsByBeneficiaryUserIds(@RequestBody(required = false) Collection<Long> userIds);

    @Override
    @PostMapping("/feign/order/listCommissionStatsByUserIds")
    List<Map<String, Object>> listCommissionStatsByUserIds(@RequestBody(required = false) Collection<Long> userIds);

    @Override
    @PostMapping("/feign/order/countSupplierOrders")
    long countSupplierOrders(@RequestParam(value = "supplierId", required = false) Long supplierId,
                             @RequestParam(value = "orderStatus", required = false) String orderStatus,
                             @RequestParam(value = "createStart", required = false) Date createStart,
                             @RequestParam(value = "createEnd", required = false) Date createEnd,
                             @RequestParam(value = "afterSaleFilter", required = false) boolean afterSaleFilter);

    @Override
    @PostMapping("/feign/order/sumSupplierPayAmount")
    BigDecimal sumSupplierPayAmount(@RequestParam(value = "supplierId", required = false) Long supplierId);

    @Override
    @PostMapping("/feign/order/listOrderIdsBySupplierId")
    List<Long> listOrderIdsBySupplierId(@RequestParam(value = "supplierId", required = false) Long supplierId);

    @Override
    @PostMapping("/feign/order/countOrderTrendBySupplierId")
    List<ShopOrderTrendResult> countOrderTrendBySupplierId(@RequestParam(value = "supplierId", required = false) Long supplierId,
                                                           @RequestParam(value = "startTime", required = false) Date startTime,
                                                           @RequestParam(value = "endTime", required = false) Date endTime);

    @Override
    @PostMapping("/feign/order/managePage")
    ShopOrderManagePageWrapResult managePage(@RequestBody(required = false) ShopOrderPageParam pageParam);

    @Override
    @PostMapping("/feign/order/manageDetail")
    ShopOrderManageDetailResult manageDetail(@RequestBody(required = false) ShopOrderIdParam idParam);

    @Override
    @PostMapping("/feign/order/manageShip")
    void manageShip(@RequestBody(required = false) ShopOrderShipParam shipParam);

    @Override
    @PostMapping("/feign/order/manageBatchPrintLabelAndShip")
    ShopOrderBatchPrintLabelResult manageBatchPrintLabelAndShip(@RequestBody(required = false) ShopOrderBatchPrintLabelParam param);

    @Override
    @PostMapping(value = "/feign/order/exportManageOrders", produces = org.springframework.http.MediaType.APPLICATION_OCTET_STREAM_VALUE)
    byte[] exportManageOrders(@RequestBody(required = false) ShopOrderPageParam pageParam);

    @Override
    @PostMapping("/feign/order/batchShipImportForSupplier")
    ShopOrderBatchShipImportResult batchShipImportForSupplier(@RequestBody(required = false) ShopOrderBatchShipImportFileParam param);

    @Override
    @PostMapping(value = "/feign/order/buildBatchShipTemplate", produces = org.springframework.http.MediaType.APPLICATION_OCTET_STREAM_VALUE)
    byte[] buildBatchShipTemplate();

    @Override
    @PostMapping("/feign/order/refundPageForSupplier")
    ShopOrderRefundPageWrapResult refundPageForSupplier(@RequestParam(value = "supplierId", required = false) Long supplierId,
                                                        @RequestBody(required = false) ShopOrderRefundPageParam pageParam);

    @Override
    @PostMapping("/feign/order/getAllocDetailById")
    ShopOrderAllocDetail getAllocDetailById(@RequestParam(value = "detailId", required = false) Long detailId);

    @Override
    @PostMapping("/feign/order/updateAllocDetail")
    void updateAllocDetail(@RequestBody(required = false) ShopOrderAllocDetail detail);

    @Override
    @PostMapping("/feign/order/syncSkuBarrelSnapshot")
    void syncSkuBarrelSnapshot(@RequestParam(value = "skuId", required = false) Long skuId,
                               @RequestParam(value = "baseBarrelQty", required = false) BigDecimal baseBarrelQty);

    @Override
    @PostMapping("/feign/order/insertAllocDetail")
    void insertAllocDetail(@RequestBody(required = false) ShopOrderAllocDetail detail);

    @Override
    @PostMapping("/feign/order/deleteAllocDetail")
    void deleteAllocDetail(@RequestParam(value = "detailId", required = false) Long detailId);

    @Override
    @PostMapping("/feign/order/listAllocDetailsByBeneficiaryUserId")
    List<ShopOrderAllocDetail> listAllocDetailsByBeneficiaryUserId(@RequestParam(value = "beneficiaryUserId", required = false) Long beneficiaryUserId);

    @Override
    @PostMapping("/feign/order/listFirstOrderLotteryAllocs")
    List<ShopOrderAllocDetail> listFirstOrderLotteryAllocs(
            @RequestParam(value = "beneficiaryUserId", required = false) Long beneficiaryUserId,
            @RequestBody(required = false) Collection<Long> allocRuleIds,
            @RequestParam(value = "fromInclusive", required = false) Date fromInclusive,
            @RequestParam(value = "toInclusive", required = false) Date toInclusive);

    @Override
    @PostMapping("/feign/order/listAllocDetailsForBeneficiaryOnOrders")
    List<ShopOrderAllocDetail> listAllocDetailsForBeneficiaryOnOrders(@RequestParam(value = "beneficiaryUserId", required = false) Long beneficiaryUserId,
                                                                        @RequestBody(required = false) Collection<Long> orderIds);

    @Override
    @PostMapping("/feign/order/listPendingAllocDetailsByBeneficiaryUserId")
    List<ShopOrderAllocDetail> listPendingAllocDetailsByBeneficiaryUserId(@RequestParam(value = "beneficiaryUserId", required = false) Long beneficiaryUserId);

    @Override
    @PostMapping("/feign/order/settlePendingAllocDetailsForBeneficiary")
    void settlePendingAllocDetailsForBeneficiary(@RequestParam(value = "beneficiaryUserId", required = false) Long beneficiaryUserId,
                                                 @RequestParam(value = "remark", required = false) String remark);

    @Override
    @PostMapping("/feign/order/pageAllocDetails")
    Page<ShopOrderAllocDetail> pageAllocDetails(@RequestBody(required = false) vip.ql.order.api.param.OrderAllocDetailPageParam pageParam);

    @Override
    @PostMapping("/feign/order/countAllocDetailsCreatedSince")
    long countAllocDetailsCreatedSince(@RequestParam(value = "since", required = false) Date since);

    @Override
    @PostMapping("/feign/order/listSettledAllocDetailsUpdatedBetween")
    List<ShopOrderAllocDetail> listSettledAllocDetailsUpdatedBetween(@RequestParam(value = "start", required = false) Date start,
                                                                     @RequestParam(value = "end", required = false) Date end);

    @Override
    @PostMapping("/feign/order/settledAllocStatUpdatedBetween")
    vip.ql.order.api.result.ShopOrderAllocRangeStatResult settledAllocStatUpdatedBetween(
            @RequestParam(value = "start", required = false) Date start,
            @RequestParam(value = "end", required = false) Date end);

    @Override
    @PostMapping("/feign/order/allocStatBySettleStatus")
    vip.ql.order.api.result.ShopOrderAllocRangeStatResult allocStatBySettleStatus(
            @RequestParam(value = "settleStatus", required = false) String settleStatus);

    @Override
    @PostMapping("/feign/order/listPendingAllocDetails")
    List<ShopOrderAllocDetail> listPendingAllocDetails();

    @PostMapping("/feign/order/listDuePendingAllocDetails")
    List<ShopOrderAllocDetail> listDuePendingAllocDetails(@RequestParam(value = "dueTime", required = false) Date dueTime);

    @Override
    @PostMapping("/feign/order/schedulePendingAllocDetails")
    int schedulePendingAllocDetails(@RequestParam(value = "orderId", required = false) Long orderId,
                                    @RequestBody(required = false) Collection<String> revenueTypes,
                                    @RequestParam(value = "businessTime", required = false) Date businessTime);

    @Override
    @PostMapping("/feign/order/allocDetailTableStats")
    Map<String, Object> allocDetailTableStats();

    @Override
    @PostMapping("/feign/order/sumAllocAmountBySettleStatus")
    BigDecimal sumAllocAmountBySettleStatus(@RequestParam(value = "settleStatus", required = false) String settleStatus);

    @Override
    @PostMapping("/feign/order/sumAllocAmountByCreateTimeRange")
    BigDecimal sumAllocAmountByCreateTimeRange(@RequestParam(value = "start", required = false) Date start,
                                               @RequestParam(value = "end", required = false) Date end);

    @Override
    @PostMapping("/feign/order/listPendingAllocDetailsByRoleCode")
    List<ShopOrderAllocDetail> listPendingAllocDetailsByRoleCode(@RequestParam(value = "roleCode", required = false) String roleCode);

    @Override
    @PostMapping("/feign/order/listPendingAllocDetailsForUser")
    List<ShopOrderAllocDetail> listPendingAllocDetailsForUser(@RequestParam(value = "userId", required = false) Long userId,
                                                              @RequestParam(value = "roleCode", required = false) String roleCode,
                                                              @RequestParam(value = "start", required = false) Date start,
                                                              @RequestParam(value = "end", required = false) Date end);

    @Override
    @PostMapping("/feign/order/listCompletedOrdersByReceiptTimeRange")
    List<ShopOrder> listCompletedOrdersByReceiptTimeRange(@RequestParam(value = "start", required = false) Date start,
                                                          @RequestParam(value = "end", required = false) Date end);

    @Override
    @PostMapping("/feign/order/listPaidOrdersByPayTimeRange")
    List<ShopOrder> listPaidOrdersByPayTimeRange(@RequestParam(value = "start", required = false) Date start,
                                                 @RequestParam(value = "end", required = false) Date end);

    @Override
    @PostMapping("/feign/order/previewProductPerfQuota")
    ProductPerfQuotaSnapshot.QuotaResult previewProductPerfQuota(
            @RequestParam(value = "tenantId", required = false) String tenantId,
            @RequestParam(value = "buyerUserId", required = false) Long buyerUserId,
            @RequestParam(value = "productId", required = false) Long productId);

    @Override
    @PostMapping("/feign/order/listOrdersAwaitingAutoReceive")
    List<ShopOrder> listOrdersAwaitingAutoReceive(@RequestParam(value = "deliveryDeadline", required = false) Date deliveryDeadline);

    @Override
    @PostMapping("/feign/order/listUnpaidOrdersToClose")
    List<ShopOrder> listUnpaidOrdersToClose(@RequestParam(value = "createDeadline", required = false) Date createDeadline);

    @Override
    @PostMapping("/feign/order/pageTeamOrders")
    Page<ShopOrder> pageTeamOrders(@RequestBody(required = false) vip.ql.order.api.param.OrderPortalTeamPageParam param);

    @Override
    @PostMapping("/feign/order/listOrdersByUserId")
    List<ShopOrder> listOrdersByUserId(@RequestParam(value = "userId", required = false) Long userId,
                                       @RequestParam(value = "excludeStatus90", required = false) boolean excludeStatus90,
                                       @RequestParam(value = "limit", required = false) Integer limit);

    @Override
    @PostMapping("/feign/order/listPaidOrdersByUserIds")
    List<ShopOrder> listPaidOrdersByUserIds(@RequestBody(required = false) Collection<Long> userIds);

    @Override
    @PostMapping("/feign/order/pageInvestmentOrders")
    Page<ShopOrder> pageInvestmentOrders(@RequestBody(required = false) vip.ql.order.api.param.OrderPortalInvestmentPageParam param);

    @Override
    @PostMapping("/feign/order/clientCreate")
    vip.ql.order.modular.client.result.ShopOrderClientCreateResult clientCreate(@RequestParam(value = "userId", required = false) Long userId,
                                                                                @RequestParam(value = "userName", required = false) String userName,
                                                                                @RequestBody(required = false) vip.ql.order.modular.client.command.ShopOrderCreateCommand createCommand);

    @Override
    @PostMapping("/feign/order/clientPreview")
    vip.ql.order.modular.client.result.ShopOrderClientPreviewResult clientPreview(@RequestParam(value = "userId", required = false) Long userId,
                                                                                  @RequestBody(required = false) vip.ql.order.modular.client.command.ShopOrderPreviewCommand previewCommand);

    @Override
    @PostMapping("/feign/order/countUserProductFirst")
    long countUserProductFirst(@RequestParam(value = "userId", required = false) Long userId,
                               @RequestParam(value = "productId", required = false) Long productId,
                               @RequestParam(value = "excludeOrderId", required = false) Long excludeOrderId);

    @Override
    @PostMapping("/feign/order/listUserProductFirst")
    List<ShopUserProductFirst> listUserProductFirst(@RequestParam(value = "userId", required = false) Long userId,
                                                    @RequestBody(required = false) Collection<Long> productIds);

    @Override
    @PostMapping("/feign/order/replaceProductAllocRules")
    void replaceProductAllocRules(@RequestParam(value = "productId", required = false) Long productId,
                                  @RequestBody(required = false) List<ShopProductAllocRule> rules);

    @Override
    @PostMapping("/feign/order/nextOrderSerialId")
    Long nextOrderSerialId();

    @Override
    @PostMapping("/feign/order/saveOrder")
    void saveOrder(@RequestBody(required = false) ShopOrder order);

    @Override
    @PostMapping("/feign/order/saveOrderProduct")
    void saveOrderProduct(@RequestBody(required = false) ShopOrderProduct product);

    @Override
    @PostMapping("/feign/order/saveOrderAddress")
    void saveOrderAddress(@RequestBody(required = false) ShopOrderAddress address);

    @Override
    @PostMapping("/feign/order/countActivePointsExchangeOrders")
    long countActivePointsExchangeOrders(@RequestParam(value = "userId", required = false) Long userId,
                                         @RequestParam(value = "pointsProductId", required = false) Long pointsProductId);

    @Override
    @PostMapping("/feign/order/countUnpaidPointsExchangeOrders")
    long countUnpaidPointsExchangeOrders(
            @RequestParam(value = "pointsProductId", required = false) Long pointsProductId);

    @Override
    @PostMapping("/feign/order/pageForCs")
    Page<CsOrderCardResult> pageForCs(@RequestParam(value = "userId", required = false) Long userId,
                                      @RequestParam(value = "current", required = false) long current,
                                      @RequestParam(value = "size", required = false) long size);

    @Override
    @PostMapping("/feign/order/cardById")
    CsOrderCardResult cardById(@RequestParam(value = "orderId", required = false) Long orderId);

    @Override
    @PostMapping("/feign/order/assertBuyGate")
    void assertBuyGate(@RequestParam(value = "userId", required = false) Long userId,
                       @RequestBody(required = false) Collection<Long> productIds);

    @Override
    @PostMapping("/feign/order/assertBuyQtyAndAudience")
    void assertBuyQtyAndAudience(@RequestParam(value = "userId", required = false) Long userId,
                                 @RequestBody(required = false) List<ShopProductAccessLine> lines);

    @Override
    @PostMapping("/feign/order/resolvePurchaseScene")
    String resolvePurchaseScene(@RequestParam(value = "userId", required = false) Long userId,
                                @RequestParam(value = "productId", required = false) Long productId);

    @Override
    @PostMapping("/feign/order/resolveUnitPrice")
    BigDecimal resolveUnitPrice(@RequestParam(value = "userId", required = false) Long userId,
                                @RequestParam(value = "productId", required = false) Long productId,
                                @RequestParam(value = "skuId", required = false) Long skuId);

    @Override
    @PostMapping("/feign/order/uploadWxMiniShipping")
    void uploadWxMiniShipping(@RequestParam(value = "orderId", required = false) Long orderId);
}
