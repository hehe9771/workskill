/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.exchange.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import vip.ql.common.exception.CommonException;
import vip.ql.delivery.modular.freight.param.DeliveryFreightCalculateItemParam;
import vip.ql.delivery.modular.freight.service.DeliveryFreightCalculateService;
import vip.ql.delivery.modular.local.entity.DeliveryStation;
import vip.ql.delivery.modular.local.service.DeliveryStationService;
import vip.ql.marketing.modular.points.exchange.param.MarketingPointsExchangeParam;
import vip.ql.marketing.modular.points.exchange.result.MarketingPointsExchangeCreateResult;
import vip.ql.marketing.modular.points.exchange.result.MarketingPointsExchangePreviewResult;
import vip.ql.marketing.modular.points.exchange.service.MarketingPointsExchangeService;
import vip.ql.marketing.modular.points.product.entity.MarketingPointsProduct;
import vip.ql.marketing.modular.points.product.service.MarketingPointsProductService;
import vip.ql.member.api.MemberPointsApi;
import vip.ql.member.api.MemberCheckoutApi;
import vip.ql.member.api.MemberWalletApi;
import vip.ql.member.api.result.MemberAddressSnapshot;
import vip.ql.member.api.result.MemberWalletSnapshot;
import vip.ql.member.modular.user.enums.MemberPointsSceneEnum;
import vip.ql.order.api.OrderApi;
import vip.ql.order.core.OrderNoGenerator;
import vip.ql.order.modular.manage.entity.ShopOrder;
import vip.ql.order.modular.manage.entity.ShopOrderAddress;
import vip.ql.order.modular.manage.entity.ShopOrderProduct;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.service.ShopProductService;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;
import vip.ql.shop.modular.productsku.mapper.ShopProductSkuMapper;
import vip.ql.shop.modular.productsku.service.ShopProductSkuService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;

/**
 * 积分兑换服务实现（引用商城商品模式：订单行落真实商品/SKU，兑换库存扣商城 SKU 库存）
 *
 * @author lyq
 */
@Service
public class MarketingPointsExchangeServiceImpl implements MarketingPointsExchangeService {

    private static final String ORDER_SOURCE_POINTS = "20";
    private static final String LISTING_ON = "ON";
    private static final String PRODUCT_STATUS_ON = "ON";
    private static final String ORDER_STATUS_WAIT_PAY = "10";
    private static final String ORDER_STATUS_WAIT_SHIP = "20";
    private static final String PAY_STATUS_UNPAID = "10";
    private static final String PAY_STATUS_PAID = "20";
    private static final String PAY_TYPE_POINTS = "POINTS";
    private static final String DELIVERY_TYPE_EXPRESS = "10";
    private static final String DELIVERY_TYPE_LOCAL = "50";
    private static final String PRODUCT_DELIVERY_MODE_MALL = "MALL";
    private static final String PRODUCT_DELIVERY_MODE_STORE_EXPRESS = "STORE_EXPRESS";
    private static final String PAY_BIZ_PENDING = "10";
    private static final String DELIVERY_STATUS_UNSHIPPED = "10";
    private static final String SPEC_DESC_POINTS = "积分兑换";

    @Resource
    private MarketingPointsProductService marketingPointsProductService;

    @Resource
    private ShopProductService shopProductService;

    @Resource
    private ShopProductSkuService shopProductSkuService;

    @Resource
    private ShopProductSkuMapper shopProductSkuMapper;

    @Resource
    private DeliveryFreightCalculateService deliveryFreightCalculateService;

    @Resource
    private DeliveryStationService deliveryStationService;

    @Resource
    private MemberWalletApi memberWalletApi;

    @Resource
    private MemberPointsApi memberPointsApi;

    @Resource
    private MemberCheckoutApi memberCheckoutApi;

    @Resource
    private OrderApi orderApi;

