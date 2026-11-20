/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.product.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.enums.CommonSortOrderEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.marketing.core.util.MarketingSerialIdUtil;
import vip.ql.marketing.modular.points.product.entity.MarketingPointsProduct;
import vip.ql.marketing.modular.points.product.enums.MarketingPointsProductClientRangeEnum;
import vip.ql.marketing.modular.points.product.mapper.MarketingPointsProductMapper;
import vip.ql.marketing.modular.points.product.param.MarketingPointsProductAddParam;
import vip.ql.marketing.modular.points.product.param.MarketingPointsProductChangeListingStatusParam;
import vip.ql.marketing.modular.points.product.param.MarketingPointsProductClientPageParam;
import vip.ql.marketing.modular.points.product.param.MarketingPointsProductEditParam;
import vip.ql.marketing.modular.points.product.param.MarketingPointsProductIdParam;
import vip.ql.marketing.modular.points.product.param.MarketingPointsProductPageParam;
import vip.ql.marketing.modular.points.product.result.MarketingPointsProductClientResult;
import vip.ql.marketing.modular.points.product.service.MarketingPointsProductService;
import vip.ql.order.api.OrderApi;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.service.ShopProductService;
import vip.ql.shop.modular.productimage.entity.ShopProductImage;
import vip.ql.shop.modular.productimage.service.ShopProductImageService;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;
import vip.ql.shop.modular.productsku.service.ShopProductSkuService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 积分兑换商品Service实现（引用商城商品模式：商品/SKU 引用 + 兑换价格配置，存量独立商品仅保留兼容不再呈现）
 *
 * @author lyq
 */
