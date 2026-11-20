/**
 * 青蓝集团3.0系统开发 **/

package vip.ql.order.feign.provider;



import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import jakarta.annotation.Resource;

import org.springframework.web.bind.annotation.RestController;

import vip.ql.order.api.OrderApi;
import vip.ql.order.api.result.CsOrderCardResult;

import vip.ql.order.api.param.OrderAllocDetailPageParam;

import vip.ql.order.api.param.OrderPortalInvestmentPageParam;

import vip.ql.order.api.param.OrderPortalTeamPageParam;
import vip.ql.order.api.param.ShopProductAccessLine;

import vip.ql.order.feign.OrderFeign;

import vip.ql.order.modular.business.entity.ShopOrderAllocDetail;
import vip.ql.order.modular.business.entity.ShopProductAllocRule;
import vip.ql.order.modular.business.entity.ShopUserProductFirst;

import vip.ql.order.modular.client.command.ShopOrderCreateCommand;

import vip.ql.order.modular.client.command.ShopOrderPreviewCommand;

import vip.ql.order.modular.client.result.ShopOrderClientCreateResult;

import vip.ql.order.modular.client.result.ShopOrderClientPreviewResult;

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

 * 订单 Feign 服务端实现（部署于 ql-order-app）

 *
 * @author lyq
 */

@RestController
public class OrderFeignProvider implements OrderFeign {

    /** 必须按名注入本地实现，避免 OrderFeign extends OrderApi 时注入到 Feign 代理造成自调用死循环 */
    @Resource(name = "orderApiProvider")
    private OrderApi orderApi;

    @Override
    public vip.ql.order.modular.acquisition.result.AcquisitionSummaryResult acquisitionSummary(Long userId) {
        return orderApi.acquisitionSummary(userId);
    }

    @Override
    public java.util.Set<Long> acquisitionBuyerIds(java.util.Collection<Long> userIds) {
        return orderApi.acquisitionBuyerIds(userIds);
    }

    @Override
    public List<vip.ql.order.modular.acquisition.result.AcquisitionBenefitView> acquisitionBenefitViews(Long userId) {
        return orderApi.acquisitionBenefitViews(userId);
    }

    @Override
    public int acquisitionRemain(Long userId, Long benefitItemId) {
        return orderApi.acquisitionRemain(userId, benefitItemId);
    }

    @Override
    public void acquisitionAdjustRemain(Long userId, Long benefitItemId, int delta) {
        orderApi.acquisitionAdjustRemain(userId, benefitItemId, delta);
    }

    @Override
    public void grantCustomerAcquisition(Long userId, Long orderId, String benefitItemId,
                                         String params, Integer qtyOverride, Integer lineQuantity) {
        orderApi.grantCustomerAcquisition(userId, orderId, benefitItemId, params, qtyOverride, lineQuantity);
    }



    @Override

    public ShopOrder getById(Long orderId) {

        return orderApi.getById(orderId);

    }



    @Override

    public ShopOrderRefund getRefund(Long refundId) {

        return orderApi.getRefund(refundId);

    }




    @Override

    public ShopOrder requireById(Long orderId) {

        return orderApi.requireById(orderId);

    }



    @Override

    public ShopOrder getByOrderNo(String orderNo) {

        return orderApi.getByOrderNo(orderNo);

    }



    @Override

    public List<ShopOrder> listByIds(Collection<Long> orderIds) {

        return orderApi.listByIds(orderIds);

    }



    @Override

    public void updateOrder(ShopOrder order) {

        orderApi.updateOrder(order);

    }



    @Override

    public void cancelOrder(Long orderId) {

        orderApi.cancelOrder(orderId);

    }

    @Override
    public void cancelUnpaidOrder(Long orderId) {
        orderApi.cancelUnpaidOrder(orderId);
    }

    @Override
    public void compensateCombinedOnChannelClose(String outTradeNo) {
        orderApi.compensateCombinedOnChannelClose(outTradeNo);
    }



    @Override