    @Override
    public MarketingPointsExchangePreviewResult preview(Long userId, MarketingPointsExchangeParam param) {
        ExchangeContext ctx = prepareContext(userId, param, false);
        MarketingPointsProduct pointsProduct = ctx.pointsProduct();
        MarketingPointsExchangePreviewResult result = new MarketingPointsExchangePreviewResult();
        result.setPointsProductId(pointsProduct.getId());
        result.setProductId(ctx.product() != null ? ctx.product().getId() : pointsProduct.getId());
        result.setSkuId(ctx.sku() != null ? ctx.sku().getId() : null);
        result.setProductName(ctx.product() != null ? ctx.product().getProductName() : pointsProduct.getProductName());
        result.setSpecDesc(ctx.sku() != null && StrUtil.isNotBlank(ctx.sku().getSpecDesc())
                ? ctx.sku().getSpecDesc() : SPEC_DESC_POINTS);
        result.setMainImage(ctx.sku() != null && StrUtil.isNotBlank(ctx.sku().getMainImage())
                ? ctx.sku().getMainImage()
                : (ctx.product() != null && StrUtil.isNotBlank(ctx.product().getMainImage())
                        ? ctx.product().getMainImage() : pointsProduct.getMainImage()));
        result.setDetailContent(pointsProduct.getDetailContent());
        result.setExchangePoints(ctx.exchangePoints());
        result.setExchangeAmount(ctx.balanceAmount());
        result.setRechargeCreditAmount(ctx.rechargeCreditAmount());
        result.setStock(ctx.availableStock());
        result.setDeliveryMode(ctx.product() != null ? ctx.product().getDeliveryMode() : null);
        result.setFreightAmount(ctx.freightAmount());
        result.setLimitPerUser(pointsProduct.getLimitPerUser());
        result.setUserPoints(ctx.userPoints());
        result.setUserBalance(ctx.userBalance());
        result.setUserRechargeCredit(ctx.userRechargeCredit());
        result.setUserExchangedCount(ctx.userExchangedCount());
        return result;
    }

