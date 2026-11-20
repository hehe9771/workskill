/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.order.api.context;



import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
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

 * OrderApi 上下文 Bean：非 order-app 进程内通过 Feign 访问 ql-order-app。

 *
 * @author lyq
 */

@Component
@Primary
@RequiredArgsConstructor
@ConditionalOnMissingBean(name = "orderApiProvider")
public class OrderApiContextBean implements OrderApi {



    private final OrderFeign orderFeign;

    @Override
    public vip.ql.order.modular.acquisition.result.AcquisitionSummaryResult acquisitionSummary(Long userId) {
        return orderFeign.acquisitionSummary(userId);
    }

    @Override
    public java.util.Set<Long> acquisitionBuyerIds(java.util.Collection<Long> userIds) {
        return orderFeign.acquisitionBuyerIds(userIds);
    }

    @Override
    public List<vip.ql.order.modular.acquisition.result.AcquisitionBenefitView> acquisitionBenefitViews(Long userId) {
        return orderFeign.acquisitionBenefitViews(userId);
    }

    @Override
    public int acquisitionRemain(Long userId, Long benefitItemId) {
        return orderFeign.acquisitionRemain(userId, benefitItemId);
    }

    @Override
    public void acquisitionAdjustRemain(Long userId, Long benefitItemId, int delta) {
        orderFeign.acquisitionAdjustRemain(userId, benefitItemId, delta);
    }

    @Override
    public void grantCustomerAcquisition(Long userId, Long orderId, String benefitItemId,
                                         String params, Integer qtyOverride, Integer lineQuantity) {
        orderFeign.grantCustomerAcquisition(userId, orderId, benefitItemId, params, qtyOverride, lineQuantity);
    }



    @Override

    public ShopOrder getById(Long orderId) {

        return orderFeign.getById(orderId);

    }



    @Override

    public ShopOrderRefund getRefund(Long refundId) {

        return orderFeign.getRefund(refundId);

    }




    @Override

    public ShopOrder requireById(Long orderId) {

        return orderFeign.requireById(orderId);

    }



    @Override

    public ShopOrder getByOrderNo(String orderNo) {

        return orderFeign.getByOrderNo(orderNo);

    }



    @Override

    public List<ShopOrder> listByIds(Collection<Long> orderIds) {

        return orderFeign.listByIds(orderIds);

    }



    @Override

    public void updateOrder(ShopOrder order) {

        orderFeign.updateOrder(order);

    }



    @Override

    public void cancelOrder(Long orderId) {

        orderFeign.cancelOrder(orderId);

    }

    @Override
    public void cancelUnpaidOrder(Long orderId) {
        orderFeign.cancelUnpaidOrder(orderId);
    }

    @Override
    public void compensateCombinedOnChannelClose(String outTradeNo) {
        orderFeign.compensateCombinedOnChannelClose(outTradeNo);
    }



    @Override

    public void onOrderReceipt(ShopOrder order) {

        orderFeign.onOrderReceipt(order);

    }



    @Override

    public void onPaySuccessByOutTradeNo(String outTradeNo, Date payTime) {

        orderFeign.onPaySuccessByOutTradeNo(outTradeNo, payTime);

    }



    @Override

    public int settleShareholderCofounderDividend(ShopOrder order) {

        return orderFeign.settleShareholderCofounderDividend(order);

    }

    @Override
    public BigDecimal avgRepurchaseRate(String period) {
        return orderFeign.avgRepurchaseRate(period);
    }

    @Override
    public long countAbnormalDelivery(String period) {
        return orderFeign.countAbnormalDelivery(period);
    }

    @Override

    public long countByUserId(Long userId) {

        return orderFeign.countByUserId(userId);

    }



    @Override

    public long countPaidByUserId(Long userId) {

        return orderFeign.countPaidByUserId(userId);

    }



    @Override

    public List<ShopOrderProduct> listProductsByOrderId(Long orderId) {

        return orderFeign.listProductsByOrderId(orderId);

    }



    @Override

    public List<ShopOrderProduct> listProductsByOrderIds(Collection<Long> orderIds) {

        return orderFeign.listProductsByOrderIds(orderIds);

    }



    @Override

    public List<ShopOrderAddress> listAddressesByOrderIds(Collection<Long> orderIds) {

        return orderFeign.listAddressesByOrderIds(orderIds);

    }



    @Override

    public List<ShopOrderAllocDetail> listAllocDetailsByOrderId(Long orderId) {

        return orderFeign.listAllocDetailsByOrderId(orderId);

    }



    @Override

    public List<ShopOrderAllocDetail> listAllocDetailsByOrderIds(Collection<Long> orderIds) {

        return orderFeign.listAllocDetailsByOrderIds(orderIds);

    }



    @Override