    public void onOrderReceipt(ShopOrder order) {

        orderApi.onOrderReceipt(order);

    }



    @Override

    public void onPaySuccessByOutTradeNo(String outTradeNo, Date payTime) {

        orderApi.onPaySuccessByOutTradeNo(outTradeNo, payTime);

    }



    @Override

    public int settleShareholderCofounderDividend(ShopOrder order) {

        return orderApi.settleShareholderCofounderDividend(order);

    }

    @Override
    public BigDecimal avgRepurchaseRate(String period) {
        return orderApi.avgRepurchaseRate(period);
    }

    @Override
    public long countAbnormalDelivery(String period) {
        return orderApi.countAbnormalDelivery(period);
    }

    @Override

    public long countByUserId(Long userId) {

        return orderApi.countByUserId(userId);

    }



    @Override

    public long countPaidByUserId(Long userId) {

        return orderApi.countPaidByUserId(userId);

    }



    @Override

    public List<ShopOrderProduct> listProductsByOrderId(Long orderId) {

        return orderApi.listProductsByOrderId(orderId);

    }



    @Override

    public List<ShopOrderProduct> listProductsByOrderIds(Collection<Long> orderIds) {

        return orderApi.listProductsByOrderIds(orderIds);

    }



    @Override

    public List<ShopOrderAddress> listAddressesByOrderIds(Collection<Long> orderIds) {

        return orderApi.listAddressesByOrderIds(orderIds);

    }



    @Override

    public List<ShopOrderAllocDetail> listAllocDetailsByOrderId(Long orderId) {

        return orderApi.listAllocDetailsByOrderId(orderId);

    }



    @Override

    public List<ShopOrderAllocDetail> listAllocDetailsByOrderIds(Collection<Long> orderIds) {

        return orderApi.listAllocDetailsByOrderIds(orderIds);

    }



    @Override

    public long countBySupplierId(Long supplierId) {

        return orderApi.countBySupplierId(supplierId);

    }



    @Override

    public boolean userPurchasedProduct(Long userId, Long productId) {

        return orderApi.userPurchasedProduct(userId, productId);

    }



    @Override

    public long countPaidByUserIds(Collection<Long> userIds) {

        return orderApi.countPaidByUserIds(userIds);

    }



    @Override

    public List<Map<String, Object>> listPaidIncomeMonthly() {

        return orderApi.listPaidIncomeMonthly();

    }



    @Override

    public List<ShopOrderAddress> listAddressesByRegion(String provinceId, String cityId, String districtId, int limit) {

        return orderApi.listAddressesByRegion(provinceId, cityId, districtId, limit);

    }



    @Override

    public long countByOrderStatus(String orderStatus) {

        return orderApi.countByOrderStatus(orderStatus);

    }



    @Override

    public long countByCreateTimeRange(Date start, Date end, String excludePayStatus) {

        return orderApi.countByCreateTimeRange(start, end, excludePayStatus);

    }



    @Override

    public BigDecimal sumPayAmountByCreateTimeRange(Date start, Date end) {

        return orderApi.sumPayAmountByCreateTimeRange(start, end);

    }



    @Override

    public Map<String, Long> countFirstAndRepurchaseByCreateTimeRange(Date start, Date end) {

        return orderApi.countFirstAndRepurchaseByCreateTimeRange(start, end);

    }



    @Override

    public List<Map<String, Object>> listOrderStatsGrouped(Date start, Date end, String grain) {

        return orderApi.listOrderStatsGrouped(start, end, grain);

    }



    @Override

    public List<ShopOrder> listRecentOrders(int limit) {

        return orderApi.listRecentOrders(limit);

    }



    @Override

    public List<Map<String, Object>> sumAllocAmountGroupByRoleCode(Date monthStart, Date monthEnd) {

        return orderApi.sumAllocAmountGroupByRoleCode(monthStart, monthEnd);

    }



    @Override

    public List<Map<String, Object>> listOrderStatsByUserIds(Collection<Long> userIds) {

        return orderApi.listOrderStatsByUserIds(userIds);

    }