    /**
     * 积分兑换下单：积分立即扣减；现金部分（引用模式）保持待支付，由统一收银台以充值金或支付渠道组合支付。
     * 纯积分（现金为0）直接进入待发货。引用模式兑换库存扣商城 SKU 库存（下单即扣，取消/退款回补）。
     * 存量独立商品（无引用）沿用旧支付模型：余额+充值金下单预校验。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public MarketingPointsExchangeCreateResult create(Long userId, String userName, MarketingPointsExchangeParam param) {
        ExchangeContext ctx = prepareContext(userId, param, true);
        MarketingPointsProduct pointsProduct = ctx.pointsProduct;

        deductExchangeStock(ctx);

        BigDecimal payAmount;
        if (ctx.product != null) {
            // 引用模式：应付现金=商品配置的现金金额+运费（商城配送按运费模板计费，同城免运费），
            // 支付方式（充值金/渠道组合）由收银台选择
            payAmount = ctx.balanceAmount.add(ctx.freightAmount).setScale(2, RoundingMode.HALF_UP);
        } else {
            // 存量独立商品：应付=余额配置+充值金配置，固定商城配送免运费（旧行为）
            payAmount = ctx.balanceAmount.add(ctx.rechargeCreditAmount).setScale(2, RoundingMode.HALF_UP);
        }
        int pointsAmount = ctx.exchangePoints;
        boolean needsPayment = payAmount.compareTo(BigDecimal.ZERO) > 0;

        String orderNo = OrderNoGenerator.generate();
        ShopOrder order = new ShopOrder();
        order.setId(orderApi.nextOrderSerialId());
        // TenantLine 关闭或跨服务写库时需显式落库，避免 tenant_id 为 NULL
        order.setTenantId("-1");
        order.setOrderNo(orderNo);
        order.setPayTradeNo(orderNo);
        order.setUserId(userId);
        order.setUserName(userName);
        order.setOrderSource(ORDER_SOURCE_POINTS);
        order.setPointsProductId(pointsProduct.getId());
        order.setPointsAmount(pointsAmount);
        // 引用模式余额不参与兑换支付固定 N；存量按旧逻辑（余额配置>0 允许）
        order.setAllowBalanceExchange(ctx.product != null ? "N"
                : (ctx.balanceAmount.compareTo(BigDecimal.ZERO) > 0 ? "Y" : "N"));
        order.setGiftPoints(0);
        order.setGiftPointsRefunded(0);
        order.setDeliveryStatus(DELIVERY_STATUS_UNSHIPPED);
        order.setDeliveryType(ctx.deliveryType);
        order.setIsPickup("N");
        // 同城配送落配送站快照：支付成功后据此生成配送站待配送单
        if (ctx.station != null) {
            order.setStationId(ctx.station.getId());
            order.setStationName(ctx.station.getStationName());
            order.setServiceCenterName(ctx.station.getServiceCenterName());
        }
        order.setRefundStatus("0");
        order.setTotalAmount(payAmount);
        order.setFreightAmount(ctx.freightAmount);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setPayAmount(payAmount);
        order.setCashAmount(payAmount);
        order.setBuyerRemark(param.getBuyerRemark());
        if (needsPayment) {
            order.setOrderStatus(ORDER_STATUS_WAIT_PAY);
            order.setPayStatus(PAY_STATUS_UNPAID);
        } else {
            order.setOrderStatus(ORDER_STATUS_WAIT_SHIP);
            order.setPayStatus(PAY_STATUS_PAID);
            order.setPayType(PAY_TYPE_POINTS);
            order.setPayTime(new Date());
            // 0元单不走支付回调，支付后置状态直接置 PENDING，由主动触发/对账补跑推进
            order.setPayBizStatus(PAY_BIZ_PENDING);
        }
        orderApi.saveOrder(order);

        ShopOrderProduct line = new ShopOrderProduct();
        line.setId(orderApi.nextOrderSerialId());
        line.setTenantId(order.getTenantId());
        line.setOrderId(order.getId());
        // 引用模式：订单行落真实商城商品/SKU，名称主图取实时快照
        if (ctx.sku != null) {
            line.setProductId(ctx.product.getId());
            line.setSkuId(ctx.sku.getId());
            line.setProductName(ctx.product.getProductName());
            line.setSpecDesc(StrUtil.isNotBlank(ctx.sku.getSpecDesc()) ? ctx.sku.getSpecDesc() : SPEC_DESC_POINTS);
            line.setMainImage(StrUtil.isNotBlank(ctx.sku.getMainImage())
                    ? ctx.sku.getMainImage() : ctx.product.getMainImage());
        } else {
            // 存量独立商品兼容：不呈现但历史兑换单取消/退款仍需走通
            line.setProductId(pointsProduct.getId());
            line.setSkuId(null);
            line.setProductName(pointsProduct.getProductName());
            line.setSpecDesc(SPEC_DESC_POINTS);
            line.setMainImage(pointsProduct.getMainImage());
        }
        line.setPrice(payAmount);
        line.setQuantity(1);
        line.setTotalAmount(payAmount);
        line.setSettlePrice(BigDecimal.ZERO);
        line.setProductFormSnapshot("SINGLE");
        fillAllocationQtySnapshot(line, ctx.product, ctx.sku);
        orderApi.saveOrderProduct(line);

        if (ctx.address != null) {
            ShopOrderAddress orderAddress = new ShopOrderAddress();
            orderAddress.setId(orderApi.nextOrderSerialId());
            orderAddress.setTenantId(order.getTenantId());
            orderAddress.setOrderId(order.getId());
            orderAddress.setReceiverName(ctx.address.getReceiverName());
            orderAddress.setReceiverPhone(ctx.address.getReceiverPhone());
            orderAddress.setProvince(ctx.address.getProvince());
            orderAddress.setCity(ctx.address.getCity());
            orderAddress.setDistrict(ctx.address.getDistrict());
            orderAddress.setDetailAddress(ctx.address.getDetailAddress());
            orderApi.saveOrderAddress(orderAddress);
        }

        if (pointsAmount > 0) {
            memberPointsApi.debitPoints(userId, pointsAmount, MemberPointsSceneEnum.EXCHANGE.getValue(),
                    order.getId(), orderNo, String.valueOf(order.getId()), "积分兑换扣减", true);
        }

        if (!needsPayment && ctx.product != null) {
            // 纯积分0元单不走支付回调：事务提交后主动触发支付后置链路
            // （同城配送单生成、默认规则分佣），失败由对账按 PENDING 状态补跑
            triggerZeroPayPostProcess(orderNo);
        }

        MarketingPointsExchangeCreateResult result = new MarketingPointsExchangeCreateResult();
        result.setOrderId(order.getId());
        result.setOrderNo(orderNo);
        result.setPointsAmount(pointsAmount);
        result.setBalanceAmount(BigDecimal.ZERO);
        result.setRechargeCreditAmount(BigDecimal.ZERO);
        result.setPayAmount(payAmount);
        result.setOrderStatus(order.getOrderStatus());
        result.setPayStatus(order.getPayStatus());
        return result;
    }

    /**
     * 取消积分兑换：按订单退积分并回补库存。bizId 带 _EXCHANGE_REFUND，避免和扣减流水撞幂等。
     * 引用模式回补商城 SKU 库存（order 侧统一库存链路已对 orderSource=20 排除，回补责任在本方法）。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void restoreOnCancel(ShopOrder order) {
        if (order == null || !ORDER_SOURCE_POINTS.equals(order.getOrderSource())) {
            return;
        }
        int pointsAmount = ObjectUtil.defaultIfNull(order.getPointsAmount(), 0);
        if (pointsAmount > 0) {
            String bizId = order.getId() + "_EXCHANGE_REFUND";
            memberPointsApi.creditPoints(order.getUserId(), pointsAmount,
                    MemberPointsSceneEnum.REFUND.getValue(),
                    order.getId(), order.getOrderNo(), bizId, "积分兑换取消退回");
        }
        if (order.getPointsProductId() == null) {
            return;
        }
        // 行 skuId 非空 = 引用模式，回补商城 SKU 库存并核减已兑数；否则为存量独立商品，回补积分商品自身库存
        boolean restoredSku = false;
        for (ShopOrderProduct line : orderApi.listProductsByOrderId(order.getId())) {
            if (line.getSkuId() != null && ObjectUtil.defaultIfNull(line.getQuantity(), 0) > 0) {
                shopProductSkuMapper.restoreStock(line.getSkuId(), line.getQuantity());
                restoredSku = true;
            }
        }
        if (restoredSku) {
            marketingPointsProductService.decreaseSold(order.getPointsProductId());
        } else {
            marketingPointsProductService.increaseStock(order.getPointsProductId());
        }
    }

    /**
     * 兑换前校验：积分商品上架、引用商品/SKU 有效、库存、每人限兑、黑名单、积分/余额/充值金、地址归属。
     * forCreate=false 时资产不足不报错，给预览页展示当前余额。
     */
    private ExchangeContext prepareContext(Long userId, MarketingPointsExchangeParam param, boolean forCreate) {
        if (param.getPointsProductId() == null) {
            throw new CommonException("积分商品ID不能为空");
        }
        MarketingPointsProduct pointsProduct = marketingPointsProductService.queryEntity(param.getPointsProductId());
        if (!LISTING_ON.equalsIgnoreCase(pointsProduct.getListingStatus())) {
            throw new CommonException("积分商品未上架");
        }
        // 引用模式：加载并校验商城商品与 SKU；存量独立商品（productId 空）走旧逻辑兼容
        ShopProduct product = null;
        ShopProductSku sku = null;
        int availableStock = ObjectUtil.defaultIfNull(pointsProduct.getStock(), 0);
        String deliveryType = DELIVERY_TYPE_EXPRESS;
        DeliveryStation station = null;
        if (pointsProduct.getProductId() != null) {
            product = shopProductService.getById(pointsProduct.getProductId());
            if (product == null) {
                throw new CommonException("积分商品引用的商城商品不存在");
            }
            if (!PRODUCT_STATUS_ON.equals(product.getStatus())) {
                throw new CommonException("积分商品引用的商城商品已下架");
            }
            sku = pointsProduct.getSkuId() == null ? null : shopProductSkuService.getById(pointsProduct.getSkuId());
            if (sku == null || !pointsProduct.getProductId().equals(sku.getProductId())) {
                throw new CommonException("积分商品引用的商品规格无效");
            }
            if (!"ENABLE".equalsIgnoreCase(sku.getStatus()) && !"ON".equalsIgnoreCase(sku.getStatus())) {
                throw new CommonException("积分商品引用的商品规格已停用");
            }
            availableStock = ObjectUtil.defaultIfNull(sku.getStock(), 0);
            // 引用模式与普通商品一致：按商品配置的配送方式收敛，商城配送（运费模板计费）或同城配送（站点履约免运费）
            deliveryType = resolveDeliveryType(param.getDeliveryType(), product.getDeliveryMode());
            if (DELIVERY_TYPE_LOCAL.equals(deliveryType)) {
                // 预览不强制选站（与未传地址免试算同口径）：同城-only 商品默认同城后首次预览可正常返回；下单仍必须选站
                station = resolveStation(param.getStationId(), forCreate);
            }
        } else {
            if (StrUtil.isBlank(pointsProduct.getProductName()) || StrUtil.isBlank(pointsProduct.getMainImage())) {
                throw new CommonException("积分商品配置不完整，请完善名称和主图");
            }
        }
        if (availableStock <= 0) {
            throw new CommonException("积分商品库存不足");
        }
        int exchangePoints = ObjectUtil.defaultIfNull(pointsProduct.getExchangePoints(), 0);
        if (exchangePoints < 0) {
            throw new CommonException("积分商品配置无效");
        }
        // 引用模式：exchangeAmount 为现金金额（充值金/渠道组合支付）；存量：为余额扣款金额
        BigDecimal balanceAmount = moneyAmount(pointsProduct.getExchangeAmount(),
                product != null ? "现金金额" : "余额");
        BigDecimal rechargeAmount = moneyAmount(pointsProduct.getRechargeCreditAmount(), "充值金");

        assertCanPointsExchange(userId);

        long exchangedCount = orderApi.countActivePointsExchangeOrders(userId, pointsProduct.getId());
        int limit = ObjectUtil.defaultIfNull(pointsProduct.getLimitPerUser(), 0);
        if (limit > 0 && exchangedCount >= limit) {
            throw new CommonException("已达每人限兑次数");
        }

        MemberWalletSnapshot wallet = memberWalletApi.getSnapshot(userId);
        int userPoints = wallet == null ? 0 : ObjectUtil.defaultIfNull(wallet.getPoints(), 0);
        BigDecimal userBalance = wallet == null ? BigDecimal.ZERO : ObjectUtil.defaultIfNull(wallet.getBalance(), BigDecimal.ZERO);
        BigDecimal userRecharge = wallet == null ? BigDecimal.ZERO
                : ObjectUtil.defaultIfNull(wallet.getRechargeCredit(), BigDecimal.ZERO);
        if (forCreate && exchangePoints > 0 && userPoints < exchangePoints) {
            throw new CommonException("积分不足");
        }
        // 引用模式现金部分（充值金/渠道组合）在收银台支付时校验，下单不预校验；存量独立商品保留旧预校验
        if (forCreate && product == null) {
            if (balanceAmount.compareTo(BigDecimal.ZERO) > 0 && userBalance.compareTo(balanceAmount) < 0) {
                throw new CommonException("余额不足");
            }
            if (rechargeAmount.compareTo(BigDecimal.ZERO) > 0 && userRecharge.compareTo(rechargeAmount) < 0) {
                throw new CommonException("充值金不足");
            }
        }

        MemberAddressSnapshot address = null;
        if (forCreate) {
            if (param.getAddressId() == null) {
                throw new CommonException("请选择收货地址");
            }
            address = memberCheckoutApi.getAddress(param.getAddressId());
            if (address == null || !userId.equals(address.getUserId())) {
                throw new CommonException("收货地址无效");
            }
        } else if (param.getAddressId() != null) {
            address = memberCheckoutApi.getAddress(param.getAddressId());
            if (address == null || !userId.equals(address.getUserId())) {
                throw new CommonException("收货地址无效");
            }
        }

        // 运费：商城配送按运费模板试算（有地址才试算，预览未传地址时为0）；同城配送站点履约免运费
        BigDecimal freightAmount = BigDecimal.ZERO;
        if (product != null && sku != null && DELIVERY_TYPE_EXPRESS.equals(deliveryType) && address != null) {
            freightAmount = freightFor(address, sku.getId());
        }

        return new ExchangeContext(pointsProduct, product, sku, address, exchangePoints, balanceAmount, rechargeAmount,
                userPoints, userBalance, userRecharge, exchangedCount, availableStock,
                deliveryType, station, freightAmount);
    }