    public long countBySupplierId(Long supplierId) {

        return orderFeign.countBySupplierId(supplierId);

    }



    @Override

    public boolean userPurchasedProduct(Long userId, Long productId) {

        return orderFeign.userPurchasedProduct(userId, productId);

    }



    @Override

    public long countPaidByUserIds(Collection<Long> userIds) {

        return orderFeign.countPaidByUserIds(userIds);

    }



    @Override

    public List<Map<String, Object>> listPaidIncomeMonthly() {

        return orderFeign.listPaidIncomeMonthly();

    }



    @Override

    public List<ShopOrderAddress> listAddressesByRegion(String provinceId, String cityId, String districtId, int limit) {

        return orderFeign.listAddressesByRegion(provinceId, cityId, districtId, limit);

    }



    @Override

    public long countByOrderStatus(String orderStatus) {

        return orderFeign.countByOrderStatus(orderStatus);

    }



    @Override

    public long countByCreateTimeRange(Date start, Date end, String excludePayStatus) {

        return orderFeign.countByCreateTimeRange(start, end, excludePayStatus);

    }



    @Override

    public BigDecimal sumPayAmountByCreateTimeRange(Date start, Date end) {

        return orderFeign.sumPayAmountByCreateTimeRange(start, end);

    }



    @Override

    public Map<String, Long> countFirstAndRepurchaseByCreateTimeRange(Date start, Date end) {

        return orderFeign.countFirstAndRepurchaseByCreateTimeRange(start, end);

    }



    @Override

    public List<Map<String, Object>> listOrderStatsGrouped(Date start, Date end, String grain) {

        return orderFeign.listOrderStatsGrouped(start, end, grain);

    }



    @Override

    public List<ShopOrder> listRecentOrders(int limit) {

        return orderFeign.listRecentOrders(limit);

    }



    @Override

    public List<Map<String, Object>> sumAllocAmountGroupByRoleCode(Date monthStart, Date monthEnd) {

        return orderFeign.sumAllocAmountGroupByRoleCode(monthStart, monthEnd);

    }



    @Override

    public List<Map<String, Object>> listOrderStatsByUserIds(Collection<Long> userIds) {

        return orderFeign.listOrderStatsByUserIds(userIds);

    }



    @Override

    public List<ShopOrderAllocDetail> listAllocDetailsByBeneficiaryUserIds(Collection<Long> userIds) {

        return orderFeign.listAllocDetailsByBeneficiaryUserIds(userIds);

    }



    @Override

    public List<Map<String, Object>> listCommissionStatsByUserIds(Collection<Long> userIds) {

        return orderFeign.listCommissionStatsByUserIds(userIds);

    }



    @Override

    public long countSupplierOrders(Long supplierId, String orderStatus, Date createStart, Date createEnd, boolean afterSaleFilter) {

        return orderFeign.countSupplierOrders(supplierId, orderStatus, createStart, createEnd, afterSaleFilter);

    }



    @Override

    public BigDecimal sumSupplierPayAmount(Long supplierId) {

        return orderFeign.sumSupplierPayAmount(supplierId);

    }



    @Override

    public List<Long> listOrderIdsBySupplierId(Long supplierId) {

        return orderFeign.listOrderIdsBySupplierId(supplierId);

    }



    @Override

    public List<ShopOrderTrendResult> countOrderTrendBySupplierId(Long supplierId, Date startTime, Date endTime) {

        return orderFeign.countOrderTrendBySupplierId(supplierId, startTime, endTime);

    }



    @Override

    public ShopOrderManagePageWrapResult managePage(ShopOrderPageParam pageParam) {

        return orderFeign.managePage(pageParam);

    }



    @Override

    public ShopOrderManageDetailResult manageDetail(ShopOrderIdParam idParam) {

        return orderFeign.manageDetail(idParam);

    }



    @Override

    public void manageShip(ShopOrderShipParam shipParam) {

        orderFeign.manageShip(shipParam);

    }

    @Override
    public ShopOrderBatchPrintLabelResult manageBatchPrintLabelAndShip(ShopOrderBatchPrintLabelParam param) {
        return orderFeign.manageBatchPrintLabelAndShip(param);
    }



    @Override

    public byte[] exportManageOrders(ShopOrderPageParam pageParam) {

        return orderFeign.exportManageOrders(pageParam);

    }

    @Override

    public ShopOrderBatchShipImportResult batchShipImportForSupplier(ShopOrderBatchShipImportFileParam param) {

        return orderFeign.batchShipImportForSupplier(param);

    }

    @Override

    public byte[] buildBatchShipTemplate() {

        return orderFeign.buildBatchShipTemplate();

    }



    @Override

    public ShopOrderRefundPageWrapResult refundPageForSupplier(Long supplierId, ShopOrderRefundPageParam pageParam) {

        return orderFeign.refundPageForSupplier(supplierId, pageParam);

    }