    @Override

    public List<ShopOrderAllocDetail> listAllocDetailsByBeneficiaryUserIds(Collection<Long> userIds) {

        return orderApi.listAllocDetailsByBeneficiaryUserIds(userIds);

    }



    @Override

    public List<Map<String, Object>> listCommissionStatsByUserIds(Collection<Long> userIds) {

        return orderApi.listCommissionStatsByUserIds(userIds);

    }



    @Override

    public long countSupplierOrders(Long supplierId, String orderStatus, Date createStart, Date createEnd, boolean afterSaleFilter) {

        return orderApi.countSupplierOrders(supplierId, orderStatus, createStart, createEnd, afterSaleFilter);

    }



    @Override

    public BigDecimal sumSupplierPayAmount(Long supplierId) {

        return orderApi.sumSupplierPayAmount(supplierId);

    }



    @Override

    public List<Long> listOrderIdsBySupplierId(Long supplierId) {

        return orderApi.listOrderIdsBySupplierId(supplierId);

    }



    @Override

    public List<ShopOrderTrendResult> countOrderTrendBySupplierId(Long supplierId, Date startTime, Date endTime) {

        return orderApi.countOrderTrendBySupplierId(supplierId, startTime, endTime);

    }



    @Override

    public ShopOrderManagePageWrapResult managePage(ShopOrderPageParam pageParam) {

        return orderApi.managePage(pageParam);

    }



    @Override

    public ShopOrderManageDetailResult manageDetail(ShopOrderIdParam idParam) {

        return orderApi.manageDetail(idParam);

    }



    @Override

    public void manageShip(ShopOrderShipParam shipParam) {

        orderApi.manageShip(shipParam);

    }

    @Override
    public ShopOrderBatchPrintLabelResult manageBatchPrintLabelAndShip(ShopOrderBatchPrintLabelParam param) {
        return orderApi.manageBatchPrintLabelAndShip(param);
    }



    @Override

    public byte[] exportManageOrders(ShopOrderPageParam pageParam) {

        return orderApi.exportManageOrders(pageParam);

    }

    @Override

    public ShopOrderBatchShipImportResult batchShipImportForSupplier(ShopOrderBatchShipImportFileParam param) {

        return orderApi.batchShipImportForSupplier(param);

    }

    @Override

    public byte[] buildBatchShipTemplate() {

        return orderApi.buildBatchShipTemplate();

    }



    @Override

    public ShopOrderRefundPageWrapResult refundPageForSupplier(Long supplierId, ShopOrderRefundPageParam pageParam) {

        return orderApi.refundPageForSupplier(supplierId, pageParam);

    }



    @Override

    public ShopOrderAllocDetail getAllocDetailById(Long detailId) {

        return orderApi.getAllocDetailById(detailId);

    }



    @Override

    public void updateAllocDetail(ShopOrderAllocDetail detail) {

        orderApi.updateAllocDetail(detail);

    }

    @Override
    public void syncSkuBarrelSnapshot(Long skuId, BigDecimal baseBarrelQty) {
        orderApi.syncSkuBarrelSnapshot(skuId, baseBarrelQty);
    }



    @Override

    public void insertAllocDetail(ShopOrderAllocDetail detail) {

        orderApi.insertAllocDetail(detail);

    }



    @Override

    public void deleteAllocDetail(Long detailId) {

        orderApi.deleteAllocDetail(detailId);

    }



    @Override

    public List<ShopOrderAllocDetail> listAllocDetailsByBeneficiaryUserId(Long beneficiaryUserId) {

        return orderApi.listAllocDetailsByBeneficiaryUserId(beneficiaryUserId);

    }



    @Override

    public List<ShopOrderAllocDetail> listFirstOrderLotteryAllocs(Long beneficiaryUserId,
                                                                 Collection<Long> allocRuleIds,
                                                                 Date fromInclusive,
                                                                 Date toInclusive) {

        return orderApi.listFirstOrderLotteryAllocs(beneficiaryUserId, allocRuleIds, fromInclusive, toInclusive);

    }