    /**
     * 按普通水订单同一口径记桶数，兑换单才能套用绑定商品的按桶分配规则。
     * 非水商品桶数为 0。件数固定为 1。
     */
    private void fillAllocationQtySnapshot(ShopOrderProduct line, ShopProduct product, ShopProductSku sku) {
        BigDecimal baseBarrels = BigDecimal.ZERO;
        if (product != null && sku != null && "WATER".equalsIgnoreCase(product.getProductType())) {
            baseBarrels = ObjectUtil.defaultIfNull(sku.getBaseBarrelQty(), BigDecimal.ZERO);
        }
        line.setBaseBarrelQtySnapshot(baseBarrels);
        line.setTotalBarrelQty(baseBarrels);
        int pieces = 0;
        if (sku != null && "PIECE".equalsIgnoreCase(StrUtil.trim(sku.getInventoryUnit()))) {
            int each = sku.getInventoryQty() == null || sku.getInventoryQty() < 1 ? 1 : sku.getInventoryQty();
            pieces = each;
        }
        line.setTotalPieceQty(BigDecimal.valueOf(pieces));
    }

    /** 扣兑换库存：引用模式原子扣商城 SKU 库存并累加已兑数，存量独立商品扣积分商品自身库存。 */
    private void deductExchangeStock(ExchangeContext ctx) {
        if (ctx.sku != null) {
            if (shopProductSkuMapper.deductStock(ctx.sku.getId(), 1) != 1) {
                throw new CommonException("积分商品库存不足");
            }
            marketingPointsProductService.increaseSold(ctx.pointsProduct.getId());
            return;
        }
        if (marketingPointsProductService.decreaseStock(ctx.pointsProduct.getId()) != 1) {
            throw new CommonException("积分商品库存不足");
        }
    }