    @Override

    public ShopOrderAllocDetail getAllocDetailById(Long detailId) {

        return orderFeign.getAllocDetailById(detailId);

    }



    @Override

    public void updateAllocDetail(ShopOrderAllocDetail detail) {

        orderFeign.updateAllocDetail(detail);

    }

    @Override
    public void syncSkuBarrelSnapshot(Long skuId, BigDecimal baseBarrelQty) {
        orderFeign.syncSkuBarrelSnapshot(skuId, baseBarrelQty);
    }



    @Override

    public void insertAllocDetail(ShopOrderAllocDetail detail) {

        orderFeign.insertAllocDetail(detail);

    }



    @Override

    public void deleteAllocDetail(Long detailId) {

        orderFeign.deleteAllocDetail(detailId);

    }



    @Override

    public List<ShopOrderAllocDetail> listAllocDetailsByBeneficiaryUserId(Long beneficiaryUserId) {

        return orderFeign.listAllocDetailsByBeneficiaryUserId(beneficiaryUserId);

    }



    @Override

    public List<ShopOrderAllocDetail> listFirstOrderLotteryAllocs(Long beneficiaryUserId,
                                                                 Collection<Long> allocRuleIds,
                                                                 Date fromInclusive,
                                                                 Date toInclusive) {

        return orderFeign.listFirstOrderLotteryAllocs(beneficiaryUserId, allocRuleIds, fromInclusive, toInclusive);

    }



    @Override

    public List<ShopOrderAllocDetail> listAllocDetailsForBeneficiaryOnOrders(Long beneficiaryUserId, Collection<Long> orderIds) {

        return orderFeign.listAllocDetailsForBeneficiaryOnOrders(beneficiaryUserId, orderIds);

    }



    @Override

    public List<ShopOrderAllocDetail> listPendingAllocDetailsByBeneficiaryUserId(Long beneficiaryUserId) {

        return orderFeign.listPendingAllocDetailsByBeneficiaryUserId(beneficiaryUserId);

    }



    @Override

    public void settlePendingAllocDetailsForBeneficiary(Long beneficiaryUserId, String remark) {

        orderFeign.settlePendingAllocDetailsForBeneficiary(beneficiaryUserId, remark);

    }



    @Override

    public Page<ShopOrderAllocDetail> pageAllocDetails(OrderAllocDetailPageParam pageParam) {

        return orderFeign.pageAllocDetails(pageParam);

    }



    @Override

    public long countAllocDetailsCreatedSince(Date since) {

        return orderFeign.countAllocDetailsCreatedSince(since);

    }



    @Override

    public List<ShopOrderAllocDetail> listSettledAllocDetailsUpdatedBetween(Date start, Date end) {

        return orderFeign.listSettledAllocDetailsUpdatedBetween(start, end);

    }

    @Override
    public vip.ql.order.api.result.ShopOrderAllocRangeStatResult settledAllocStatUpdatedBetween(Date start, Date end) {
        return orderFeign.settledAllocStatUpdatedBetween(start, end);
    }

    @Override
    public vip.ql.order.api.result.ShopOrderAllocRangeStatResult allocStatBySettleStatus(String settleStatus) {
        return orderFeign.allocStatBySettleStatus(settleStatus);
    }



    @Override

    public List<ShopOrderAllocDetail> listPendingAllocDetails() {

        return orderFeign.listPendingAllocDetails();

    }

    @Override
    public List<ShopOrderAllocDetail> listDuePendingAllocDetails(Date dueTime) {
        return orderFeign.listDuePendingAllocDetails(dueTime);
    }

    @Override
    public int schedulePendingAllocDetails(Long orderId, Collection<String> revenueTypes, Date businessTime) {
        return orderFeign.schedulePendingAllocDetails(orderId, revenueTypes, businessTime);
    }



    @Override

    public Map<String, Object> allocDetailTableStats() {

        return orderFeign.allocDetailTableStats();

    }



    @Override

    public BigDecimal sumAllocAmountBySettleStatus(String settleStatus) {

        return orderFeign.sumAllocAmountBySettleStatus(settleStatus);

    }



    @Override

    public BigDecimal sumAllocAmountByCreateTimeRange(Date start, Date end) {

        return orderFeign.sumAllocAmountByCreateTimeRange(start, end);

    }



    @Override

    public List<ShopOrderAllocDetail> listPendingAllocDetailsByRoleCode(String roleCode) {

        return orderFeign.listPendingAllocDetailsByRoleCode(roleCode);

    }



    @Override

    public List<ShopOrderAllocDetail> listPendingAllocDetailsForUser(Long userId, String roleCode, Date start, Date end) {

        return orderFeign.listPendingAllocDetailsForUser(userId, roleCode, start, end);

    }