@Service
public class MarketingPointsProductServiceImpl extends ServiceImpl<MarketingPointsProductMapper, MarketingPointsProduct>
        implements MarketingPointsProductService {

    private static final String LISTING_ON = "ON";
    private static final String LISTING_OFF = "OFF";
    private static final String DENY_BALANCE = "N";
    private static final String PRODUCT_STATUS_ON = "ON";

    @Resource
    private OrderApi orderApi;

    @Resource
    private ShopProductService shopProductService;

    @Resource
    private ShopProductSkuService shopProductSkuService;

    @Resource
    private ShopProductImageService shopProductImageService;

    @Override
    public Page<MarketingPointsProduct> page(MarketingPointsProductPageParam param) {
        QueryWrapper<MarketingPointsProduct> queryWrapper = new QueryWrapper<MarketingPointsProduct>().checkSqlInjection();
        // 存量独立积分商品（未引用商城商品）不再呈现，仅保留兼容历史兑换单
        queryWrapper.lambda().isNotNull(MarketingPointsProduct::getProductId);
        if (ObjectUtil.isNotEmpty(param.getProductId())) {
            queryWrapper.lambda().eq(MarketingPointsProduct::getProductId, param.getProductId());
        }
        if (ObjectUtil.isNotEmpty(param.getListingStatus())) {
            queryWrapper.lambda().eq(MarketingPointsProduct::getListingStatus, param.getListingStatus());
        }
        if (ObjectUtil.isNotEmpty(param.getSearchKey())) {
            String searchKey = param.getSearchKey();
            queryWrapper.lambda().and(w -> w.like(MarketingPointsProduct::getProductName, searchKey)
                    .or().eq(MarketingPointsProduct::getId, searchKey)
                    .or().like(MarketingPointsProduct::getProductId, searchKey));
        }
        if (ObjectUtil.isAllNotEmpty(param.getSortField(), param.getSortOrder())) {
            CommonSortOrderEnum.validate(param.getSortOrder());
            queryWrapper.orderBy(true, param.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(param.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(MarketingPointsProduct::getSortCode)
                    .orderByDesc(MarketingPointsProduct::getCreateTime);
        }
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(MarketingPointsProductAddParam param) {
        MarketingPointsProduct entity = buildEntity(param);
        entity.setSold(0);
        this.save(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(MarketingPointsProductEditParam param) {
        MarketingPointsProduct existing = this.queryEntity(param.getId());
        assertAmountChangeAllowed(existing, param);
        MarketingPointsProduct updated = buildEntity(param);
        updated.setId(existing.getId());
        updated.setSold(existing.getSold());
        this.updateById(updated);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<MarketingPointsProductIdParam> paramList) {
        for (MarketingPointsProductIdParam idParam : paramList) {
            assertNoUnpaidExchangeOrder(this.queryEntity(idParam.getId()));
        }
        this.removeByIds(CollStreamUtil.toList(paramList, MarketingPointsProductIdParam::getId));
    }

    /** 有未支付兑换单时禁止改现金金额、删商品：积分单支付上限按商品当前配置算，配置一变会影响存量单。 */
    private void assertAmountChangeAllowed(MarketingPointsProduct existing, MarketingPointsProductAddParam param) {
        // 新模型充值金固定置0，不参与对比；只按现金金额（exchangeAmount）判断是否变化
        if (amountChanged(param.getExchangeAmount(), existing.getExchangeAmount())) {
            assertNoUnpaidExchangeOrder(existing);
        }
    }

    private void assertNoUnpaidExchangeOrder(MarketingPointsProduct existing) {
        long unpaid = orderApi.countUnpaidPointsExchangeOrders(existing.getId());
        if (unpaid > 0) {
            throw new CommonException("积分商品「{}」存在 {} 笔未支付的兑换单，不能改现金金额或删除",
                    existing.getProductName(), unpaid);
        }
    }

    private boolean amountChanged(BigDecimal incoming, BigDecimal current) {
        return incoming != null
                && incoming.compareTo(ObjectUtil.defaultIfNull(current, BigDecimal.ZERO)) != 0;
    }

    @Override
    public MarketingPointsProduct detail(MarketingPointsProductIdParam param) {
        return this.queryEntity(param.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void changeListingStatus(MarketingPointsProductChangeListingStatusParam param) {
        MarketingPointsProduct entity = this.queryEntity(param.getId());
        String listingStatus = normalizeListingStatus(param.getListingStatus());
        if (LISTING_ON.equals(listingStatus) && entity.getProductId() != null) {
            assertReferencedProductOnSale(queryReferencedProduct(entity.getProductId()));
        }
        entity.setListingStatus(listingStatus);
        this.updateById(entity);
    }

    @Override
    public MarketingPointsProduct queryEntity(Long id) {
        MarketingPointsProduct entity = this.getById(id);
        if (ObjectUtil.isEmpty(entity)) {
            throw new CommonException("积分商品不存在，id值为：{}", id);
        }
        return entity;
    }

    @Override
    public Page<MarketingPointsProductClientResult> clientPage(MarketingPointsProductClientPageParam param) {
        QueryWrapper<MarketingPointsProduct> queryWrapper = buildClientQuery(param == null ? null : param.getRange());
        Page<MarketingPointsProduct> source = this.page(CommonPageRequest.defaultPage(), queryWrapper);
        Page<MarketingPointsProductClientResult> result =
                new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        List<MarketingPointsProductClientResult> records = source.getRecords().stream()
                .map(e -> MarketingPointsProductClientResult.from(e, false))
                .collect(Collectors.toCollection(ArrayList::new));
        enrichAndFilterReferenced(records);
        result.setRecords(records);
        return result;
    }

    @Override
    public MarketingPointsProductClientResult clientDetail(MarketingPointsProductIdParam param) {
        MarketingPointsProduct entity = this.getById(param.getId());
        if (ObjectUtil.isEmpty(entity)
                || entity.getProductId() == null
                || !LISTING_ON.equals(entity.getListingStatus())
                || StrUtil.isBlank(entity.getProductName())
                || StrUtil.isBlank(entity.getMainImage())) {
            throw new CommonException("积分商品不存在或已下架");
        }
        // 引用的商城商品须在售、规格有效，库存与规格取 SKU 实时数据
        ShopProduct product = queryReferencedProduct(entity.getProductId());
        assertReferencedProductOnSale(product);
        ShopProductSku sku = queryReferencedSku(entity.getProductId(), entity.getSkuId());
        MarketingPointsProductClientResult result = MarketingPointsProductClientResult.from(entity, true);
        // 商品详情富文本取商城商品描述（与管理后台商品详情编辑器同源），实时读取不落快照
        result.setDetailContent(product.getDescription());
        result.setSpecDesc(sku.getSpecDesc());
        result.setStock(sku.getStock());
        // 透出商品配置的配送方式，C 端据此渲染可选配送项
        result.setDeliveryMode(product.getDeliveryMode());
        fillReferencedImages(result, entity.getProductId());
        return result;
    }

    /**
     * 引用模式：画廊图与详情图取商城商品图片（与商城详情页同口径）——画廊=主图+非DETAIL图，详情=DETAIL图，按sortCode排序去重。
     */
    private void fillReferencedImages(MarketingPointsProductClientResult result, Long productId) {
        List<ShopProductImage> images = shopProductImageService.lambdaQuery()
                .eq(ShopProductImage::getProductId, productId)
                .orderByAsc(ShopProductImage::getSortCode)
                .orderByAsc(ShopProductImage::getId)
                .list();
        List<String> gallery = new ArrayList<>();
        if (StrUtil.isNotBlank(result.getMainImage())) {
            gallery.add(result.getMainImage());
        }
        List<String> details = new ArrayList<>();
        for (ShopProductImage image : images) {
            if ("DETAIL".equalsIgnoreCase(StrUtil.trimToEmpty(image.getImageType()))) {
                if (StrUtil.isNotBlank(image.getImageUrl())) {
                    details.add(image.getImageUrl());
                }
            } else if (StrUtil.isNotBlank(image.getImageUrl()) && !gallery.contains(image.getImageUrl())) {
                gallery.add(image.getImageUrl());
            }
        }
        result.setGalleryImages(gallery);
        result.setDetailImages(details);
    }

    /**
     * 引用模式：补商城商品规格与 SKU 实时库存，并剔除商城商品已下架/规格已停用/引用失效的积分商品，
     * 避免 C 端列表呈现点开后无法兑换的失效项。
     */
    private void enrichAndFilterReferenced(List<MarketingPointsProductClientResult> records) {
        if (CollUtil.isEmpty(records)) {
            return;
        }
        List<Long> skuIds = records.stream().map(MarketingPointsProductClientResult::getSkuId)
                .filter(ObjectUtil::isNotEmpty).toList();
        Map<Long, ShopProductSku> skuMap = skuIds.isEmpty() ? Map.of()
                : shopProductSkuService.listByIds(skuIds).stream()
                        .collect(Collectors.toMap(ShopProductSku::getId, Function.identity()));
        List<Long> productIds = records.stream().map(MarketingPointsProductClientResult::getProductId)
                .filter(ObjectUtil::isNotEmpty).distinct().toList();
        Map<Long, ShopProduct> productMap = productIds.isEmpty() ? Map.of()
                : shopProductService.listByIds(productIds).stream()
                        .collect(Collectors.toMap(ShopProduct::getId, Function.identity()));
        records.removeIf(record -> {
            ShopProduct product = productMap.get(record.getProductId());
            ShopProductSku sku = skuMap.get(record.getSkuId());
            boolean skuEnabled = sku != null
                    && ("ENABLE".equalsIgnoreCase(sku.getStatus()) || "ON".equalsIgnoreCase(sku.getStatus()));
            if (product == null || !PRODUCT_STATUS_ON.equals(product.getStatus()) || !skuEnabled) {
                return true;
            }
            record.setSpecDesc(sku.getSpecDesc());
            record.setStock(sku.getStock());
            record.setDeliveryMode(product.getDeliveryMode());
            return false;
        });
    }

    private QueryWrapper<MarketingPointsProduct> buildClientQuery(String range) {
        QueryWrapper<MarketingPointsProduct> queryWrapper = new QueryWrapper<MarketingPointsProduct>().checkSqlInjection();
        queryWrapper.lambda()
                // 存量独立积分商品不再对 C 端呈现，仅保留兼容历史兑换单
                .isNotNull(MarketingPointsProduct::getProductId)
                .eq(MarketingPointsProduct::getListingStatus, LISTING_ON)
                .isNotNull(MarketingPointsProduct::getProductName)
                .ne(MarketingPointsProduct::getProductName, "")
                .isNotNull(MarketingPointsProduct::getMainImage)
                .ne(MarketingPointsProduct::getMainImage, "");
        MarketingPointsProductClientRangeEnum rangeEnum = MarketingPointsProductClientRangeEnum.resolve(range);
        if (rangeEnum != null) {
            queryWrapper.lambda()
                    .ge(MarketingPointsProduct::getExchangePoints, rangeEnum.getMinPoints())
                    .le(MarketingPointsProduct::getExchangePoints, rangeEnum.getMaxPoints());
        }
        queryWrapper.lambda()
                .orderByAsc(MarketingPointsProduct::getSortCode)
                .orderByDesc(MarketingPointsProduct::getCreateTime);
        return queryWrapper;
    }

    /** 条件扣 1 件积分库存，返回更新行数给兑换下单判断是否成功。 */
    @Override
    public int decreaseStock(Long id) {
        return this.baseMapper.decreaseStock(id);
    }

    @Override
    public int increaseStock(Long id) {
        return this.baseMapper.increaseStock(id);
    }

    @Override
    public void increaseSold(Long id) {
        this.baseMapper.increaseSold(id);
    }

    @Override
    public void decreaseSold(Long id) {
        this.baseMapper.decreaseSold(id);
    }

    private MarketingPointsProduct buildEntity(MarketingPointsProductAddParam param) {
        validateParam(param);
        // 引用商城商品模式：名称/主图/详情取商城商品快照，兑换库存为商城 SKU 实时库存，不再单独维护
        ShopProduct product = queryReferencedProduct(param.getProductId());
        ShopProductSku sku = queryReferencedSku(param.getProductId(), param.getSkuId());
        String listingStatus = normalizeListingStatus(
                ObjectUtil.isEmpty(param.getListingStatus()) ? LISTING_OFF : param.getListingStatus());
        if (LISTING_ON.equals(listingStatus)) {
            assertReferencedProductOnSale(product);
        }
        MarketingPointsProduct entity = BeanUtil.toBean(param, MarketingPointsProduct.class);
        entity.setProductName(product.getProductName());
        entity.setMainImage(StrUtil.isNotBlank(sku.getMainImage()) ? sku.getMainImage() : product.getMainImage());
        // 详情富文本不落快照：C 端详情接口实时读取商城商品 description（与管理后台商品详情编辑器同源）
        entity.setDetailContent(null);
        entity.setListingStatus(listingStatus);
        entity.setStock(null);
        // 积分+现金模式：exchangeAmount 为现金金额（充值金或渠道组合支付）；充值金旧配置废弃固定 0；余额不参与支付固定 N
        entity.setExchangeAmount(moneyAmount(param.getExchangeAmount(), "现金金额"));
        entity.setRechargeCreditAmount(BigDecimal.ZERO);
        entity.setAllowBalanceExchange(DENY_BALANCE);
        entity.setMaxBalanceDeductRatio(null);
        entity.setMaxRechargeCreditDeductRatio(null);
        if (entity.getLimitPerUser() == null) {
            entity.setLimitPerUser(0);
        }
        if (entity.getSortCode() == null) {
            entity.setSortCode(0);
        }
        return entity;
    }

    private void validateParam(MarketingPointsProductAddParam param) {
        if (param.getProductId() == null) {
            throw new CommonException("请选择商城商品");
        }
        if (param.getSkuId() == null) {
            throw new CommonException("请选择商品规格");
        }
        if (param.getExchangePoints() == null) {
            throw new CommonException("兑换积分不能为空");
        }
        if (param.getExchangePoints() < 0) {
            throw new CommonException("兑换积分不能小于0");
        }
        moneyAmount(param.getExchangeAmount(), "现金金额");
        if (param.getLimitPerUser() != null && param.getLimitPerUser() < 0) {
            throw new CommonException("每人限兑不能小于0");
        }
    }

    /** 校验并返回引用的商城商品（须存在且上架）。 */
    private ShopProduct queryReferencedProduct(Long productId) {
        ShopProduct product = shopProductService.getById(productId);
        if (ObjectUtil.isEmpty(product)) {
            throw new CommonException("商城商品不存在，id值为：{}", productId);
        }
        return product;
    }

    /** 校验并返回引用的 SKU（须存在、属于该商品且启用）。 */
    private ShopProductSku queryReferencedSku(Long productId, Long skuId) {
        ShopProductSku sku = shopProductSkuService.getById(skuId);
        if (ObjectUtil.isEmpty(sku) || !productId.equals(sku.getProductId())) {
            throw new CommonException("商品规格不存在或不属于该商品，skuId值为：{}", skuId);
        }
        if (!"ENABLE".equalsIgnoreCase(sku.getStatus()) && !"ON".equalsIgnoreCase(sku.getStatus())) {
            throw new CommonException("商品规格已停用，skuId值为：{}", skuId);
        }
        return sku;
    }

    private void assertReferencedProductOnSale(ShopProduct product) {
        if (!PRODUCT_STATUS_ON.equals(product.getStatus())) {
            throw new CommonException("商城商品「{}」未上架，积分商品不能上架", product.getProductName());
        }
    }

    /** 空当 0。小于 0 拒绝，超过两位小数按分四舍五入。 */
    private BigDecimal moneyAmount(BigDecimal amount, String label) {
        BigDecimal value = amount == null ? BigDecimal.ZERO : amount;
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new CommonException("{}不能小于0", label);
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private String normalizeListingStatus(String listingStatus) {
        if (LISTING_ON.equalsIgnoreCase(listingStatus)) {
            return LISTING_ON;
        }
        if (LISTING_OFF.equalsIgnoreCase(listingStatus)) {
            return LISTING_OFF;
        }
        throw new CommonException("上架状态只能为ON或OFF");
    }
}