    @Override

    public List<ShopOrderAllocDetail> listAllocDetailsForBeneficiaryOnOrders(Long beneficiaryUserId, Collection<Long> orderIds) {

        return orderApi.listAllocDetailsForBeneficiaryOnOrders(beneficiaryUserId, orderIds);

    }



    @Override

    public List<ShopOrderAllocDetail> listPendingAllocDetailsByBeneficiaryUserId(Long beneficiaryUserId) {

        return orderApi.listPendingAllocDetailsByBeneficiaryUserId(beneficiaryUserId);

    }



    @Override

    public void settlePendingAllocDetailsForBeneficiary(Long beneficiaryUserId, String remark) {

        orderApi.settlePendingAllocDetailsForBeneficiary(beneficiaryUserId, remark);

    }



    @Override

    public Page<ShopOrderAllocDetail> pageAllocDetails(OrderAllocDetailPageParam pageParam) {

        return orderApi.pageAllocDetails(pageParam);

    }



    @Override

    public long countAllocDetailsCreatedSince(Date since) {

        return orderApi.countAllocDetailsCreatedSince(since);

    }



    @Override

    public List<ShopOrderAllocDetail> listSettledAllocDetailsUpdatedBetween(Date start, Date end) {

        return orderApi.listSettledAllocDetailsUpdatedBetween(start, end);

    }

    @Override
    public vip.ql.order.api.result.ShopOrderAllocRangeStatResult settledAllocStatUpdatedBetween(Date start, Date end) {
        return orderApi.settledAllocStatUpdatedBetween(start, end);
    }

    @Override
    public vip.ql.order.api.result.ShopOrderAllocRangeStatResult allocStatBySettleStatus(String settleStatus) {
        return orderApi.allocStatBySettleStatus(settleStatus);
    }



    @Override

    public List<ShopOrderAllocDetail> listPendingAllocDetails() {

        return orderApi.listPendingAllocDetails();

    }

    @Override
    public List<ShopOrderAllocDetail> listDuePendingAllocDetails(Date dueTime) {
        return orderApi.listDuePendingAllocDetails(dueTime);
    }

    @Override
    public int schedulePendingAllocDetails(Long orderId, Collection<String> revenueTypes, Date businessTime) {
        return orderApi.schedulePendingAllocDetails(orderId, revenueTypes, businessTime);
    }



    @Override

    public Map<String, Object> allocDetailTableStats() {

        return orderApi.allocDetailTableStats();

    }



    @Override

    public BigDecimal sumAllocAmountBySettleStatus(String settleStatus) {

        return orderApi.sumAllocAmountBySettleStatus(settleStatus);

    }



    @Override

    public BigDecimal sumAllocAmountByCreateTimeRange(Date start, Date end) {

        return orderApi.sumAllocAmountByCreateTimeRange(start, end);

    }



    @Override

    public List<ShopOrderAllocDetail> listPendingAllocDetailsByRoleCode(String roleCode) {

        return orderApi.listPendingAllocDetailsByRoleCode(roleCode);

    }



    @Override

    public List<ShopOrderAllocDetail> listPendingAllocDetailsForUser(Long userId, String roleCode, Date start, Date end) {

        return orderApi.listPendingAllocDetailsForUser(userId, roleCode, start, end);

    }



    @Override

    public List<ShopOrder> listCompletedOrdersByReceiptTimeRange(Date start, Date end) {

        return orderApi.listCompletedOrdersByReceiptTimeRange(start, end);

    }



    @Override

    public List<ShopOrder> listPaidOrdersByPayTimeRange(Date start, Date end) {

        return orderApi.listPaidOrdersByPayTimeRange(start, end);

    }



    @Override

    public ProductPerfQuotaSnapshot.QuotaResult previewProductPerfQuota(
            String tenantId, Long buyerUserId, Long productId) {
        return orderApi.previewProductPerfQuota(tenantId, buyerUserId, productId);
    }