    @Override

    public List<ShopOrder> listCompletedOrdersByReceiptTimeRange(Date start, Date end) {

        return orderFeign.listCompletedOrdersByReceiptTimeRange(start, end);

    }



    @Override

    public List<ShopOrder> listPaidOrdersByPayTimeRange(Date start, Date end) {

        return orderFeign.listPaidOrdersByPayTimeRange(start, end);

    }



    @Override

    public ProductPerfQuotaSnapshot.QuotaResult previewProductPerfQuota(
            String tenantId, Long buyerUserId, Long productId) {
        return orderFeign.previewProductPerfQuota(tenantId, buyerUserId, productId);
    }

    @Override
    public List<ShopOrder> listOrdersAwaitingAutoReceive(Date deliveryDeadline) {

        return orderFeign.listOrdersAwaitingAutoReceive(deliveryDeadline);

    }



    @Override

    public List<ShopOrder> listUnpaidOrdersToClose(Date createDeadline) {

        return orderFeign.listUnpaidOrdersToClose(createDeadline);

    }



    @Override

    public Page<ShopOrder> pageTeamOrders(OrderPortalTeamPageParam param) {

        return orderFeign.pageTeamOrders(param);

    }



    @Override

    public List<ShopOrder> listOrdersByUserId(Long userId, boolean excludeStatus90, Integer limit) {

        return orderFeign.listOrdersByUserId(userId, excludeStatus90, limit);

    }



    @Override

    public List<ShopOrder> listPaidOrdersByUserIds(Collection<Long> userIds) {

        return orderFeign.listPaidOrdersByUserIds(userIds);

    }



    @Override

    public Page<ShopOrder> pageInvestmentOrders(OrderPortalInvestmentPageParam param) {

        return orderFeign.pageInvestmentOrders(param);

    }



    @Override

    public ShopOrderClientCreateResult clientCreate(Long userId, String userName, ShopOrderCreateCommand createCommand) {

        return orderFeign.clientCreate(userId, userName, createCommand);

    }



    @Override

    public ShopOrderClientPreviewResult clientPreview(Long userId, ShopOrderPreviewCommand previewCommand) {

        return orderFeign.clientPreview(userId, previewCommand);

    }

    @Override
    public long countUserProductFirst(Long userId, Long productId, Long excludeOrderId) {
        return orderFeign.countUserProductFirst(userId, productId, excludeOrderId);
    }

    @Override
    public List<ShopUserProductFirst> listUserProductFirst(Long userId, Collection<Long> productIds) {
        return orderFeign.listUserProductFirst(userId, productIds);
    }

    @Override
    public void replaceProductAllocRules(Long productId, List<ShopProductAllocRule> rules) {
        orderFeign.replaceProductAllocRules(productId, rules);
    }

    @Override
    public Long nextOrderSerialId() {
        return orderFeign.nextOrderSerialId();
    }

    @Override
    public void saveOrder(ShopOrder order) {
        orderFeign.saveOrder(order);
    }

    @Override
    public void saveOrderProduct(ShopOrderProduct product) {
        orderFeign.saveOrderProduct(product);
    }

    @Override
    public void saveOrderAddress(ShopOrderAddress address) {
        orderFeign.saveOrderAddress(address);
    }

    @Override
    public long countActivePointsExchangeOrders(Long userId, Long pointsProductId) {
        return orderFeign.countActivePointsExchangeOrders(userId, pointsProductId);
    }

    @Override
    public long countUnpaidPointsExchangeOrders(Long pointsProductId) {
        return orderFeign.countUnpaidPointsExchangeOrders(pointsProductId);
    }

    @Override
    public Page<CsOrderCardResult> pageForCs(Long userId, long current, long size) {
        return orderFeign.pageForCs(userId, current, size);
    }

    @Override
    public CsOrderCardResult cardById(Long orderId) {
        return orderFeign.cardById(orderId);
    }

    @Override
    public void assertBuyGate(Long userId, Collection<Long> productIds) {
        orderFeign.assertBuyGate(userId, productIds);
    }

    @Override
    public void assertBuyQtyAndAudience(Long userId, List<ShopProductAccessLine> lines) {
        orderFeign.assertBuyQtyAndAudience(userId, lines);
    }

    @Override
    public String resolvePurchaseScene(Long userId, Long productId) {
        return orderFeign.resolvePurchaseScene(userId, productId);
    }

    @Override
    public BigDecimal resolveUnitPrice(Long userId, Long productId, Long skuId) {
        return orderFeign.resolveUnitPrice(userId, productId, skuId);
    }

    @Override
    public void uploadWxMiniShipping(Long orderId) {
        orderFeign.uploadWxMiniShipping(orderId);
    }

}