    private BigDecimal moneyAmount(BigDecimal amount, String label) {
        BigDecimal value = amount == null ? BigDecimal.ZERO : amount;
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new CommonException("{}不能小于0", label);
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private void assertCanPointsExchange(Long userId) {
        if (!memberCheckoutApi.canPointsExchange(userId)) {
            throw new CommonException("当前账号无法进行积分兑换");
        }
    }

    private record ExchangeContext(MarketingPointsProduct pointsProduct, ShopProduct product, ShopProductSku sku,
                                   MemberAddressSnapshot address,
                                   int exchangePoints, BigDecimal balanceAmount, BigDecimal rechargeCreditAmount,
                                   int userPoints, BigDecimal userBalance, BigDecimal userRechargeCredit,
                                   long userExchangedCount, int availableStock,
                                   String deliveryType, DeliveryStation station, BigDecimal freightAmount) {
    }

    /** 兑换配送方式：按引用商品配置收敛——商城配送需含 MALL，同城配送需含 STORE_EXPRESS；不传默认同城优先，均不支持视为配置异常。 */
    private String resolveDeliveryType(String requested, String deliveryMode) {
        boolean mallSupported = containsDeliveryMode(deliveryMode, PRODUCT_DELIVERY_MODE_MALL);
        boolean localSupported = containsDeliveryMode(deliveryMode, PRODUCT_DELIVERY_MODE_STORE_EXPRESS);
        if (!mallSupported && !localSupported) {
            throw new CommonException("积分兑换仅支持商城配送或同城配送的商品");
        }
        if (StrUtil.isBlank(requested)) {
            return localSupported ? DELIVERY_TYPE_LOCAL : DELIVERY_TYPE_EXPRESS;
        }
        if (DELIVERY_TYPE_EXPRESS.equals(requested)) {
            if (!mallSupported) {
                throw new CommonException("该商品不支持商城配送");
            }
            return DELIVERY_TYPE_EXPRESS;
        }
        if (DELIVERY_TYPE_LOCAL.equals(requested)) {
            if (!localSupported) {
                throw new CommonException("该商品不支持同城配送");
            }
            return DELIVERY_TYPE_LOCAL;
        }
        throw new CommonException("积分兑换仅支持商城配送或同城配送");
    }

    /** 与商品 deliveryMode 多选口径一致：中英文逗号分隔，大小写不敏感。 */
    private boolean containsDeliveryMode(String deliveryMode, String mode) {
        if (StrUtil.isBlank(deliveryMode)) {
            return false;
        }
        for (String part : deliveryMode.split("[,，]")) {
            if (mode.equalsIgnoreCase(StrUtil.trim(part))) {
                return true;
            }
        }
        return false;
    }

    /** 同城配送：下单必须选已审核营业的配送站（与普通订单同一校验）；预览未选站时不拦截。 */
    private DeliveryStation resolveStation(Long stationId, boolean required) {
        if (stationId == null) {
            if (required) {
                throw new CommonException("同城配送必须选择配送站");
            }
            return null;
        }
        DeliveryStation station = deliveryStationService.queryEntity(stationId);
        deliveryStationService.assertClientOrderable(station);
        return station;
    }

    /** 商城配送运费按运费模板计费（兑换固定1件）。 */
    private BigDecimal freightFor(MemberAddressSnapshot address, Long skuId) {
        DeliveryFreightCalculateItemParam item = new DeliveryFreightCalculateItemParam();
        item.setSkuId(skuId);
        item.setQuantity(1);
        return deliveryFreightCalculateService.calculateForAddress(address, List.of(item));
    }

    /** 0元兑换单事务提交后触发支付后置链路（配送单生成/分佣），失败不阻断下单，对账按 PENDING 补跑。 */
    private void triggerZeroPayPostProcess(String orderNo) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            orderApi.onPaySuccessByOutTradeNo(orderNo, new Date());
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                orderApi.onPaySuccessByOutTradeNo(orderNo, new Date());
            }
        });
    }
}