    @Override
    public List<ShopOrder> listOrdersAwaitingAutoReceive(Date deliveryDeadline) {

        return orderApi.listOrdersAwaitingAutoReceive(deliveryDeadline);

    }



    @Override

    public List<ShopOrder> listUnpaidOrdersToClose(Date createDeadline) {

        return orderApi.listUnpaidOrdersToClose(createDeadline);

    }



    @Override

    public Page<ShopOrder> pageTeamOrders(OrderPortalTeamPageParam param) {

        return orderApi.pageTeamOrders(param);

    }



    @Override

    public List<ShopOrder> listOrdersByUserId(Long userId, boolean excludeStatus90, Integer limit) {

        return orderApi.listOrdersByUserId(userId, excludeStatus90, limit);

    }



    @Override

    public List<ShopOrder> listPaidOrdersByUserIds(Collection<Long> userIds) {

        return orderApi.listPaidOrdersByUserIds(userIds);

    }



    @Override

    public Page<ShopOrder> pageInvestmentOrders(OrderPortalInvestmentPageParam param) {

        return orderApi.pageInvestmentOrders(param);

    }



    @Override

    public ShopOrderClientCreateResult clientCreate(Long userId, String userName, ShopOrderCreateCommand createCommand) {

        return orderApi.clientCreate(userId, userName, createCommand);

    }



    @Override

    public ShopOrderClientPreviewResult clientPreview(Long userId, ShopOrderPreviewCommand previewCommand) {

        return orderApi.clientPreview(userId, previewCommand);

    }

    @Override
    public long countUserProductFirst(Long userId, Long productId, Long excludeOrderId) {
        return orderApi.countUserProductFirst(userId, productId, excludeOrderId);
    }

    @Override
    public List<ShopUserProductFirst> listUserProductFirst(Long userId, Collection<Long> productIds) {
        return orderApi.listUserProductFirst(userId, productIds);
    }

    @Override
    public void replaceProductAllocRules(Long productId, List<ShopProductAllocRule> rules) {
        orderApi.replaceProductAllocRules(productId, rules);
    }

    @Override
    public Long nextOrderSerialId() {
        return orderApi.nextOrderSerialId();
    }

    @Override
    public void saveOrder(ShopOrder order) {
        orderApi.saveOrder(order);
    }

    @Override
    public void saveOrderProduct(ShopOrderProduct product) {
        orderApi.saveOrderProduct(product);
    }

    @Override
    public void saveOrderAddress(ShopOrderAddress address) {
        orderApi.saveOrderAddress(address);
    }

    @Override
    public long countActivePointsExchangeOrders(Long userId, Long pointsProductId) {
        return orderApi.countActivePointsExchangeOrders(userId, pointsProductId);
    }

    @Override
    public long countUnpaidPointsExchangeOrders(Long pointsProductId) {
        return orderApi.countUnpaidPointsExchangeOrders(pointsProductId);
    }

    @Override
    public Page<CsOrderCardResult> pageForCs(Long userId, long current, long size) {
        return orderApi.pageForCs(userId, current, size);
    }

    @Override
    public CsOrderCardResult cardById(Long orderId) {
        return orderApi.cardById(orderId);
    }

    @Override
    public void assertBuyGate(Long userId, Collection<Long> productIds) {
        orderApi.assertBuyGate(userId, productIds);
    }

    @Override
    public void assertBuyQtyAndAudience(Long userId, List<ShopProductAccessLine> lines) {
        orderApi.assertBuyQtyAndAudience(userId, lines);
    }

    @Override
    public String resolvePurchaseScene(Long userId, Long productId) {
        return orderApi.resolvePurchaseScene(userId, productId);
    }

    @Override
    public BigDecimal resolveUnitPrice(Long userId, Long productId, Long skuId) {
        return orderApi.resolveUnitPrice(userId, productId, skuId);
    }

    @Override
    public void uploadWxMiniShipping(Long orderId) {
        orderApi.uploadWxMiniShipping(orderId);
    }

}


