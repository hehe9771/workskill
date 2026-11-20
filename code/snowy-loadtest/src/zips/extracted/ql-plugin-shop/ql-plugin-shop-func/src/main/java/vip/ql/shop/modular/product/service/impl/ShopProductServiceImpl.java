/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import cn.dev33.satoken.stp.StpUtil;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.auth.core.util.StpLoginUserUtil;
import vip.ql.biz.modular.investment.api.BenefitIssueApi;
import vip.ql.biz.modular.investment.entity.BizAllocationBeneficiary;
import vip.ql.biz.modular.investment.result.BenefitBoundProductRef;
import vip.ql.biz.modular.investment.mapper.BizAllocationBeneficiaryMapper;
import vip.ql.biz.modular.investment.param.BizAllocationBeneficiaryListParam;
import vip.ql.biz.modular.investment.support.AllocationBeneficiaryQuerySupport;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.api.result.MemberProfileSnapshot;
import vip.ql.member.modular.user.util.LotteryAccountResolver;
import vip.ql.shop.modular.product.util.FirstLotteryAccountValidator;
import vip.ql.shop.modular.product.util.FirstPayMethodsSupport;
import vip.ql.shop.modular.product.util.PurchaseEligibilityHelper;
import vip.ql.shop.modular.product.util.ShopProductAfterSaleRules;
import vip.ql.shop.modular.product.util.ShopProductBuyGateRules;
import vip.ql.shop.modular.product.util.ShopProductQtyRules;
import vip.ql.shop.modular.product.util.ShopMallHomeProductRules;
import vip.ql.delivery.modular.freight.entity.DeliveryFreightTemplate;
import vip.ql.delivery.modular.freight.service.DeliveryFreightTemplateService;
import vip.ql.shop.modular.product.util.ShopProductFormHelper;
import vip.ql.shop.modular.product.util.SkuInventoryBarrelAlign;
import vip.ql.shop.modular.product.util.ShopProductFreightTemplateRules;
import vip.ql.shop.modular.product.util.ShopProductGiftPackageRules;
import vip.ql.shop.modular.product.util.ShopProductFirstSignRuleSupport;
import vip.ql.shop.modular.product.util.ShopProductAudienceQuery;
import vip.ql.shop.modular.product.util.ShopProductAudienceRules;
import vip.ql.shop.modular.product.util.ShopProductAudienceRules.AudienceUser;
import vip.ql.shop.modular.product.util.ShopProductAudienceRules.TagConfig;
import vip.ql.shop.modular.product.util.ShopProductProxyPayRules;
import vip.ql.shop.modular.product.util.ShopProductStagePayRules;
import vip.ql.shop.modular.product.util.ShopProductPurchaseSceneHelper;
import vip.ql.shop.modular.product.result.ShopProductClientResult;
import vip.ql.shop.modular.product.util.FirstExperienceTipAssembler;
import vip.ql.common.enums.CommonDeleteFlagEnum;
import vip.ql.common.enums.CommonSortOrderEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.common.prop.CommonProperties;
import vip.ql.common.util.FileAccessUrlSupport;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.util.HtmlSanitizeSupport;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.entity.ShopProductFirstSignRule;
import vip.ql.shop.modular.product.mapper.ShopProductMapper;
import vip.ql.shop.modular.product.param.ShopProductAddParam;
import vip.ql.shop.modular.product.param.ShopProductEditParam;
import vip.ql.shop.modular.product.param.ShopProductExportRow;
import vip.ql.shop.modular.product.param.ShopProductIdParam;
import vip.ql.shop.modular.product.param.ShopProductBatchAuditRejectParam;
import vip.ql.shop.modular.product.param.ShopProductBatchMetaParam;
import vip.ql.shop.modular.product.param.ShopProductBatchStatusParam;
import vip.ql.shop.modular.product.param.ShopProductPageParam;
import vip.ql.shop.modular.product.param.ShopProductSupplierAuditParam;
import vip.ql.shop.modular.product.entity.ShopProductAuditLog;
import vip.ql.shop.modular.product.param.ShopProductSpecGroupParam;
import vip.ql.shop.modular.product.service.ShopProductAuditLogService;
import vip.ql.shop.modular.product.result.ShopProductStatisticsResult;
import vip.ql.shop.modular.product.result.ShopProductTabSummaryResult;
import vip.ql.shop.modular.product.service.ShopProductAllocRuleSyncService;
import vip.ql.shop.modular.brand.entity.ShopBrand;
import vip.ql.shop.modular.brand.mapper.ShopBrandMapper;
import vip.ql.shop.modular.producttag.entity.ShopProductTagRel;
import vip.ql.shop.modular.producttag.mapper.ShopProductTagRelMapper;
import vip.ql.shop.modular.producttag.service.ShopProductTagService;
import vip.ql.shop.modular.product.service.ShopProductFirstSignRuleService;
import vip.ql.shop.modular.product.service.ShopProductService;
import vip.ql.shop.modular.product.support.SupplierProductPriceHold;
import vip.ql.shop.modular.product.support.ShopProductClientListQuery;
import vip.ql.shop.modular.productcategory.ShopProductCategoryScope;
import vip.ql.shop.modular.productcategory.entity.ShopProductCategory;
import vip.ql.shop.modular.productcategory.service.ShopProductCategoryService;
import vip.ql.supplier.modular.supplier.entity.Supplier;
import vip.ql.supplier.modular.supplier.service.SupplierService;
import vip.ql.shop.modular.productparam.entity.ShopProductParam;
import vip.ql.shop.modular.productparam.param.ShopProductParamAddParam;
import vip.ql.shop.modular.productparam.service.ShopProductParamService;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;
import vip.ql.shop.modular.productsku.param.ShopProductSkuAddParam;
import vip.ql.shop.modular.product.param.ShopProductImageParam;
import vip.ql.shop.core.ShopProductImageHelper;
import vip.ql.shop.modular.productimage.entity.ShopProductImage;
import vip.ql.shop.modular.productimage.service.ShopProductImageService;
import vip.ql.order.modular.business.entity.ShopUserProductFirst;
import vip.ql.order.api.OrderApi;
import vip.ql.order.modular.perf.ProductPerfQuotaSnapshot;
import vip.ql.shop.modular.productspec.service.ShopProductSpecService;
import vip.ql.shop.modular.productsku.service.ShopProductSkuService;
import vip.ql.shop.modular.productbundle.param.ShopProductBundleItemParam;
import vip.ql.shop.modular.productbundle.service.ShopProductBundleService;

import vip.ql.common.util.CommonDownloadUtil;
import vip.ql.common.util.CommonResponseUtil;

import jakarta.annotation.Resource;
import java.io.File;
import java.io.Serializable;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;
import java.util.Collection;
import java.util.Objects;
import java.util.Collections;
import java.util.Objects;
import java.util.Date;
import java.util.Objects;
import java.util.HashMap;
import java.util.Objects;
import java.util.List;
import java.util.Objects;
import java.util.Map;
import java.util.Objects;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 商品维护Service接口实现类
 *
 * @author 百花缭乱
 **/
@Service
@Slf4j
public class ShopProductServiceImpl extends ServiceImpl<ShopProductMapper, ShopProduct> implements ShopProductService {

    private static final int LOW_STOCK_THRESHOLD = 10;

    /** 身份套餐、拓客套餐绑定很少变。列表每次远程查会把投资服务的连接打满。 */
    private static final long HIDDEN_MALL_PRODUCT_TTL_MS = 30_000L;

    private final Object hiddenMallProductLock = new Object();

    private volatile boolean hiddenMallProductLoaded;

    private volatile long hiddenMallProductLoadedAt;

    private volatile Set<Long> hiddenMallProductIds = Set.of();

    @Resource
    private ShopProductAuditLogService shopProductAuditLogService;

    @Resource
    private CommonProperties commonProperties;

    @Resource
    private ShopProductCategoryService shopProductCategoryService;

    @Resource
    private ShopProductSkuService shopProductSkuService;

    @Resource
    private ShopProductBundleService shopProductBundleService;

    @Resource
    private ShopProductParamService shopProductParamService;

    @Resource
    private ShopProductImageService shopProductImageService;

    @Resource
    private OrderApi orderApi;

    @Resource
    private ShopProductSpecService shopProductSpecService;

    @Resource
    private ShopProductAllocRuleSyncService shopProductAllocRuleSyncService;

    @Resource
    private BizAllocationBeneficiaryMapper bizAllocationBeneficiaryMapper;

    @Resource
    private MemberProfileApi memberProfileApi;

    @Resource
    private ShopBrandMapper shopBrandMapper;

    @Resource
    private ShopProductFirstSignRuleService shopProductFirstSignRuleService;

    @Resource
    private ShopProductTagRelMapper shopProductTagRelMapper;

    @Resource
    private ShopProductTagService shopProductTagService;

    @Resource
    private BenefitIssueApi benefitIssueApi;

    @Resource
    private DeliveryFreightTemplateService deliveryFreightTemplateService;

    @Resource
    private SupplierService supplierService;

    /** 后台商品概览：待审不进全部，低库存阈值 10。 */
    @Override
    public ShopProductStatisticsResult statistics() {
        ShopProductStatisticsResult result = new ShopProductStatisticsResult();
        // 待审不进「全部」；复购口径 = 未开或没填首单体验
        result.setTotalCount(countActive(w -> w.ne(ShopProduct::getStatus, "AUDIT_PENDING")));
        result.setOnShelfCount(countActive(w -> w.eq(ShopProduct::getStatus, "ON")));
        result.setWarehouseCount(countActive(w -> w.eq(ShopProduct::getStatus, "OFF")));
        result.setFirstOrderCount(countActive(w -> w.eq(ShopProduct::getFirstExperienceEnabled, "Y")));
        result.setRepurchaseCount(countActive(w -> w.and(q -> q.eq(ShopProduct::getFirstExperienceEnabled, "N")
                .or().isNull(ShopProduct::getFirstExperienceEnabled))));
        result.setBrandCount(shopBrandMapper.selectCount(new QueryWrapper<ShopBrand>()
                .lambda().eq(ShopBrand::getDeleteFlag, CommonDeleteFlagEnum.NOT_DELETE.name())));
        result.setLowStockCount(countActive(w -> w.le(ShopProduct::getStock, LOW_STOCK_THRESHOLD)));
        return result;
    }

    /** 后台 Tab 角标；回收站必须走含软删计数。 */
    @Override
    public ShopProductTabSummaryResult tabSummary() {
        ShopProductTabSummaryResult result = new ShopProductTabSummaryResult();
        result.setAllCount(countActive(w -> w.ne(ShopProduct::getStatus, "AUDIT_PENDING")));
        result.setOnShelfCount(countActive(w -> w.eq(ShopProduct::getStatus, "ON")));
        result.setOffShelfCount(countActive(w -> w.eq(ShopProduct::getStatus, "OFF")));
        result.setDraftCount(countActive(w -> w.eq(ShopProduct::getStatus, "DRAFT")));
        result.setAuditPendingCount(countActive(w -> w.eq(ShopProduct::getStatus, "AUDIT_PENDING")));
        QueryWrapper<ShopProduct> deletedWrapper = new QueryWrapper<ShopProduct>().checkSqlInjection();
        deletedWrapper.lambda().eq(ShopProduct::getDeleteFlag, CommonDeleteFlagEnum.DELETED.name());
        Long deletedCount = baseMapper.countIncludeDeleted(deletedWrapper);
        result.setDeletedCount(deletedCount != null ? deletedCount : 0L);
        return result;
    }

    /** 只统计未删除商品。 */
    private long countActive(java.util.function.Consumer<com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ShopProduct>> consumer) {
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ShopProduct> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ShopProduct>()
                        .eq(ShopProduct::getDeleteFlag, CommonDeleteFlagEnum.NOT_DELETE.name());
        consumer.accept(wrapper);
        return this.count(wrapper);
    }

    /** 只恢复回收站里的商品，并写操作日志。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void restore(List<ShopProductIdParam> shopProductIdParamList) {
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if (loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            throw new CommonException("您没有权限恢复商品");
        }
        for (ShopProductIdParam idParam : shopProductIdParamList) {
            ShopProduct product = baseMapper.selectByIdIncludeDeleted(idParam.getId());
            if (product == null || !CommonDeleteFlagEnum.DELETED.name().equals(product.getDeleteFlag())) {
                throw new CommonException("商品不在回收站中，id值为：{}", idParam.getId());
            }
            int rows = baseMapper.restoreProductById(idParam.getId());
            if (rows == 0) {
                throw new CommonException("恢复商品失败，id值为：{}", idParam.getId());
            }
            shopProductAuditLogService.appendLog(idParam.getId(), "RESTORE", "从回收站恢复",
                    "DELETED", product.getStatus(), null);
        }
    }

    /** 回收站 Tab 走含软删分页；其它 Tab 排除已删。 */
    @Override
    public Page<ShopProduct> page(ShopProductPageParam shopProductPageParam) {
        QueryWrapper<ShopProduct> queryWrapper = buildPageQueryWrapper(shopProductPageParam);
        // 校验数据范围
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if(loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            return new Page<>();
        }
        if(ObjectUtil.isNotEmpty(loginUserDataScope)) {
            // 根据业务需要，取消下面注释并修改为实际的数据范围字段，例如：orgId
            // CommonSqlUtil.scopeIn(queryWrapper.lambda(), ShopProduct::getOrgId, StpUtil.getLoginIdAsString(), CommonServletUtil.getRequest().getServletPath());
        }
        Page<ShopProduct> result;
        if ("DELETED".equals(shopProductPageParam.getQuickTab())) {
            // 回收站 Tab 必须含软删行
            result = baseMapper.selectPageIncludeDeleted(CommonPageRequest.defaultPage(), queryWrapper);
        } else {
            result = this.page(CommonPageRequest.defaultPage(), queryWrapper);
        }
        enrichDisplayMainImage(result.getRecords());
        fillSupplierName(result.getRecords());
        return result;
    }

    /** 供应商名称：列表只存 supplierId，回填名称供前端展示。 */
    private void fillSupplierName(List<ShopProduct> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        List<Long> supplierIds = records.stream()
                .map(ShopProduct::getSupplierId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (ObjectUtil.isEmpty(supplierIds)) {
            return;
        }
        Map<Long, String> supplierNameMap = new HashMap<>();
        for (Supplier supplier : supplierService.listByIds(supplierIds)) {
            supplierNameMap.put(supplier.getId(), supplier.getSupplierName());
        }
        for (ShopProduct product : records) {
            if (product.getSupplierId() != null) {
                product.setSupplierName(supplierNameMap.get(product.getSupplierId()));
            }
        }
    }

    /** 列表主图：默认 SKU 优先，缺图再拼多图表。 */
    private void enrichDisplayMainImage(List<ShopProduct> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        List<Long> productIds = records.stream()
                .map(ShopProduct::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (ObjectUtil.isEmpty(productIds)) {
            return;
        }
        List<Long> defaultSkuIds = records.stream()
                .map(ShopProduct::getDefaultSkuId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        List<ShopProductSku> defaultSkus = ObjectUtil.isEmpty(defaultSkuIds)
                ? new ArrayList<>()
                : new ArrayList<>(shopProductSkuService.listByIds(defaultSkuIds));
        List<ShopProductSku> fallbackSkus = shopProductSkuService.lambdaQuery()
                .in(ShopProductSku::getProductId, productIds)
                .in(ShopProductSku::getIsDefault, "Y", "YES")
                .eq(ShopProductSku::getDeleteFlag, CommonDeleteFlagEnum.NOT_DELETE.name())
                .list();
        for (ShopProductSku sku : fallbackSkus) {
            if (defaultSkus.stream().noneMatch(item -> item.getId().equals(sku.getId()))) {
                defaultSkus.add(sku);
            }
        }
        List<ShopProductImage> images = shopProductImageService.lambdaQuery()
                .in(ShopProductImage::getProductId, productIds)
                .orderByAsc(ShopProductImage::getSortCode)
                .orderByAsc(ShopProductImage::getId)
                .list();
        ShopProductImageHelper.fillDisplayMainImage(records, defaultSkus, images);
        for (ShopProduct product : records) {
            rewriteProductImages(product);
            SupplierProductPriceHold.overlayForAuditList(product);
        }
    }

    /** 商品自己没主图才抄默认 SKU。 */
    private void syncMainImageFromDefaultSku(ShopProduct shopProduct, ShopProductSku defaultSku) {
        if (StrUtil.isNotBlank(shopProduct.getMainImage()) || defaultSku == null) {
            return;
        }
        if (StrUtil.isNotBlank(defaultSku.getMainImage())) {
            shopProduct.setMainImage(defaultSku.getMainImage());
        }
    }

    /** 「全部」排除待审；DELETED 只筛软删标记。 */
    private void applyQuickTab(QueryWrapper<ShopProduct> queryWrapper, String quickTab) {
        switch (quickTab) {
            case "ON" -> queryWrapper.lambda().eq(ShopProduct::getStatus, "ON");
            case "OFF" -> queryWrapper.lambda().eq(ShopProduct::getStatus, "OFF");
            case "DRAFT" -> queryWrapper.lambda().eq(ShopProduct::getStatus, "DRAFT");
            case "DELETED" -> queryWrapper.lambda()
                    .eq(ShopProduct::getDeleteFlag, CommonDeleteFlagEnum.DELETED.name());
            default -> queryWrapper.lambda().ne(ShopProduct::getStatus, "AUDIT_PENDING");
        }
    }

    private QueryWrapper<ShopProduct> buildPageQueryWrapper(ShopProductPageParam shopProductPageParam) {
        QueryWrapper<ShopProduct> queryWrapper = new QueryWrapper<ShopProduct>().checkSqlInjection();
        if (shopProductPageParam.getId() != null) {
            queryWrapper.lambda().eq(ShopProduct::getId, shopProductPageParam.getId());
        }
        if (StrUtil.isNotBlank(shopProductPageParam.getProductIds())) {
            List<Long> idList = StrUtil.split(shopProductPageParam.getProductIds().trim(), ',').stream()
                    .map(String::trim)
                    .filter(StrUtil::isNotBlank)
                    .map(Long::parseLong)
                    .distinct()
                    .collect(Collectors.toList());
            if (ObjectUtil.isNotEmpty(idList)) {
                queryWrapper.lambda().in(ShopProduct::getId, idList);
            }
        }
        if (StrUtil.isNotBlank(shopProductPageParam.getSearchKey())) {
            String searchKey = shopProductPageParam.getSearchKey().trim();
            queryWrapper.lambda().and(q -> q.like(ShopProduct::getProductName, searchKey)
                    .or().like(ShopProduct::getProductCode, searchKey));
        }
        if (ObjectUtil.isNotEmpty(shopProductPageParam.getCategoryId())) {
            Long categoryId = shopProductPageParam.getCategoryId();
            ShopProductCategory category = shopProductCategoryService.getById(categoryId);
            if (category != null && ObjectUtil.equal(category.getLevel(), 1)) {
                // 一级分类带上所有二级，避免只筛到父级自己
                List<ShopProductCategory> children = shopProductCategoryService.lambdaQuery()
                        .eq(ShopProductCategory::getParentId, categoryId).list();
                List<Long> categoryIdList = new ArrayList<>();
                categoryIdList.add(categoryId);
                if (ObjectUtil.isNotEmpty(children)) {
                    categoryIdList.addAll(children.stream()
                            .map(ShopProductCategory::getId).collect(Collectors.toList()));
                }
                queryWrapper.lambda().in(ShopProduct::getCategoryId, categoryIdList);
            } else {
                queryWrapper.lambda().eq(ShopProduct::getCategoryId, categoryId);
            }
        }
        if (ObjectUtil.isNotEmpty(shopProductPageParam.getProductName())) {
            queryWrapper.lambda().like(ShopProduct::getProductName, shopProductPageParam.getProductName());
        }
        if (ObjectUtil.isNotEmpty(shopProductPageParam.getProductCode())) {
            queryWrapper.lambda().like(ShopProduct::getProductCode, shopProductPageParam.getProductCode());
        }
        if (ObjectUtil.isNotEmpty(shopProductPageParam.getBrandId())) {
            queryWrapper.lambda().eq(ShopProduct::getBrandId, shopProductPageParam.getBrandId());
        }
        if (ObjectUtil.isNotEmpty(shopProductPageParam.getIsHot())) {
            queryWrapper.lambda().eq(ShopProduct::getIsHot, shopProductPageParam.getIsHot());
        }
        if (ObjectUtil.isNotEmpty(shopProductPageParam.getIsNew())) {
            queryWrapper.lambda().eq(ShopProduct::getIsNew, shopProductPageParam.getIsNew());
        }
        if (ObjectUtil.isNotEmpty(shopProductPageParam.getSupplierId())) {
            queryWrapper.lambda().eq(ShopProduct::getSupplierId, shopProductPageParam.getSupplierId());
        }
        if (ObjectUtil.isNotEmpty(shopProductPageParam.getAddSource())) {
            queryWrapper.lambda().eq(ShopProduct::getAddSource, shopProductPageParam.getAddSource());
        }
        if (StrUtil.isNotBlank(shopProductPageParam.getSkuCode())) {
            queryWrapper.apply("EXISTS (SELECT 1 FROM shop_product_sku s WHERE s.product_id = shop_product.id "
                            + "AND s.delete_flag = 'NOT_DELETE' AND s.sku_code LIKE {0})",
                    "%" + shopProductPageParam.getSkuCode() + "%");
        }
        if ("Y".equals(shopProductPageParam.getMinSku())) {
            queryWrapper.apply("EXISTS (SELECT 1 FROM shop_product_sku s WHERE s.product_id = shop_product.id "
                    + "AND s.delete_flag = 'NOT_DELETE' AND s.bundle_component_enabled = 'Y')");
        } else if ("N".equals(shopProductPageParam.getMinSku())) {
            queryWrapper.apply("NOT EXISTS (SELECT 1 FROM shop_product_sku s WHERE s.product_id = shop_product.id "
                    + "AND s.delete_flag = 'NOT_DELETE' AND s.bundle_component_enabled = 'Y')");
        }
        if (shopProductPageParam.getStockLt() != null) {
            queryWrapper.lambda().le(ShopProduct::getStock, shopProductPageParam.getStockLt());
        }
        if (StrUtil.isNotBlank(shopProductPageParam.getQuickTab())) {
            applyQuickTab(queryWrapper, shopProductPageParam.getQuickTab());
        } else if (ObjectUtil.isNotEmpty(shopProductPageParam.getStatus())) {
            queryWrapper.lambda().eq(ShopProduct::getStatus, shopProductPageParam.getStatus());
        } else if (ObjectUtil.isNotEmpty(shopProductPageParam.getExcludeStatus())) {
            queryWrapper.lambda().ne(ShopProduct::getStatus, shopProductPageParam.getExcludeStatus());
        }
        if (ObjectUtil.isAllNotEmpty(shopProductPageParam.getSortField(), shopProductPageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(shopProductPageParam.getSortOrder());
            queryWrapper.orderBy(true, CommonSortOrderEnum.isAsc(shopProductPageParam.getSortOrder()),
                    StrUtil.toUnderlineCase(shopProductPageParam.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(ShopProduct::getSortCode);
        }
        return queryWrapper;
    }

    /**
     * 新增商品：规格/SKU/套餐/图片/首单规则一次写完，再同步分佣到订单服务。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public ShopProduct add(ShopProductAddParam shopProductAddParam) {
        ShopProduct shopProduct = BeanUtil.toBean(shopProductAddParam, ShopProduct.class);
        shopProduct.setDescription(HtmlSanitizeSupport.sanitize(shopProduct.getDescription()));
        ShopProductProxyPayRules.apply(shopProduct);
        ShopProductStagePayRules.apply(shopProduct);
        ShopProductAfterSaleRules.apply(shopProduct);
        ShopProductBuyGateRules.apply(shopProduct);
        ShopProductQtyRules.apply(shopProduct);
        normalizeProductForm(shopProduct);
        applyFreightTemplate(shopProduct, null, null);
        ShopProductGiftPackageRules.apply(shopProduct);
        clearLegacyBenefitColumns(shopProduct);
        syncMainImageFromList(shopProduct, shopProductAddParam.getImageList());
        // 校验数据范围
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if(loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            throw new CommonException("您没有权限增加商品维护");
        }
        if(ObjectUtil.isNotEmpty(loginUserDataScope)) {
            // 根据业务需要，取消下面注释并修改为实际的数据范围字段，例如：orgId
        }

        this.save(shopProduct);
        shopProductSpecService.replaceByProductId(shopProduct.getId(), shopProductAddParam.getSpecGroupList());
        // 保存SKU列表并获取默认规格
        ShopProductSku defaultSku = saveSkuList(shopProductAddParam.getSkuList(), shopProduct);
        if (defaultSku != null) {
            syncProductFromDefaultSku(shopProduct, defaultSku);
            syncMainImageFromDefaultSku(shopProduct, defaultSku);
            this.updateById(shopProduct);
        }
        saveBundleItems(shopProduct, defaultSku, shopProductAddParam.getBundleItems());
        // 保存参数列表
        saveParamList(shopProductAddParam.getParamList(), shopProduct.getId());
        shopProductImageService.replaceByProductId(shopProduct.getId(), shopProductAddParam.getImageList());
        applyFirstSignRules(shopProduct, shopProductAddParam.getFirstOrderRedPacket(),
                shopProductAddParam.getFirstSignUnified(), shopProductAddParam.getFirstExperienceTimes(),
                shopProductAddParam.getFirstSignRules());
        this.updateById(shopProduct);
        syncProductAllocRules(shopProduct);
        replaceProductTags(shopProduct.getId(), shopProductAddParam.getTagIds());
        return shopProduct;
    }

    /**
     * 编辑：红包开关没传则保留原值；业绩规则不让商品表单覆盖。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ShopProductEditParam shopProductEditParam) {
        ShopProduct shopProduct = this.queryEntity(shopProductEditParam.getId());
        ShopProduct beforeProduct = BeanUtil.copyProperties(shopProduct, ShopProduct.class);
        List<ShopProductSku> beforeSkuList = shopProductSkuService.lambdaQuery()
                .eq(ShopProductSku::getProductId, shopProductEditParam.getId())
                .list();
        String existingFirstOrderRedPacket = shopProduct.getFirstOrderRedPacket();
        String existingIsGiftPackage = shopProduct.getIsGiftPackage();
        String existingProxyPayRoles = shopProduct.getProxyPayRoles();
        String existingProxyPayMethods = shopProduct.getProxyPayMethods();
        String existingAllowSelfPay = shopProduct.getAllowSelfPay();
        String existingStagePayLottery = shopProduct.getStagePayLottery();
        BeanUtil.copyProperties(shopProductEditParam, shopProduct);
        shopProduct.setDescription(HtmlSanitizeSupport.sanitize(shopProduct.getDescription()));
        if (StrUtil.isBlank(shopProductEditParam.getFirstOrderRedPacket())) {
            // 空不当 N，避免误关红包清档位
            shopProduct.setFirstOrderRedPacket(existingFirstOrderRedPacket);
        }
        shopProduct.setIsGiftPackage(ShopProductGiftPackageRules.keepIfBlank(
                shopProductEditParam.getIsGiftPackage(), existingIsGiftPackage));
        ShopProductProxyPayRules.keepRolesWhenAbsent(
                shopProduct, shopProductEditParam.getProxyPayRoles(), existingProxyPayRoles);
        ShopProductProxyPayRules.keepMethodsWhenAbsent(
                shopProduct, shopProductEditParam.getProxyPayMethods(), existingProxyPayMethods);
        ShopProductProxyPayRules.keepSelfPayWhenAbsent(
                shopProduct, shopProductEditParam.getAllowSelfPay(), existingAllowSelfPay);
        if (shopProductEditParam.getStagePayLottery() == null) {
            shopProduct.setStagePayLottery(existingStagePayLottery);
        }
        ShopProductProxyPayRules.apply(shopProduct);
        ShopProductStagePayRules.apply(shopProduct);
        ShopProductAfterSaleRules.apply(shopProduct);
        ShopProductBuyGateRules.apply(shopProduct);
        ShopProductQtyRules.apply(shopProduct);
        // 业绩开关走独立配置，商品保存不能改
        shopProduct.setPerfRuleEnabled(beforeProduct.getPerfRuleEnabled());
        shopProduct.setPerfTimeMode(beforeProduct.getPerfTimeMode());
        shopProduct.setPerfWindowDays(beforeProduct.getPerfWindowDays());
        normalizeProductForm(shopProduct);
        applyFreightTemplate(shopProduct, beforeProduct.getFreightTemplateId(), beforeProduct.getSupplierId());
        ShopProductGiftPackageRules.apply(shopProduct);
        clearLegacyBenefitColumns(shopProduct);
        syncMainImageFromList(shopProduct, shopProductEditParam.getImageList());
        // 校验数据范围
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if(loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            throw new CommonException("您没有权限编辑商品维护");
        }
        if(ObjectUtil.isNotEmpty(loginUserDataScope)) {
            // 根据业务需要，取消下面注释并修改为实际的数据范围字段，例如：orgId
        }

        this.updateById(shopProduct);
        shopProductSpecService.replaceByProductId(shopProductEditParam.getId(), shopProductEditParam.getSpecGroupList());
        // 增量保存SKU，保留既有ID，避免套餐关系和历史引用失效
        ShopProductSku defaultSku = saveSkuList(shopProductEditParam.getSkuList(), shopProduct);
        syncProductFromDefaultSku(shopProduct, defaultSku);
        syncMainImageFromDefaultSku(shopProduct, defaultSku);
        this.updateById(shopProduct);
        saveBundleItems(shopProduct, defaultSku, shopProductEditParam.getBundleItems());
        // 删除旧参数，保存新参数列表
        shopProductParamService.lambdaUpdate().eq(ShopProductParam::getProductId, shopProductEditParam.getId()).remove();
        saveParamList(shopProductEditParam.getParamList(), shopProductEditParam.getId());
        shopProductImageService.replaceByProductId(shopProductEditParam.getId(), shopProductEditParam.getImageList());
        applyFirstSignRules(shopProduct, shopProductEditParam.getFirstOrderRedPacket(),
                shopProductEditParam.getFirstSignUnified(), shopProductEditParam.getFirstExperienceTimes(),
                shopProductEditParam.getFirstSignRules());
        this.updateById(shopProduct);
        syncProductAllocRules(shopProduct);
        if (shopProductEditParam.getTagIds() != null) {
            replaceProductTags(shopProductEditParam.getId(), shopProductEditParam.getTagIds());
        }
        appendPriceAndCommissionChangeLogs(beforeProduct, beforeSkuList, shopProduct, shopProductEditParam.getSkuList());
    }

    /** 记录价格 / 分佣模式变更到操作记录 */
    private void appendPriceAndCommissionChangeLogs(ShopProduct beforeProduct, List<ShopProductSku> beforeSkuList,
                                                    ShopProduct afterProduct, List<ShopProductSkuAddParam> afterSkuList) {
        if (beforeProduct == null || afterProduct == null || afterProduct.getId() == null) {
            return;
        }
        List<String> priceChanges = buildSkuPriceChangeRemarks(beforeSkuList, afterSkuList);
        if (ObjectUtil.isNotEmpty(priceChanges)) {
            shopProductAuditLogService.appendLog(afterProduct.getId(), "EDIT_PRICE", "修改价格",
                    null, null, truncateRemark(String.join("；", priceChanges)));
        }
        List<String> commissionChanges = buildCommissionChangeRemarks(beforeProduct, afterProduct);
        if (ObjectUtil.isNotEmpty(commissionChanges)) {
            shopProductAuditLogService.appendLog(afterProduct.getId(), "EDIT_COMMISSION", "修改分佣模式",
                    commissionModeLabel(beforeProduct), commissionModeLabel(afterProduct),
                    truncateRemark(String.join("；", commissionChanges)));
        }
        List<String> qtyChanges = ShopProductQtyRules.buildQtyChangeRemarks(
                beforeProduct.getMinBuyQty(), afterProduct.getMinBuyQty(),
                beforeProduct.getMaxBuyQty(), afterProduct.getMaxBuyQty());
        if (ObjectUtil.isNotEmpty(qtyChanges)) {
            shopProductAuditLogService.appendLog(afterProduct.getId(), "EDIT_QTY", "修改起限购",
                    null, null, truncateRemark(String.join("；", qtyChanges)));
        }
    }

    /** 按 skuCode 优先、规格描述兜底对齐新旧 SKU，避免改码后对不上价。 */
    private List<String> buildSkuPriceChangeRemarks(List<ShopProductSku> beforeSkuList,
                                                    List<ShopProductSkuAddParam> afterSkuList) {
        List<String> changes = new ArrayList<>();
        Map<String, ShopProductSku> beforeMap = new HashMap<>();
        if (ObjectUtil.isNotEmpty(beforeSkuList)) {
            for (ShopProductSku sku : beforeSkuList) {
                beforeMap.put(skuMatchKey(sku.getSkuCode(), sku.getSpecDesc()), sku);
            }
        }
        if (ObjectUtil.isEmpty(afterSkuList)) {
            return changes;
        }
        for (ShopProductSkuAddParam after : afterSkuList) {
            String key = skuMatchKey(after.getSkuCode(), after.getSpecDesc());
            ShopProductSku before = beforeMap.get(key);
            String skuLabel = StrUtil.blankToDefault(after.getSpecDesc(),
                    StrUtil.blankToDefault(after.getSkuCode(), "规格"));
            if (before == null) {
                changes.add(skuLabel + " 新增(体验价=" + fmtMoney(after.getFirstPrice())
                        + ",复购价=" + fmtMoney(after.getRepurchasePrice())
                        + ",结算价=" + fmtMoney(after.getCostPrice()) + ")");
                continue;
            }
            List<String> fieldChanges = new ArrayList<>();
            appendMoneyChange(fieldChanges, "体验价", before.getFirstPrice(), after.getFirstPrice());
            appendMoneyChange(fieldChanges, "复购价", before.getRepurchasePrice(), after.getRepurchasePrice());
            appendMoneyChange(fieldChanges, "结算价", before.getCostPrice(), after.getCostPrice());
            if (ObjectUtil.isNotEmpty(fieldChanges)) {
                changes.add(skuLabel + "：" + String.join("，", fieldChanges));
            }
            beforeMap.remove(key);
        }
        for (ShopProductSku removed : beforeMap.values()) {
            String skuLabel = StrUtil.blankToDefault(removed.getSpecDesc(),
                    StrUtil.blankToDefault(removed.getSkuCode(), "规格"));
            changes.add(skuLabel + " 已删除(原体验价=" + fmtMoney(removed.getFirstPrice())
                    + ",复购价=" + fmtMoney(removed.getRepurchasePrice())
                    + ",结算价=" + fmtMoney(removed.getCostPrice()) + ")");
        }
        return changes;
    }

    private List<String> buildCommissionChangeRemarks(ShopProduct before, ShopProduct after) {
        List<String> changes = new ArrayList<>();
        appendYnChange(changes, "是否参与分佣", before.getParticipateCommission(), after.getParticipateCommission());
        appendYnChange(changes, "是否参与首单体验", before.getFirstExperienceEnabled(), after.getFirstExperienceEnabled());
        appendTextChange(changes, "首单分配规则", String.valueOf(before.getFirstAllocRuleId()), String.valueOf(after.getFirstAllocRuleId()));
        appendTextChange(changes, "复购分配规则", String.valueOf(before.getRepurchaseAllocRuleId()), String.valueOf(after.getRepurchaseAllocRuleId()));
        appendTextChange(changes, "商品分配规则", String.valueOf(before.getDefaultAllocRuleId()), String.valueOf(after.getDefaultAllocRuleId()));
        appendTextChange(changes, "体验次数",
                before.getFirstExperienceTimes() == null ? null : String.valueOf(before.getFirstExperienceTimes()),
                after.getFirstExperienceTimes() == null ? null : String.valueOf(after.getFirstExperienceTimes()));
        appendYnChange(changes, "首单红包", before.getFirstOrderRedPacket(), after.getFirstOrderRedPacket());
        appendYnChange(changes, "允许代付", before.getAllowProxyPay(), after.getAllowProxyPay());
        appendTextChange(changes, "代付者身份", before.getProxyPayRoles(), after.getProxyPayRoles());
        appendYnChange(changes, "允许代抽", before.getProxyPayLottery(), after.getProxyPayLottery());
        appendYnChange(changes, "允许阶段付", before.getAllowStagePay(), after.getAllowStagePay());
        appendYnChange(changes, "阶段代抽", before.getStagePayLottery(), after.getStagePayLottery());
        appendTextChange(changes, "第一阶段代付比例",
                before.getStage1Ratio() == null ? null : String.valueOf(before.getStage1Ratio()),
                after.getStage1Ratio() == null ? null : String.valueOf(after.getStage1Ratio()));
        appendTextChange(changes, "第一阶段支付方式", before.getStage1PayMethods(), after.getStage1PayMethods());
        appendTextChange(changes, "第二阶段代付比例",
                before.getStage2Ratio() == null ? null : String.valueOf(before.getStage2Ratio()),
                after.getStage2Ratio() == null ? null : String.valueOf(after.getStage2Ratio()));
        appendTextChange(changes, "第二阶段支付方式", before.getStage2PayMethods(), after.getStage2PayMethods());
        appendTextChange(changes, "前置抵扣账户", before.getPreDeductAccounts(), after.getPreDeductAccounts());
        appendYnChange(changes, "允许售后", before.getAllowAfterSale(), after.getAllowAfterSale());
        appendYnChange(changes, "允许取消", before.getAllowCancel(), after.getAllowCancel());
        appendTextChange(changes, "签到次数",
                before.getSignTimes() == null ? null : String.valueOf(before.getSignTimes()),
                after.getSignTimes() == null ? null : String.valueOf(after.getSignTimes()));
        appendTextChange(changes, "余额比例%",
                before.getBalanceRatio() == null ? null : String.valueOf(before.getBalanceRatio()),
                after.getBalanceRatio() == null ? null : String.valueOf(after.getBalanceRatio()));
        appendTextChange(changes, "代金券比例%",
                before.getVoucherRatio() == null ? null : String.valueOf(before.getVoucherRatio()),
                after.getVoucherRatio() == null ? null : String.valueOf(after.getVoucherRatio()));
        appendTextChange(changes, "余额最大抵扣比例%",
                before.getMaxBalanceDeductRatio() == null ? null : String.valueOf(before.getMaxBalanceDeductRatio()),
                after.getMaxBalanceDeductRatio() == null ? null : String.valueOf(after.getMaxBalanceDeductRatio()));
        appendTextChange(changes, "充值金最大抵扣比例%",
                before.getMaxRechargeCreditDeductRatio() == null ? null : String.valueOf(before.getMaxRechargeCreditDeductRatio()),
                after.getMaxRechargeCreditDeductRatio() == null ? null : String.valueOf(after.getMaxRechargeCreditDeductRatio()));
        appendYnChange(changes, "允许复购券抵扣", before.getAllowVoucherDeduct(), after.getAllowVoucherDeduct());
        appendTextChange(changes, "最大抵扣比例%",
                before.getMaxVoucherDeductRatio() == null ? null : String.valueOf(before.getMaxVoucherDeductRatio()),
                after.getMaxVoucherDeductRatio() == null ? null : String.valueOf(after.getMaxVoucherDeductRatio()));
        appendTextChange(changes, "前置完成商品",
                before.getRequirePurchasedProductId() == null ? null : String.valueOf(before.getRequirePurchasedProductId()),
                after.getRequirePurchasedProductId() == null ? null : String.valueOf(after.getRequirePurchasedProductId()));
        appendTextChange(changes, "互斥完成商品",
                before.getExcludeIfPurchasedProductId() == null ? null : String.valueOf(before.getExcludeIfPurchasedProductId()),
                after.getExcludeIfPurchasedProductId() == null ? null : String.valueOf(after.getExcludeIfPurchasedProductId()));
        return changes;
    }

    private String commissionModeLabel(ShopProduct product) {
        if (product == null || !"Y".equalsIgnoreCase(product.getParticipateCommission())) {
            return "不分佣";
        }
        if ("Y".equalsIgnoreCase(product.getFirstExperienceEnabled())) {
            return "参与分佣-首单体验";
        }
        return "参与分佣";
    }

    private String skuMatchKey(String skuCode, String specDesc) {
        if (StrUtil.isNotBlank(skuCode)) {
            return "C:" + skuCode.trim();
        }
        // 没编码时用规格描述，复制商品也能对上
        return "S:" + StrUtil.blankToDefault(specDesc, "").trim();
    }

    private void appendMoneyChange(List<String> changes, String label, BigDecimal before, BigDecimal after) {
        if (moneyEquals(before, after)) {
            return;
        }
        changes.add(label + " " + fmtMoney(before) + "→" + fmtMoney(after));
    }

    private void appendYnChange(List<String> changes, String label, String before, String after) {
        String b = normalizeYnLabel(before);
        String a = normalizeYnLabel(after);
        if (StrUtil.equals(b, a)) {
            return;
        }
        changes.add(label + " " + b + "→" + a);
    }

    private void appendTextChange(List<String> changes, String label, String before, String after) {
        String b = StrUtil.blankToDefault(before, "-");
        String a = StrUtil.blankToDefault(after, "-");
        if (StrUtil.equals(b, a)) {
            return;
        }
        changes.add(label + " " + b + "→" + a);
    }

    private String normalizeYnLabel(String val) {
        if ("Y".equalsIgnoreCase(val) || "YES".equalsIgnoreCase(val) || "true".equalsIgnoreCase(val)) {
            return "是";
        }
        if ("N".equalsIgnoreCase(val) || "NO".equalsIgnoreCase(val) || "false".equalsIgnoreCase(val)) {
            return "否";
        }
        return StrUtil.blankToDefault(val, "-");
    }

    /** 金额比较用 compareTo，避免 1.0 和 1.00 被当成改价。 */
    private boolean moneyEquals(BigDecimal a, BigDecimal b) {
        if (a == null && b == null) {
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        return a.compareTo(b) == 0;
    }

    private String fmtMoney(BigDecimal val) {
        return val == null ? "-" : val.stripTrailingZeros().toPlainString();
    }

    private String truncateRemark(String remark) {
        if (remark == null) {
            return null;
        }
        // 操作日志 remark 列有长度上限
        return remark.length() > 1000 ? remark.substring(0, 997) + "..." : remark;
    }

    /**
     * 权益改走 biz_benefit_binding；商品 grant/gift 散字段停写（兼容期可读回落）。
     */
    private void clearLegacyBenefitColumns(ShopProduct shopProduct) {
        if (shopProduct == null) {
            return;
        }
        shopProduct.setGrantRoleTypeId(null);
        shopProduct.setGrantRoleLevelId(null);
        shopProduct.setGiftPromoterQuota(null);
        shopProduct.setGiftStationQuota(null);
    }

    /** 同步分配规则；开了体验就强制 firstOrderLimit=Y。 */
    private void syncProductAllocRules(ShopProduct shopProduct) {
        shopProductAllocRuleSyncService.syncFromProduct(shopProduct);
        if ("Y".equalsIgnoreCase(shopProduct.getFirstExperienceEnabled())) {
            this.lambdaUpdate().eq(ShopProduct::getId, shopProduct.getId())
                    .set(ShopProduct::getFirstOrderLimit, "Y").update();
        }
    }

    /** 保存参数列表 */
    private void saveParamList(List<ShopProductParamAddParam> paramList, Long productId) {
        if (ObjectUtil.isEmpty(paramList)) return;
        for (ShopProductParamAddParam param : paramList) {
            ShopProductParam entity = BeanUtil.toBean(param, ShopProductParam.class);
            entity.setProductId(productId);
            shopProductParamService.save(entity);
        }
    }

    /** 保存SKU列表，返回默认规格（校验必须有且仅有一个默认）；按商品场景规范化库存/价格，并回写 product.stock */
    private ShopProductSku saveSkuList(List<ShopProductSkuAddParam> skuList, ShopProduct product) {
        ShopProductSku defaultSku = null;
        if (ObjectUtil.isEmpty(skuList)) {
            // 草稿允许暂不配置规格
            if ("DRAFT".equals(product.getStatus())) {
                product.setStock(0);
                return null;
            }
            throw new CommonException("请至少添加一个规格");
        }
        if (product == null || product.getId() == null) {
            throw new CommonException("保存规格缺少商品上下文");
        }
        Long productId = product.getId();
        int defaultCount = 0;
        int totalStock = 0;
        Set<Long> retainedIds = new HashSet<>();
        List<ShopProductSku> barrelChanges = new ArrayList<>();
        for (ShopProductSkuAddParam skuParam : skuList) {
            if (StrUtil.isBlank(skuParam.getSaleUnit())) {
                skuParam.setSaleUnit("件");
            }
            String inventoryUnit = StrUtil.trim(skuParam.getInventoryUnit());
            if ("PIECE".equalsIgnoreCase(inventoryUnit)) {
                skuParam.setInventoryUnit("PIECE");
            } else if ("BARREL".equalsIgnoreCase(inventoryUnit)) {
                skuParam.setInventoryUnit("BARREL");
            } else {
                skuParam.setInventoryUnit(null);
            }
            if (skuParam.getInventoryQty() != null && skuParam.getInventoryQty() < 1) {
                skuParam.setInventoryQty(null);
            }
            skuParam.setBaseBarrelQty(SkuInventoryBarrelAlign.align(
                    skuParam.getInventoryUnit(), skuParam.getInventoryQty(), skuParam.getBaseBarrelQty()));
            ShopProductSku sku = BeanUtil.toBean(skuParam, ShopProductSku.class);
            sku.setProductId(productId);
            if ("BUNDLE".equalsIgnoreCase(product.getProductForm())) {
                // 套餐本身不能再当别人的组成
                sku.setBundleComponentEnabled("N");
            } else if (StrUtil.isBlank(sku.getBundleComponentEnabled())) {
                sku.setBundleComponentEnabled("N");
            }
            applySceneStockAndPrice(sku, product);
            totalStock += ObjectUtil.defaultIfNull(sku.getStock(), 0);
            if (sku.getId() != null) {
                ShopProductSku existing = shopProductSkuService.getById(sku.getId());
                if (existing == null || !productId.equals(existing.getProductId())) {
                    throw new CommonException("SKU不属于当前商品，id值为：{}", sku.getId());
                }
                BigDecimal previousBarrelQty = existing.getBaseBarrelQty();
                shopProductSkuService.updateById(sku);
                if (sku.getBaseBarrelQty() != null
                        && (previousBarrelQty == null || previousBarrelQty.compareTo(sku.getBaseBarrelQty()) != 0)) {
                    barrelChanges.add(sku);
                }
            } else {
                shopProductSkuService.save(sku);
            }
            retainedIds.add(sku.getId());
            if ("Y".equals(sku.getIsDefault())) {
                defaultSku = sku;
                defaultCount++;
            }
        }
        if (defaultCount != 1) {
            throw new CommonException("必须且只能设置一个默认规格，当前默认规格数量：{}", defaultCount);
        }
        if (orderApi != null) {
            for (ShopProductSku changed : barrelChanges) {
                orderApi.syncSkuBarrelSnapshot(changed.getId(), changed.getBaseBarrelQty());
            }
        }
        List<ShopProductSku> removed = shopProductSkuService.lambdaQuery()
                .eq(ShopProductSku::getProductId, productId)
                .notIn(!retainedIds.isEmpty(), ShopProductSku::getId, retainedIds)
                .list();
        for (ShopProductSku sku : removed) {
            long referenced = shopProductBundleService.lambdaQuery()
                    .eq(vip.ql.shop.modular.productbundle.entity.ShopProductBundleItem::getComponentSkuId, sku.getId())
                    .count();
            if (referenced > 0) {
                throw new CommonException("SKU已被{}个套餐引用，不能删除：{}", referenced, sku.getSpecDesc());
            }
            shopProductSkuService.removeById(sku.getId());
        }
        product.setStock(totalStock);
        return defaultSku;
    }

    /** 形态缺省 SINGLE；空业绩规则 id 写成 null 方便后续 isBlank 判断。 */
    private void normalizeProductForm(ShopProduct product) {
        ShopProductFormHelper.normalize(product);
    }

    private void applyFreightTemplate(ShopProduct product, Long previousTemplateId, Long previousSupplierId) {
        ShopProductFreightTemplateRules.apply(product, previousTemplateId, previousSupplierId, templateId -> {
            DeliveryFreightTemplate template = deliveryFreightTemplateService.getById(templateId);
            if (template == null) {
                return null;
            }
            return new ShopProductFreightTemplateRules.TemplateView(template.getSupplierId(), template.getStatus());
        });
    }

    /** 非套餐清空组成；套餐草稿允许暂时没默认 SKU。 */
    private void saveBundleItems(ShopProduct product, ShopProductSku defaultSku,
                                 List<ShopProductBundleItemParam> bundleItems) {
        if (!"BUNDLE".equalsIgnoreCase(product.getProductForm())) {
            shopProductBundleService.replace(product.getId(), Collections.emptyList());
            return;
        }
        if (defaultSku == null) {
            if ("DRAFT".equalsIgnoreCase(product.getStatus())) {
                return;
            }
            throw new CommonException("套餐商品必须配置默认规格");
        }
        if (ObjectUtil.isEmpty(bundleItems)) {
            throw new CommonException("套餐商品必须至少配置一个组成商品");
        }
        for (ShopProductBundleItemParam item : bundleItems) {
            if (item.getBundleSkuId() == null) {
                item.setBundleSkuId(defaultSku.getId());
            }
        }
        shopProductBundleService.replace(product.getId(), bundleItems);
    }

    /**
     * 按分佣场景校验启用字段、清零未启用场景，并合计 sku.stock。
     * 首购/标准/复购可叠加：开了体验要首购库存+标准库存；没体验要标准库存；复购另加复购库存。
     */
    private void applySceneStockAndPrice(ShopProductSku sku, ShopProduct product) {
        boolean first = ShopProductPurchaseSceneHelper.isFirstExperienceEnabled(product);
        boolean repurchase = "Y".equalsIgnoreCase(product.getParticipateCommission())
                && product.getRepurchaseAllocRuleId() != null;
        int total = 0;

        if (first) {
            requireSceneStock(sku.getFirstStock(), "首购库存");
            requireScenePrice(sku.getFirstPrice(), "首购价格");
            requireSceneStock(sku.getStandardStock(), "标准库存");
            total += sku.getFirstStock() + sku.getStandardStock();
            sku.setStandardPrice(null);
        } else {
            // 关闭首购体验后：若标准价/库存未填，承接原首购字段，避免库存被清成 0、下单报库存不足
            if ((sku.getStandardStock() == null || sku.getStandardStock() <= 0)
                    && sku.getFirstStock() != null && sku.getFirstStock() > 0) {
                sku.setStandardStock(sku.getFirstStock());
            }
            if (sku.getStandardPrice() == null && sku.getFirstPrice() != null) {
                sku.setStandardPrice(sku.getFirstPrice());
            }
            requireSceneStock(sku.getStandardStock(), "标准库存");
            requireScenePrice(sku.getStandardPrice(), "标准价格");
            total += sku.getStandardStock();
            sku.setFirstStock(0);
            sku.setFirstPrice(null);
        }

        if (repurchase) {
            requireSceneStock(sku.getRepurchaseStock(), "复购库存");
            requireScenePrice(sku.getRepurchasePrice(), "复购价格");
            total += sku.getRepurchaseStock();
        } else {
            sku.setRepurchaseStock(0);
            sku.setRepurchasePrice(null);
        }

        sku.setStock(total);
    }

    private void requireSceneStock(Integer stock, String label) {
        if (stock == null || stock < 0) {
            throw new CommonException("{}不能为空且不能小于0", label);
        }
    }

    private void requireScenePrice(BigDecimal price, String label) {
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new CommonException("{}不能为空且不能小于0", label);
        }
    }

    /** 从默认 SKU 同步商品展示价；库存已由 saveSkuList 合计写入 product.stock */
    private void syncProductFromDefaultSku(ShopProduct shopProduct, ShopProductSku defaultSku) {
        if (defaultSku == null) {
            return;
        }
        shopProduct.setDefaultSkuId(defaultSku.getId());
        shopProduct.setFirstPrice(defaultSku.getFirstPrice());
        shopProduct.setRepurchasePrice(defaultSku.getRepurchasePrice());
        shopProduct.setStandardPrice(defaultSku.getStandardPrice());
        shopProduct.setCostPrice(defaultSku.getCostPrice());
        shopProduct.setWeight(defaultSku.getWeight());
        shopProduct.setVolume(defaultSku.getVolume());
        if (defaultSku.getBaseBarrelQty() != null && defaultSku.getBaseBarrelQty().compareTo(BigDecimal.ZERO) > 0) {
            shopProduct.setBarrelsPerItem(defaultSku.getBaseBarrelQty().setScale(0, RoundingMode.CEILING).intValue());
        }
    }

    /** 上下架写审计；其它状态码也会落到 OFF_SHELF 文案，调用方需保证只传 ON/OFF。 */
    @Override
    public void updateStatus(Long id, String status) {
        ShopProduct product = this.queryEntity(id);
        String before = product.getStatus();
        this.lambdaUpdate().eq(ShopProduct::getId, id).set(ShopProduct::getStatus, status).update();
        shopProductAuditLogService.appendLog(id, "ON".equals(status) ? "ON_SHELF" : "OFF_SHELF",
                "ON".equals(status) ? "商品上架" : "商品下架", before, status, null);
    }

    /**
     * 供应商商品审核通过：补齐分佣/首单/红包后同步分配规则，再按 shelfOn 上架或留仓库。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void supplierAuditPass(ShopProductSupplierAuditParam param) {
        ShopProduct product = this.queryEntity(param.getId());
        if (!"AUDIT_PENDING".equals(product.getStatus())) {
            throw new CommonException("仅待审核商品可通过审核");
        }
        if (!"SUPPLIER".equals(product.getAddSource())) {
            throw new CommonException("仅供应商提交的商品可审核");
        }

        boolean participateCommission = "Y".equalsIgnoreCase(
                StrUtil.blankToDefault(param.getParticipateCommission(), product.getParticipateCommission()));
        product.setPurchaseEligibility(StrUtil.blankToDefault(param.getPurchaseEligibility(), "ALL"));
        if (StrUtil.isNotBlank(param.getParticipateCommission())) {
            product.setParticipateCommission(
                    "Y".equalsIgnoreCase(param.getParticipateCommission()) ? "Y" : "N");
        }
        if (param.getBarrelsPerItem() != null) {
            product.setBarrelsPerItem(Math.max(param.getBarrelsPerItem(), 1));
        }
        if (param.getBoxesPerItem() != null) {
            product.setBoxesPerItem(Math.max(param.getBoxesPerItem(), 1));
        }
        if (StrUtil.isNotBlank(param.getFirstExperienceEnabled())) {
            product.setFirstExperienceEnabled(
                    "Y".equalsIgnoreCase(param.getFirstExperienceEnabled()) ? "Y" : "N");
        }
        if (param.getFirstExperienceTimes() != null) {
            product.setFirstExperienceTimes(Math.max(param.getFirstExperienceTimes(), 1));
        }
        boolean firstExperience = "Y".equalsIgnoreCase(product.getFirstExperienceEnabled());
        if (param.getFirstPayMethods() != null) {
            product.setFirstPayMethods(param.getFirstPayMethods());
        }
        if (firstExperience) {
            product.setFirstCashPayRatio(param.getFirstCashPayRatio());
            product.setLotteryAccountProvider(param.getLotteryAccountProvider());
            product.setLotteryAccountLeader(param.getLotteryAccountLeader());
            product.setLotteryAccountMember(param.getLotteryAccountMember());
        } else {
            product.setFirstCashPayRatio(null);
            product.setLotteryAccountProvider(null);
            product.setLotteryAccountLeader(null);
            product.setLotteryAccountMember(null);
        }
        participateCommission = "Y".equalsIgnoreCase(product.getParticipateCommission());
        if (!participateCommission) {
            // 不参与分佣：清除所有分配规则和红包相关字段
            product.setFirstAllocRuleId(null);
            product.setRepurchaseAllocRuleId(null);
            product.setDefaultAllocRuleId(null);
            product.setFirstOrderRedPacket("N");
            product.setSignTimes(0);
            product.setBalanceRatio(null);
            product.setVoucherRatio(null);
        } else {
            if (firstExperience) {
                if (param.getFirstAllocRuleId() == null) {
                    throw new CommonException("首单体验商品请选择首单分配原则");
                }
                product.setFirstAllocRuleId(param.getFirstAllocRuleId());
                // 复购与首单体验独立：未选复购规则则清空
                product.setRepurchaseAllocRuleId(
                        param.getRepurchaseAllocRuleId() != null ? param.getRepurchaseAllocRuleId() : null);
                product.setDefaultAllocRuleId(null);
                product.setFirstOrderRedPacket(StrUtil.blankToDefault(param.getFirstOrderRedPacket(), "Y"));
                if (param.getVoucherRatio() != null) {
                    product.setVoucherRatio(param.getVoucherRatio());
                }
            } else if (param.getRepurchaseAllocRuleId() != null
                    && param.getDefaultAllocRuleId() == null) {
                // 仅复购：与 Task 3 isRepurchaseOnly 一致
                product.setRepurchaseAllocRuleId(param.getRepurchaseAllocRuleId());
                product.setFirstAllocRuleId(null);
                product.setDefaultAllocRuleId(null);
            } else {
                if (param.getDefaultAllocRuleId() == null) {
                    throw new CommonException("请选择商品分配规则");
                }
                product.setDefaultAllocRuleId(param.getDefaultAllocRuleId());
                product.setFirstAllocRuleId(null);
                product.setRepurchaseAllocRuleId(null);
            }
        }

        if (!"Y".equalsIgnoreCase(product.getFirstExperienceEnabled())) {
            product.setFirstOrderRedPacket("N");
        }
        if (StrUtil.isNotBlank(param.getAllowSubsidyDeduct())) {
            product.setAllowSubsidyDeduct("Y".equalsIgnoreCase(param.getAllowSubsidyDeduct()) ? "Y" : "N");
        }
        if (param.getMaxSubsidyDeductRatio() != null) {
            product.setMaxSubsidyDeductRatio(param.getMaxSubsidyDeductRatio());
        }
        if (!"Y".equalsIgnoreCase(product.getAllowSubsidyDeduct())) {
            product.setMaxSubsidyDeductRatio(null);
        }
        applyFirstSignRules(product, product.getFirstOrderRedPacket(), param.getFirstSignUnified(),
                product.getFirstExperienceTimes(), param.getFirstSignRules());

        shopProductAllocRuleSyncService.validateAllocConfig(product);
        shopProductAllocRuleSyncService.syncFromProduct(product);

        String shelfStatus = "Y".equalsIgnoreCase(param.getShelfOn()) ? "ON" : "OFF";
        product.setStatus(shelfStatus);
        product.setAuditTime(new Date());
        product.setAuditUser(safeLoginUserId());
        product.setAuditRemark(null);
        applyPendingPriceStock(product);
        this.updateById(product);
        shopProductAuditLogService.appendLog(param.getId(), "AUDIT_PASS", "审核通过",
                "AUDIT_PENDING", shelfStatus, null);
    }

    /** 仅待审可驳回，原因写入 auditRemark。 */
    @Override
    public void supplierAuditReject(Long id, String rejectReason) {
        ShopProduct product = this.queryEntity(id);
        if (!"AUDIT_PENDING".equals(product.getStatus())) {
            throw new CommonException("仅待审核商品可驳回");
        }
        this.lambdaUpdate().eq(ShopProduct::getId, id)
                .set(ShopProduct::getStatus, "AUDIT_REJECTED")
                .set(ShopProduct::getAuditRemark, rejectReason)
                .set(ShopProduct::getAuditTime, new Date())
                .set(ShopProduct::getAuditUser, safeLoginUserId())
                .update();
        shopProductAuditLogService.appendLog(id, "AUDIT_REJECT", "审核驳回",
                "AUDIT_PENDING", "AUDIT_REJECTED", rejectReason);
    }

    /**
     * 供应商门户新增：强制 DRAFT、清掉分配规则，分佣等总部审核时再填。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public ShopProduct supplierPortalAdd(ShopProductAddParam shopProductAddParam, Long supplierId) {
        rewriteIncomingImages(shopProductAddParam.getMainImage(), shopProductAddParam.getImageList(),
                shopProductAddParam.getSkuList(), shopProductAddParam::setMainImage);
        clearSupplierAllocRules(shopProductAddParam);
        ShopProduct shopProduct = BeanUtil.toBean(shopProductAddParam, ShopProduct.class);
        shopProduct.setDescription(HtmlSanitizeSupport.sanitize(shopProduct.getDescription()));
        ShopProductProxyPayRules.apply(shopProduct);
        ShopProductStagePayRules.apply(shopProduct);
        ShopProductAfterSaleRules.apply(shopProduct);
        shopProduct.setRequirePurchasedProductId(null);
        shopProduct.setExcludeIfPurchasedProductId(null);
        shopProduct.setMinBuyQty(null);
        shopProduct.setMaxBuyQty(null);
        ShopProductBuyGateRules.apply(shopProduct);
        ShopProductQtyRules.apply(shopProduct);
        ShopProductGiftPackageRules.apply(shopProduct);
        clearLegacyBenefitColumns(shopProduct);
        syncMainImageFromList(shopProduct, shopProductAddParam.getImageList());
        shopProduct.setSupplierId(supplierId);
        shopProduct.setAddSource("SUPPLIER");
        applyFreightTemplate(shopProduct, null, null);
        shopProduct.setStatus("DRAFT");
        if (StrUtil.isBlank(shopProduct.getProductType())) {
            shopProduct.setProductType("NON_WATER");
        }
        if (StrUtil.isBlank(shopProduct.getNeedLogistics())) {
            shopProduct.setNeedLogistics("Y");
        }
        this.save(shopProduct);
        shopProductSpecService.replaceByProductId(shopProduct.getId(), shopProductAddParam.getSpecGroupList());
        ShopProductSku defaultSku = saveSkuList(shopProductAddParam.getSkuList(), shopProduct);
        if (defaultSku != null) {
            syncProductFromDefaultSku(shopProduct, defaultSku);
            this.updateById(shopProduct);
        }
        saveParamList(shopProductAddParam.getParamList(), shopProduct.getId());
        shopProductImageService.replaceByProductId(shopProduct.getId(), shopProductAddParam.getImageList());
        return shopProduct;
    }

    /** 供应商不能自己配分佣，编辑时也清掉，防止绕过审核。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void supplierPortalEdit(ShopProductEditParam shopProductEditParam, Long supplierId) {
        ShopProduct existing = this.queryEntity(shopProductEditParam.getId());
        if (!Objects.equals(supplierId, existing.getSupplierId())) {
            throw new CommonException("无权编辑该商品");
        }
        Long previousFreightTemplateId = existing.getFreightTemplateId();
        Long previousSupplierId = existing.getSupplierId();
        rewriteIncomingImages(shopProductEditParam.getMainImage(), shopProductEditParam.getImageList(),
                shopProductEditParam.getSkuList(), shopProductEditParam::setMainImage);
        boolean holdPriceStock = SupplierProductPriceHold.shouldHold(existing.getStatus(), existing.getPendingPriceStock());
        String livePriceSnapshot = SupplierProductPriceHold.capture(listProductSkus(existing.getId()), existing);
        clearSupplierAllocRules(shopProductEditParam);
        ShopProduct shopProduct = existing;
        Long keepRequire = existing.getRequirePurchasedProductId();
        Long keepExclude = existing.getExcludeIfPurchasedProductId();
        Integer keepMin = existing.getMinBuyQty();
        Integer keepMax = existing.getMaxBuyQty();
        Long existingPerfRuleId = existing.getPerfRuleId();
        String existingPerfRuleEnabled = existing.getPerfRuleEnabled();
        String existingIsGiftPackage = existing.getIsGiftPackage();
        String existingProxyPayRoles = existing.getProxyPayRoles();
        String existingProxyPayMethods = existing.getProxyPayMethods();
        String existingAllowSelfPay = existing.getAllowSelfPay();
        String existingAllowStagePay = existing.getAllowStagePay();
        Integer existingStage1Ratio = existing.getStage1Ratio();
        String existingStage1PayMethods = existing.getStage1PayMethods();
        Integer existingStage2Ratio = existing.getStage2Ratio();
        String existingStage2PayMethods = existing.getStage2PayMethods();
        String existingPreDeductAccounts = existing.getPreDeductAccounts();
        BeanUtil.copyProperties(shopProductEditParam, shopProduct);
        shopProduct.setDescription(HtmlSanitizeSupport.sanitize(shopProduct.getDescription()));
        shopProduct.setIsGiftPackage(ShopProductGiftPackageRules.keepIfBlank(
                shopProductEditParam.getIsGiftPackage(), existingIsGiftPackage));
        ShopProductProxyPayRules.keepRolesWhenAbsent(
                shopProduct, shopProductEditParam.getProxyPayRoles(), existingProxyPayRoles);
        ShopProductProxyPayRules.keepMethodsWhenAbsent(
                shopProduct, shopProductEditParam.getProxyPayMethods(), existingProxyPayMethods);
        ShopProductProxyPayRules.keepSelfPayWhenAbsent(
                shopProduct, shopProductEditParam.getAllowSelfPay(), existingAllowSelfPay);
        if (shopProductEditParam.getAllowStagePay() == null) {
            shopProduct.setAllowStagePay(existingAllowStagePay);
            shopProduct.setStage1Ratio(existingStage1Ratio);
            shopProduct.setStage1PayMethods(existingStage1PayMethods);
            shopProduct.setStage2Ratio(existingStage2Ratio);
            shopProduct.setStage2PayMethods(existingStage2PayMethods);
        }
        if (shopProductEditParam.getPreDeductAccounts() == null) {
            shopProduct.setPreDeductAccounts(existingPreDeductAccounts);
        }
        ShopProductProxyPayRules.apply(shopProduct);
        ShopProductStagePayRules.apply(shopProduct);
        ShopProductAfterSaleRules.apply(shopProduct);
        shopProduct.setRequirePurchasedProductId(keepRequire);
        shopProduct.setExcludeIfPurchasedProductId(keepExclude);
        shopProduct.setMinBuyQty(keepMin);
        shopProduct.setMaxBuyQty(keepMax);
        ShopProductBuyGateRules.apply(shopProduct);
        ShopProductQtyRules.apply(shopProduct);
        ShopProductGiftPackageRules.apply(shopProduct);
        shopProduct.setPerfRuleId(existingPerfRuleId);
        shopProduct.setPerfRuleEnabled(existingPerfRuleEnabled);
        clearLegacyBenefitColumns(shopProduct);
        syncMainImageFromList(shopProduct, shopProductEditParam.getImageList());
        shopProduct.setSupplierId(supplierId);
        shopProduct.setAddSource("SUPPLIER");
        applyFreightTemplate(shopProduct, previousFreightTemplateId, previousSupplierId);
        this.updateById(shopProduct);
        shopProductSpecService.replaceByProductId(shopProductEditParam.getId(), shopProductEditParam.getSpecGroupList());
        ShopProductSku defaultSku = saveSkuList(shopProductEditParam.getSkuList(), shopProduct);
        syncProductFromDefaultSku(shopProduct, defaultSku);
        if (holdPriceStock) {
            List<ShopProductSku> savedSkus = listProductSkus(shopProduct.getId());
            shopProduct.setPendingPriceStock(SupplierProductPriceHold.capture(savedSkus, shopProduct));
            SupplierProductPriceHold.restore(savedSkus, shopProduct, livePriceSnapshot);
            for (ShopProductSku sku : savedSkus) {
                writeSkuPriceStock(sku);
            }
        }
        this.updateById(shopProduct);
        shopProductParamService.lambdaUpdate().eq(ShopProductParam::getProductId, shopProductEditParam.getId()).remove();
        saveParamList(shopProductEditParam.getParamList(), shopProductEditParam.getId());
        shopProductImageService.replaceByProductId(shopProductEditParam.getId(), shopProductEditParam.getImageList());
    }

    /** 供应商提交的商品不允许自带分配规则。 */
    private void clearSupplierAllocRules(ShopProductAddParam param) {
        param.setFirstAllocRuleId(null);
        param.setRepurchaseAllocRuleId(null);
        param.setDefaultAllocRuleId(null);
    }

    private void clearSupplierAllocRules(ShopProductEditParam param) {
        param.setFirstAllocRuleId(null);
        param.setRepurchaseAllocRuleId(null);
        param.setDefaultAllocRuleId(null);
    }

    /** 未登录或 token 失效时操作人记空，不把审核卡死。 */
    private String safeLoginUserId() {
        try {
            return StpUtil.getLoginIdAsString();
        } catch (Exception e) {
            return null;
        }
    }

    /** 上架中先下架再软删，避免回收站恢复后仍是上架态误售。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ShopProductIdParam> shopProductIdParamList) {
        // 校验数据范围
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if(loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            throw new CommonException("您没有权限删除商品维护");
        }
        List<Long> productIdList = CollStreamUtil.toList(shopProductIdParamList, ShopProductIdParam::getId);
        if (ObjectUtil.isEmpty(productIdList)) {
            return;
        }
        for (Long productId : productIdList) {
            ShopProduct product = this.queryEntity(productId);
            String beforeStatus = product.getStatus();
            // 上架中先下架再进回收站，避免回收站恢复后仍为上架态误售
            if ("ON".equals(beforeStatus)) {
                product.setStatus("OFF");
                this.updateById(product);
            }
            shopProductAuditLogService.appendLog(productId, "DELETE", "移入回收站",
                    beforeStatus, "DELETED", null);
        }
        // TableLogic：必须用 removeByIds 才能正确写入 delete_flag=DELETED
        this.removeByIds(productIdList);
    }

    @Override
    public ShopProduct detail(ShopProductIdParam shopProductIdParam) {
        ShopProduct product = this.queryEntity(shopProductIdParam.getId());
        // 填充SKU列表
        List<ShopProductSku> skuList = shopProductSkuService.lambdaQuery()
                .eq(ShopProductSku::getProductId, product.getId())
                .orderByAsc(ShopProductSku::getSortCode)
                .list();
        product.setSkuList(skuList);
        product.setBundleItems(shopProductBundleService.lambdaQuery()
                .eq(vip.ql.shop.modular.productbundle.entity.ShopProductBundleItem::getBundleProductId, product.getId())
                .orderByAsc(vip.ql.shop.modular.productbundle.entity.ShopProductBundleItem::getSortCode)
                .list());
        // 填充参数列表
        List<ShopProductParam> paramList = shopProductParamService.lambdaQuery()
                .eq(ShopProductParam::getProductId, product.getId())
                .orderByAsc(ShopProductParam::getSortCode)
                .list();
        product.setParamList(paramList);
        fillEnhanceInfo(product);
        enrichProductMainImage(product, skuList);
        product.setFirstSignRules(shopProductFirstSignRuleService.listByProductId(product.getId()));
        product.setDescription(HtmlSanitizeSupport.sanitize(product.getDescription()));
        fillBuyGateNames(product);
        fillProductTagIds(product);
        fillSupplierName(Collections.singletonList(product));
        rewriteProductImages(product);
        return product;
    }

    private void fillProductTagIds(ShopProduct product) {
        if (product == null || product.getId() == null) {
            return;
        }
        List<ShopProductTagRel> rels = shopProductTagRelMapper.selectList(new LambdaQueryWrapper<ShopProductTagRel>()
                .eq(ShopProductTagRel::getProductId, product.getId()));
        if (CollUtil.isEmpty(rels)) {
            product.setTagIds(List.of());
            return;
        }
        product.setTagIds(rels.stream().map(ShopProductTagRel::getTagId).collect(Collectors.toList()));
    }

    private void replaceProductTags(Long productId, List<Long> tagIds) {
        shopProductTagRelMapper.physicalDeleteByProductId(productId);
        if (CollUtil.isEmpty(tagIds)) {
            return;
        }
        for (Long tagId : tagIds) {
            if (tagId == null) {
                continue;
            }
            ShopProductTagRel rel = new ShopProductTagRel();
            rel.setId(IdWorker.getId());
            rel.setProductId(productId);
            rel.setTagId(tagId);
            shopProductTagRelMapper.insert(rel);
        }
    }

    private void enrichProductMainImage(ShopProduct product, List<ShopProductSku> skuList) {
        enrichDisplayMainImage(Collections.singletonList(product));
        if (StrUtil.isBlank(product.getMainImage())) {
            product.setMainImage(ShopProductImageHelper.pickSkuMainImage(product, skuList));
        }
    }

    /**
     * 写首单红包档位：体验/分佣关掉就清档；档位抽奖账户空则抄商品级默认。
     */
    private void applyFirstSignRules(ShopProduct product, String firstOrderRedPacket, String unified,
                                     Integer times, List<ShopProductFirstSignRule> rows) {
        product.setFirstSignUnified(StrUtil.blankToDefault(unified, "Y"));
        String effectiveRed = ShopProductFirstSignRuleSupport.resolveFirstOrderRedPacket(
                product.getFirstExperienceEnabled(), product.getParticipateCommission(), firstOrderRedPacket);
        boolean redPacketOn = "Y".equalsIgnoreCase(effectiveRed)
                || (StrUtil.isBlank(effectiveRed)
                && "Y".equalsIgnoreCase(product.getFirstOrderRedPacket()));
        try {
            FirstPayMethodsSupport.validateForSave(product.getFirstPayMethods());
            FirstPayMethodsSupport.validateCashPayRatioForSave(
                    "Y".equalsIgnoreCase(product.getFirstExperienceEnabled()), product.getFirstCashPayRatio());
            if (redPacketOn && ObjectUtil.isNotEmpty(rows)) {
                for (ShopProductFirstSignRule row : rows) {
                    FirstLotteryAccountValidator.validate(true,
                            StrUtil.blankToDefault(row.getLotteryAccountProvider(), product.getLotteryAccountProvider()),
                            StrUtil.blankToDefault(row.getLotteryAccountLeader(), product.getLotteryAccountLeader()),
                            StrUtil.blankToDefault(row.getLotteryAccountMember(), product.getLotteryAccountMember()));
                }
            } else {
                FirstLotteryAccountValidator.validate(redPacketOn,
                        product.getLotteryAccountProvider(),
                        product.getLotteryAccountLeader(),
                        product.getLotteryAccountMember());
            }
        } catch (IllegalArgumentException e) {
            throw new CommonException(e.getMessage());
        }
        if (ShopProductFirstSignRuleSupport.shouldClearFirstSignSlots(
                product.getFirstExperienceEnabled(), product.getParticipateCommission(), firstOrderRedPacket)) {
            product.setFirstOrderRedPacket("N");
            shopProductFirstSignRuleService.clearByProductId(product.getId());
            return;
        }
        if ("Y".equals(effectiveRed)) {
            product.setFirstOrderRedPacket("Y");
        } else if (StrUtil.isBlank(effectiveRed)) {
            // 开关没传：已关红包或没档位行就不动，避免误清
            if (!"Y".equalsIgnoreCase(product.getFirstOrderRedPacket())) {
                return;
            }
            if (ObjectUtil.isEmpty(rows)) {
                return;
            }
        }
        int experienceTimes = times == null ? 1 : Math.max(times, 1);
        if (ObjectUtil.isNotEmpty(rows)) {
            for (ShopProductFirstSignRule row : rows) {
                if (row == null) {
                    continue;
                }
                if (StrUtil.isBlank(row.getLotteryAccountProvider())) {
                    row.setLotteryAccountProvider(product.getLotteryAccountProvider());
                }
                if (StrUtil.isBlank(row.getLotteryAccountLeader())) {
                    row.setLotteryAccountLeader(product.getLotteryAccountLeader());
                }
                if (StrUtil.isBlank(row.getLotteryAccountMember())) {
                    row.setLotteryAccountMember(product.getLotteryAccountMember());
                }
            }
        }
        shopProductFirstSignRuleService.replaceRules(product.getId(), product.getFirstSignUnified(),
                experienceTimes, rows);
        List<ShopProductFirstSignRule> saved = shopProductFirstSignRuleService.listByProductId(product.getId());
        if (ObjectUtil.isNotEmpty(saved)) {
            // 商品表散字段仍给订单/C 端回落：取第一档签到次数和补贴比例
            ShopProductFirstSignRule first = saved.get(0);
            product.setSignTimes(first.getSignTimes());
            product.setBalanceRatio(first.getSubsidyRatio());
            if (first.getVoucherRatio() != null) {
                product.setVoucherRatio(first.getVoucherRatio());
            }
            product.setLotteryAccountProvider(first.getLotteryAccountProvider());
            product.setLotteryAccountLeader(first.getLotteryAccountLeader());
            product.setLotteryAccountMember(first.getLotteryAccountMember());
        }
    }

    /** 详情回填多图和规格组。 */
    private void fillEnhanceInfo(ShopProduct product) {
        product.setImageList(shopProductImageService.listByProductId(product.getId()));
        product.setSpecGroupList(shopProductSpecService.listGroupByProductId(product.getId()));
    }

    private List<ShopProductSku> listProductSkus(Long productId) {
        return shopProductSkuService.lambdaQuery()
                .eq(ShopProductSku::getProductId, productId)
                .list();
    }

    /** 价格和库存允许写成 null，避免未审核的新价格留在在售规格上。 */
    private void writeSkuPriceStock(ShopProductSku sku) {
        if (sku == null || sku.getId() == null) {
            return;
        }
        shopProductSkuService.lambdaUpdate()
                .eq(ShopProductSku::getId, sku.getId())
                .set(ShopProductSku::getFirstPrice, sku.getFirstPrice())
                .set(ShopProductSku::getRepurchasePrice, sku.getRepurchasePrice())
                .set(ShopProductSku::getStandardPrice, sku.getStandardPrice())
                .set(ShopProductSku::getCostPrice, sku.getCostPrice())
                .set(ShopProductSku::getStock, sku.getStock())
                .set(ShopProductSku::getFirstStock, sku.getFirstStock())
                .set(ShopProductSku::getRepurchaseStock, sku.getRepurchaseStock())
                .set(ShopProductSku::getStandardStock, sku.getStandardStock())
                .update();
    }

    private void applyPendingPriceStock(ShopProduct product) {
        if (product == null || StrUtil.isBlank(product.getPendingPriceStock())) {
            return;
        }
        List<ShopProductSku> skus = listProductSkus(product.getId());
        SupplierProductPriceHold.restore(skus, product, product.getPendingPriceStock());
        for (ShopProductSku sku : skus) {
            writeSkuPriceStock(sku);
        }
        product.setPendingPriceStock(null);
    }

    private String fileUrl() {
        return commonProperties == null ? null : commonProperties.getFileUrl();
    }

    private void rewriteIncomingImages(String mainImage, List<ShopProductImageParam> imageList,
                                       List<ShopProductSkuAddParam> skuList,
                                       java.util.function.Consumer<String> mainImageSetter) {
        String base = fileUrl();
        if (mainImageSetter != null) {
            mainImageSetter.accept(FileAccessUrlSupport.toFileUrl(mainImage, base));
        }
        if (imageList != null) {
            for (ShopProductImageParam image : imageList) {
                if (image != null) {
                    image.setImageUrl(FileAccessUrlSupport.toFileUrl(image.getImageUrl(), base));
                }
            }
        }
        if (skuList != null) {
            for (ShopProductSkuAddParam sku : skuList) {
                if (sku != null) {
                    sku.setMainImage(FileAccessUrlSupport.toFileUrl(sku.getMainImage(), base));
                }
            }
        }
    }

    private void rewriteProductImages(List<ShopProduct> products) {
        if (ObjectUtil.isEmpty(products)) {
            return;
        }
        for (ShopProduct product : products) {
            rewriteProductImages(product);
        }
    }

    private void rewriteProductImages(ShopProduct product) {
        if (product == null) {
            return;
        }
        String base = fileUrl();
        product.setMainImage(FileAccessUrlSupport.toFileUrl(product.getMainImage(), base));
        if (product.getImageList() != null) {
            for (ShopProductImage image : product.getImageList()) {
                if (image != null) {
                    image.setImageUrl(FileAccessUrlSupport.toFileUrl(image.getImageUrl(), base));
                }
            }
        }
        if (product.getSkuList() != null) {
            for (ShopProductSku sku : product.getSkuList()) {
                if (sku != null) {
                    sku.setMainImage(FileAccessUrlSupport.toFileUrl(sku.getMainImage(), base));
                }
            }
        }
        if (product.getMainImages() != null) {
            product.setMainImages(product.getMainImages().stream()
                    .map(url -> FileAccessUrlSupport.toFileUrl(url, base))
                    .collect(Collectors.toList()));
        }
    }

    /** 从多图列表同步主图；空列表不覆盖已有主图。 */
    private void syncMainImageFromList(ShopProduct shopProduct, List<ShopProductImageParam> imageList) {
        validateMainImageLimit(imageList);
        if (ObjectUtil.isEmpty(imageList)) {
            return;
        }
        String mainImage = shopProductImageService.resolveMainImage(imageList);
        if (StrUtil.isNotBlank(mainImage)) {
            shopProduct.setMainImage(mainImage);
        }
    }

    /** 主图最多 9 张（空 URL 不计数）。 */
    private void validateMainImageLimit(List<ShopProductImageParam> imageList) {
        if (ObjectUtil.isEmpty(imageList)) {
            return;
        }
        long count = imageList.stream()
                .filter(p -> p != null && StrUtil.isNotBlank(p.getImageUrl()))
                .count();
        if (count > 9) {
            throw new CommonException("商品主图最多上传9张");
        }
    }

    @Override
    public ShopProduct queryEntity(Serializable id) {
        ShopProduct shopProduct = this.getById(id);
        if(ObjectUtil.isEmpty(shopProduct)) {
            throw new CommonException("商品维护不存在，id值为：{}", id);
        }
        return shopProduct;
    }

    @Override
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ShopProductEditParam> dataList = CollectionUtil.newArrayList();
         String fileName = "商品维护导入模板_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ShopProductEditParam.class).sheet("商品维护").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 商品维护导入模板下载失败：", e);
         CommonResponseUtil.renderError(response, "商品维护导入模板下载失败");
       } finally {
         FileUtil.del(tempFile);
       }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public JSONObject importData(MultipartFile file) {
        try {
            int successCount = 0;
            int errorCount = 0;
            JSONArray errorDetail = JSONUtil.createArray();
            // 创建临时文件
            File tempFile = FileUtil.writeBytes(file.getBytes(), FileUtil.file(FileUtil.getTmpDir() +
                    FileUtil.FILE_SEPARATOR + "shopProductImportTemplate.xlsx"));
            // 读取excel
            List<ShopProductEditParam> shopProductEditParamList =  EasyExcel.read(tempFile).head(ShopProductEditParam.class).sheet()
                    .headRowNumber(1).doReadSync();
            List<ShopProduct> allDataList = this.list();
            for (int i = 0; i < shopProductEditParamList.size(); i++) {
                JSONObject jsonObject = this.doImport(allDataList, shopProductEditParamList.get(i), i);
                if(jsonObject.getBool("success")) {
                    successCount += 1;
                } else {
                    errorCount += 1;
                    errorDetail.add(jsonObject);
                }
            }
            return JSONUtil.createObj()
                    .set("totalCount", shopProductEditParamList.size())
                    .set("successCount", successCount)
                    .set("errorCount", errorCount)
                    .set("errorDetail", errorDetail);
        } catch (Exception e) {
            log.error(">>> 商品维护导入失败：", e);
            throw new CommonException("商品维护导入失败");
        }
    }

    /** Excel 无 id 当新增并强制下架；有 id 但库里没有也当新增。业绩规则导入不覆盖。 */
    public JSONObject doImport(List<ShopProduct> allDataList, ShopProductEditParam shopProductEditParam, int i) {
        Long id = shopProductEditParam.getId();
        if (ObjectUtil.isEmpty(shopProductEditParam.getProductName())) {
            return JSONUtil.createObj().set("index", i + 1).set("success", false).set("msg", "商品名称不能为空");
        }
        try {
            boolean isAdd = ObjectUtil.isEmpty(id);
            ShopProduct shopProduct;
            if (isAdd) {
                shopProduct = new ShopProduct();
                shopProduct.setStatus("OFF");
                if (StrUtil.isBlank(shopProductEditParam.getProductCode())) {
                    shopProductEditParam.setProductCode("IMP" + System.currentTimeMillis() + i);
                }
            } else {
                int index = CollStreamUtil.toList(allDataList, ShopProduct::getId).indexOf(id);
                if (index == -1) {
                    shopProduct = new ShopProduct();
                    isAdd = true;
                } else {
                    shopProduct = allDataList.get(index);
                }
            }
            Long existingPerfRuleId = isAdd ? null : shopProduct.getPerfRuleId();
            String existingPerfRuleEnabled = isAdd ? null : shopProduct.getPerfRuleEnabled();
            String existingIsGiftPackage = isAdd ? null : shopProduct.getIsGiftPackage();
            String existingProxyPayRoles = isAdd ? null : shopProduct.getProxyPayRoles();
            String existingProxyPayMethods = isAdd ? null : shopProduct.getProxyPayMethods();
            String existingAllowSelfPay = isAdd ? null : shopProduct.getAllowSelfPay();
            BeanUtil.copyProperties(shopProductEditParam, shopProduct, "id");
            if (!isAdd) {
                shopProduct.setIsGiftPackage(ShopProductGiftPackageRules.keepIfBlank(
                        shopProductEditParam.getIsGiftPackage(), existingIsGiftPackage));
                ShopProductProxyPayRules.keepRolesWhenAbsent(
                        shopProduct, shopProductEditParam.getProxyPayRoles(), existingProxyPayRoles);
                ShopProductProxyPayRules.keepMethodsWhenAbsent(
                        shopProduct, shopProductEditParam.getProxyPayMethods(), existingProxyPayMethods);
                ShopProductProxyPayRules.keepSelfPayWhenAbsent(
                        shopProduct, shopProductEditParam.getAllowSelfPay(), existingAllowSelfPay);
            }
            ShopProductProxyPayRules.apply(shopProduct);
        ShopProductStagePayRules.apply(shopProduct);
            ShopProductAfterSaleRules.apply(shopProduct);
            ShopProductBuyGateRules.apply(shopProduct);
            ShopProductQtyRules.apply(shopProduct);
            ShopProductGiftPackageRules.apply(shopProduct);
            if (!isAdd) {
                shopProduct.setPerfRuleId(existingPerfRuleId);
                shopProduct.setPerfRuleEnabled(existingPerfRuleEnabled);
            }
            clearLegacyBenefitColumns(shopProduct);
            if (isAdd) {
                this.save(shopProduct);
                allDataList.add(shopProduct);
            } else {
                this.updateById(shopProduct);
            }
            return JSONUtil.createObj().set("success", true);
        } catch (Exception e) {
            log.error(">>> 数据导入异常：", e);
            return JSONUtil.createObj().set("success", false).set("index", i + 1).set("msg", "数据导入异常");
        }
    }

    @Override
    public void exportData(List<ShopProductIdParam> shopProductIdParamList, HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ShopProduct> entityList;
         if(ObjectUtil.isNotEmpty(shopProductIdParamList)) {
            List<Serializable> idList = CollStreamUtil.toList(shopProductIdParamList, ShopProductIdParam::getId);
            entityList = this.listByIds(idList);
         } else {
            entityList = this.list();
         }
         List<ShopProductExportRow> dataList = buildExportRows(entityList);
         String fileName = "商品维护_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ShopProductExportRow.class).sheet("商品维护").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 商品维护导出失败：", e);
         CommonResponseUtil.renderError(response, "商品维护导出失败");
       } finally {
         FileUtil.del(tempFile);
       }
    }

    /** 按当前列表筛选导出，最多 5000 条，避免一次性把库拖爆。 */
    @Override
    public void exportByFilter(ShopProductPageParam shopProductPageParam, HttpServletResponse response) throws IOException {
        QueryWrapper<ShopProduct> queryWrapper = buildPageQueryWrapper(shopProductPageParam);
        queryWrapper.last("LIMIT 5000");
        List<ShopProduct> products;
        if ("DELETED".equals(shopProductPageParam.getQuickTab())) {
            products = baseMapper.selectPageIncludeDeleted(new Page<>(1, 5000), queryWrapper).getRecords();
        } else {
            products = this.list(queryWrapper);
        }
        List<ShopProductExportRow> dataList = buildExportRows(products);
        File tempFile = null;
        try {
            String fileName = "商品维护_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
            tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
            EasyExcel.write(tempFile.getPath(), ShopProductExportRow.class).sheet("商品维护").doWrite(dataList);
            CommonDownloadUtil.download(tempFile, response);
        } catch (Exception e) {
            log.error(">>> 商品维护按筛选导出失败：", e);
            CommonResponseUtil.renderError(response, "商品维护导出失败");
        } finally {
            FileUtil.del(tempFile);
        }
    }

    /** 导出用：实体转 ExportRow，批量补分类/品牌/供应商名称并转换状态标签。 */
    private List<ShopProductExportRow> buildExportRows(List<ShopProduct> products) {
        if (CollUtil.isEmpty(products)) {
            return Collections.emptyList();
        }
        fillSupplierName(products);
        Map<Long, String> categoryNameMap = new HashMap<>();
        Set<Long> categoryIds = products.stream().map(ShopProduct::getCategoryId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        if (!categoryIds.isEmpty()) {
            shopProductCategoryService.listByIds(categoryIds).forEach(c -> categoryNameMap.put(c.getId(), c.getCategoryName()));
        }
        Map<Long, String> brandNameMap = new HashMap<>();
        Set<Long> brandIds = products.stream().map(ShopProduct::getBrandId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        if (!brandIds.isEmpty()) {
            shopBrandMapper.selectBatchIds(brandIds).forEach(b -> brandNameMap.put(b.getId(), b.getBrandName()));
        }
        return products.stream().map(p -> {
            ShopProductExportRow row = new ShopProductExportRow();
            row.setId(p.getId());
            row.setCategoryId(p.getCategoryId());
            row.setCategoryName(categoryNameMap.get(p.getCategoryId()));
            row.setProductName(p.getProductName());
            row.setProductCode(p.getProductCode());
            row.setSummary(p.getSummary());
            row.setBrandId(p.getBrandId());
            row.setBrandName(brandNameMap.get(p.getBrandId()));
            row.setMainImage(p.getMainImage());
            row.setVideoUrl(p.getVideoUrl());
            row.setFirstPrice(p.getFirstPrice());
            row.setRepurchasePrice(p.getRepurchasePrice());
            row.setStandardPrice(p.getStandardPrice());
            row.setCostPrice(p.getCostPrice());
            row.setWeight(p.getWeight());
            row.setVolume(p.getVolume());
            row.setMinBenefitLevel(p.getMinBenefitLevel());
            row.setMemberBenefitEnabledLabel(resolveYesNoLabel(p.getMemberBenefitEnabled()));
            row.setBannedPayMethods(p.getBannedPayMethods());
            row.setGiftPromoterQuota(p.getGiftPromoterQuota());
            row.setGiftStationQuota(p.getGiftStationQuota());
            row.setAllowProxyPayLabel(resolveYesNoLabel(p.getAllowProxyPay()));
            row.setProxyPayLotteryLabel(resolveYesNoLabel(p.getProxyPayLottery()));
            row.setStock(p.getStock());
            row.setSales(p.getSales());
            row.setFavoriteCount(p.getFavoriteCount());
            row.setProductScore(p.getProductScore());
            row.setLogisticsScore(p.getLogisticsScore());
            row.setServiceScore(p.getServiceScore());
            row.setCommentCount(p.getCommentCount());
            row.setSaleCount(p.getSaleCount());
            row.setSortCode(p.getSortCode());
            row.setIsHotLabel(resolveYesNoLabel(p.getIsHot()));
            row.setIsNewLabel(resolveYesNoLabel(p.getIsNew()));
            row.setStatusLabel(resolveProductStatusLabel(p.getStatus()));
            row.setAllowCloudStockLabel(resolveYesNoLabel(p.getAllowCloudStock()));
            row.setAllowAfterSaleLabel(resolveYesNoLabel(p.getAllowAfterSale()));
            row.setAllowCancelLabel(resolveYesNoLabel(p.getAllowCancel()));
            row.setRequirePurchasedProductId(p.getRequirePurchasedProductId());
            row.setExcludeIfPurchasedProductId(p.getExcludeIfPurchasedProductId());
            row.setMinBuyQty(p.getMinBuyQty());
            row.setMaxBuyQty(p.getMaxBuyQty());
            row.setServiceGuaranteeLabel(resolveServiceGuaranteeLabel(p.getServiceGuarantee()));
            row.setApplyStoreLabel(resolveApplyStoreLabel(p.getApplyStore()));
            row.setDeliveryModeLabel(resolveDeliveryModeLabel(p.getDeliveryMode()));
            row.setSupplierId(p.getSupplierId());
            row.setSupplierName(p.getSupplierName());
            row.setAddSourceLabel(resolveAddSourceLabel(p.getAddSource()));
            row.setDescription(p.getDescription());
            row.setDefaultSkuId(p.getDefaultSkuId());
            row.setCreateTime(p.getCreateTime());
            return row;
        }).collect(Collectors.toList());
    }

    /** 与前端字典 PRODUCT_STATUS 对齐；未知码原样输出。 */
    private String resolveProductStatusLabel(String status) {
        return switch (StrUtil.blankToDefault(status, "")) {
            case "ON" -> "上架";
            case "OFF" -> "下架";
            case "DRAFT" -> "草稿";
            case "AUDIT_PENDING" -> "待审核";
            case "AUDIT_REJECTED" -> "审核驳回";
            default -> status;
        };
    }

    /** 与前端字典 COMMON_WHETHER 对齐；空值原样输出。 */
    private String resolveYesNoLabel(String value) {
        if (StrUtil.isBlank(value)) {
            return value;
        }
        return "Y".equals(value) ? "是" : "否";
    }

    /** 与前端字典 SERVICE_GUARANTEE 对齐，CSV 逐项转换；未知码原样输出。 */
    private String resolveServiceGuaranteeLabel(String csv) {
        return translateCsv(csv, v -> switch (v) {
            case "7DAY_RETURN" -> "7天无理由退货";
            case "15DAY_EXCHANGE" -> "15天换货";
            case "GENUINE" -> "正品保证";
            case "FAST_REFUND" -> "极速退款";
            case "FREE_SHIPPING" -> "全国包邮";
            case "FAKE_ONE_LOSE_TEN" -> "假一赔十";
            default -> v;
        });
    }

    /** 与前端字典 APPLY_STORE 对齐；未知码原样输出。 */
    private String resolveApplyStoreLabel(String applyStore) {
        return switch (StrUtil.blankToDefault(applyStore, "")) {
            case "ALL" -> "全部门店";
            case "PART" -> "部分门店";
            case "PLATFORM" -> "仅平台";
            default -> applyStore;
        };
    }

    /** 与前端字典 DELIVERY_MODE 对齐，CSV 逐项转换；未知码原样输出。 */
    private String resolveDeliveryModeLabel(String csv) {
        return translateCsv(csv, v -> switch (v) {
            case "MALL" -> "商城配送";
            case "STORE_EXPRESS" -> "同城配送";
            case "SELF_PICKUP" -> "门店自提";
            case "CLOUD_STOCK" -> "云仓库存";
            default -> v;
        });
    }

    /** 与前端商品来源下拉对齐；未知码原样输出。 */
    private String resolveAddSourceLabel(String addSource) {
        return switch (StrUtil.blankToDefault(addSource, "")) {
            case "PLATFORM" -> "平台";
            case "SUPPLIER" -> "供应商";
            default -> addSource;
        };
    }

    /** CSV 逐项按映射函数转中文，逗号拼接；空值原样返回。 */
    private String translateCsv(String csv, java.util.function.UnaryOperator<String> translator) {
        if (StrUtil.isBlank(csv)) {
            return csv;
        }
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(StrUtil::isNotBlank)
                .map(translator)
                .collect(Collectors.joining(","));
    }

    /** 仅 ON/OFF 互转；草稿/待审跳过，全部失败才抛错。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public String batchUpdateStatus(ShopProductBatchStatusParam param) {
        if (!"ON".equals(param.getStatus()) && !"OFF".equals(param.getStatus())) {
            throw new CommonException("仅支持批量上架或下架");
        }
        int success = 0;
        int skip = 0;
        for (Long id : param.getIds()) {
            try {
                ShopProduct product = this.queryEntity(id);
                if (!"ON".equals(product.getStatus()) && !"OFF".equals(product.getStatus())) {
                    skip++;
                    continue;
                }
                if (param.getStatus().equals(product.getStatus())) {
                    skip++;
                    continue;
                }
                updateStatus(id, param.getStatus());
                success++;
            } catch (Exception ex) {
                skip++;
            }
        }
        if (success == 0) {
            throw new CommonException("没有可更新的商品，仅已上架/已下架状态可批量操作");
        }
        return StrUtil.format("成功{}条，跳过{}条", success, skip);
    }

    /** 分类/热销/新品按传入字段覆盖，没传的不动。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public String batchUpdateMeta(ShopProductBatchMetaParam param) {
        if (ObjectUtil.isAllEmpty(param.getCategoryId(), param.getIsHot(), param.getIsNew())) {
            throw new CommonException("请至少选择一项要批量修改的属性");
        }
        int success = 0;
        for (Long id : param.getIds()) {
            ShopProduct product = this.queryEntity(id);
            if (param.getCategoryId() != null) {
                product.setCategoryId(param.getCategoryId());
            }
            if (StrUtil.isNotBlank(param.getIsHot())) {
                product.setIsHot(param.getIsHot());
            }
            if (StrUtil.isNotBlank(param.getIsNew())) {
                product.setIsNew(param.getIsNew());
            }
            this.updateById(product);
            shopProductAuditLogService.appendLog(id, "BATCH_META", "批量更新属性",
                    product.getStatus(), product.getStatus(), null);
            success++;
        }
        return StrUtil.format("成功更新{}条", success);
    }

    /** 非待审会跳过；一条都驳不了才报错。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public String batchSupplierAuditReject(ShopProductBatchAuditRejectParam param) {
        int success = 0;
        int skip = 0;
        for (Long id : param.getIds()) {
            try {
                supplierAuditReject(id, param.getRejectReason());
                success++;
            } catch (CommonException ex) {
                skip++;
            }
        }
        if (success == 0) {
            throw new CommonException("没有可驳回的商品");
        }
        return StrUtil.format("成功驳回{}条，跳过{}条", success, skip);
    }

    /**
     * 复制商品：强制下架、销量归零、清分配规则，SKU/图片/规格另开新行。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long copyProduct(ShopProductIdParam shopProductIdParam) {
        ShopProduct source = detail(shopProductIdParam);
        ShopProductAddParam addParam = BeanUtil.copyProperties(source, ShopProductAddParam.class);
        addParam.setProductName(source.getProductName() + "-副本");
        addParam.setProductCode(buildCopyProductCode(source.getProductCode()));
        addParam.setStatus("OFF");
        addParam.setSales(0);
        addParam.setFirstAllocRuleId(null);
        addParam.setRepurchaseAllocRuleId(null);
        addParam.setDefaultAllocRuleId(null);
        if (CollectionUtil.isNotEmpty(source.getSkuList())) {
            addParam.setSkuList(source.getSkuList().stream().map(sku ->
                    BeanUtil.copyProperties(sku, ShopProductSkuAddParam.class)).collect(Collectors.toList()));
        }
        if (CollectionUtil.isNotEmpty(source.getParamList())) {
            addParam.setParamList(source.getParamList().stream().map(p ->
                    BeanUtil.copyProperties(p, ShopProductParamAddParam.class)).collect(Collectors.toList()));
        }
        if (CollectionUtil.isNotEmpty(source.getImageList())) {
            addParam.setImageList(source.getImageList().stream().map(img -> {
                ShopProductImageParam ip = new ShopProductImageParam();
                ip.setImageUrl(img.getImageUrl());
                ip.setImageType(img.getImageType());
                ip.setSortCode(img.getSortCode());
                return ip;
            }).collect(Collectors.toList()));
        }
        if (CollectionUtil.isNotEmpty(source.getSpecGroupList())) {
            addParam.setSpecGroupList(source.getSpecGroupList().stream().map(g -> {
                ShopProductSpecGroupParam gp = new ShopProductSpecGroupParam();
                gp.setSpecName(g.getSpecName());
                gp.setSortCode(g.getSortCode());
                if (CollectionUtil.isNotEmpty(g.getSpecValueList())) {
                    gp.setSpecValueList(g.getSpecValueList().stream()
                            .map(v -> v.getSpecValue())
                            .filter(StrUtil::isNotBlank)
                            .collect(Collectors.toList()));
                }
                return gp;
            }).collect(Collectors.toList()));
        }
        ShopProduct created = add(addParam);
        shopProductAuditLogService.appendLog(created.getId(), "COPY", "复制商品",
                null, created.getStatus(), "来源:" + source.getId());
        return created.getId();
    }

    /** 编码过长截前 40 位再拼 -CP，避免超字段长度。 */
    private String buildCopyProductCode(String code) {
        String suffix = "-CP" + (System.currentTimeMillis() % 100000);
        if (StrUtil.isBlank(code)) {
            return "COPY" + suffix;
        }
        String base = code.length() > 40 ? code.substring(0, 40) : code;
        return base + suffix;
    }

    @Override
    public List<ShopProductAuditLog> auditLogList(ShopProductIdParam shopProductIdParam) {
        this.queryEntity(shopProductIdParam.getId());
        return shopProductAuditLogService.listByProductId(shopProductIdParam.getId());
    }

    /** C 端列表只出上架；按价排序用 COALESCE，避免首单价空时排到最前/最后。 */
    @Override
    public Page<ShopProduct> clientPage(ShopProductPageParam shopProductPageParam) {
        QueryWrapper<ShopProduct> queryWrapper = new QueryWrapper<ShopProduct>().checkSqlInjection();
        queryWrapper.lambda().eq(ShopProduct::getStatus, "ON");
        if (StrUtil.isNotBlank(shopProductPageParam.getSearchKey())) {
            String searchKey = shopProductPageParam.getSearchKey().trim();
            if (searchKey.length() > 100) {
                throw new CommonException("搜索关键词不能超过100个字符");
            }
            queryWrapper.lambda().and(q -> q.like(ShopProduct::getProductName, searchKey)
                    .or().like(ShopProduct::getProductCode, searchKey));
        }
        if (ObjectUtil.isNotEmpty(shopProductPageParam.getCategoryId())) {
            // 「全部」传的是一级分类，商品挂在子分类上，要连下级一起查
            queryWrapper.lambda().in(ShopProduct::getCategoryId, ShopProductCategoryScope.withDescendants(
                    shopProductPageParam.getCategoryId(), shopProductCategoryService.clientList()));
        }
        if (ObjectUtil.isNotEmpty(shopProductPageParam.getProductName())) {
            queryWrapper.lambda().like(ShopProduct::getProductName, shopProductPageParam.getProductName());
        }
        applyClientYesNoFilter(queryWrapper, ShopProduct::getIsHot, shopProductPageParam.getIsHot(), "isHot");
        applyClientYesNoFilter(queryWrapper, ShopProduct::getIsNew, shopProductPageParam.getIsNew(), "isNew");
        if (ObjectUtil.isAllNotEmpty(shopProductPageParam.getSortField(), shopProductPageParam.getSortOrder())) {
            String sortField = shopProductPageParam.getSortField();
            if (!List.of("sortCode", "createTime", "sales", "favoriteCount", "price").contains(sortField)) {
                throw new CommonException("不支持的商品排序字段");
            }
            CommonSortOrderEnum.validate(shopProductPageParam.getSortOrder());
            boolean ascending = CommonSortOrderEnum.isAsc(shopProductPageParam.getSortOrder());
            if ("price".equals(sortField)) {
                // 与 C 端展示价对齐：首单价 > 标准价 > 复购价，避免 first_price 为空时排序错乱
                queryWrapper.orderBy(true, ascending, "COALESCE(first_price, standard_price, repurchase_price)");
            } else {
                queryWrapper.orderBy(true, ascending, StrUtil.toUnderlineCase(sortField));
            }
        } else {
            queryWrapper.lambda().orderByAsc(ShopProduct::getSortCode);
        }
        excludeMallRolePackages(queryWrapper);
        return pageClientWithAudienceFilter(queryWrapper);
    }

    /** C 端热销/新品只接受 Y/N。 */
    private void applyClientYesNoFilter(QueryWrapper<ShopProduct> queryWrapper,
                                        com.baomidou.mybatisplus.core.toolkit.support.SFunction<ShopProduct, ?> column,
                                        String value,
                                        String fieldName) {
        if (StrUtil.isBlank(value)) {
            return;
        }
        String normalized = value.trim().toUpperCase();
        if (!"Y".equals(normalized) && !"N".equals(normalized)) {
            throw new CommonException("{}仅支持Y或N", fieldName);
        }
        queryWrapper.lambda().eq(column, normalized);
    }

    /** C 端详情必须已上架；SKU 启用态 ENABLE，历史数据可能是 ON。 */
    @Override
    public ShopProduct clientDetail(ShopProductIdParam shopProductIdParam) {
        ShopProduct product = this.queryEntity(shopProductIdParam.getId());
        if (!"ON".equals(product.getStatus())) {
            throw new CommonException("商品未上架，id值为：{}", shopProductIdParam.getId());
        }
        Map<Long, List<TagConfig>> tagMap = shopProductTagService.loadEnabledTagConfigs(List.of(product.getId()));
        List<TagConfig> audienceTags = tagMap.getOrDefault(product.getId(), List.of());
        AudienceUser audienceUser = resolveClientAudienceUser();
        ShopProductAudienceQuery.assertDetailVisible(audienceTags, audienceUser);
        product.setTagNames(ShopProductAudienceRules.tagNames(audienceTags));
        List<ShopProductSku> skuList = shopProductSkuService.lambdaQuery()
                .eq(ShopProductSku::getProductId, product.getId())
                // 商品 SKU 启用态为 ENABLE（历史数据可能为 ON）
                .in(ShopProductSku::getStatus, "ENABLE", "ON")
                .orderByAsc(ShopProductSku::getSortCode)
                .list();
        product.setSkuList(skuList);
        List<ShopProductParam> paramList = shopProductParamService.lambdaQuery()
                .eq(ShopProductParam::getProductId, product.getId())
                .orderByAsc(ShopProductParam::getSortCode)
                .list();
        product.setParamList(paramList);
        fillEnhanceInfo(product);
        enrichProductMainImage(product, skuList);
        fillPurchaseCrowd(product);
        fillProductPerfQuota(product);
        fillClientPurchaseDisplay(product);
        fillBuyGateNames(product);
        rewriteProductImages(product);
        return product;
    }

    private void fillBuyGateNames(ShopProduct product) {
        if (product == null) {
            return;
        }
        product.setRequirePurchasedProductName(resolveBuyGateName(product.getRequirePurchasedProductId()));
        product.setExcludeIfPurchasedProductName(resolveBuyGateName(product.getExcludeIfPurchasedProductId()));
    }

    private String resolveBuyGateName(Long relatedId) {
        if (relatedId == null) {
            return null;
        }
        return ShopProductBuyGateRules.displayName(this.getById(relatedId));
    }

    /** 热销体验专区：上架 + isHot=Y。 */
    @Override
    public Page<ShopProduct> clientHotExperience(ShopProductPageParam shopProductPageParam) {
        QueryWrapper<ShopProduct> queryWrapper = new QueryWrapper<ShopProduct>().checkSqlInjection();
        queryWrapper.lambda()
                .eq(ShopProduct::getStatus, "ON")
                .eq(ShopProduct::getIsHot, "Y");
        if (ObjectUtil.isNotEmpty(shopProductPageParam.getProductName())) {
            queryWrapper.lambda().like(ShopProduct::getProductName, shopProductPageParam.getProductName());
        }
        if (ObjectUtil.isAllNotEmpty(shopProductPageParam.getSortField(), shopProductPageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(shopProductPageParam.getSortOrder());
            queryWrapper.orderBy(true, CommonSortOrderEnum.isAsc(shopProductPageParam.getSortOrder()),
                    StrUtil.toUnderlineCase(shopProductPageParam.getSortField()));
        } else {
            queryWrapper.lambda()
                    .orderByAsc(ShopProduct::getSortCode)
                    .orderByDesc(ShopProduct::getCreateTime);
        }
        excludeMallRolePackages(queryWrapper);
        return pageClientWithAudienceFilter(queryWrapper);
    }

    /** 首页和分类列表不展示送服务商身份的套餐、拓客套餐。购买走申请页和权益页。 */
    private void excludeMallRolePackages(QueryWrapper<ShopProduct> queryWrapper) {
        if (benefitIssueApi == null) {
            return;
        }
        Set<Long> hidden = currentHiddenMallProductIds();
        if (CollUtil.isNotEmpty(hidden)) {
            queryWrapper.lambda().notIn(ShopProduct::getId, hidden);
        }
    }

    /**
     * 30 秒内复用上一次的隐藏商品。1000 并发如果每次都打投资服务，
     * 那边连接池会被这两次查询占满，商品列表的线程就停在远程调用上。
     */
    private Set<Long> currentHiddenMallProductIds() {
        long now = System.currentTimeMillis();
        if (hiddenMallProductLoaded && now - hiddenMallProductLoadedAt < HIDDEN_MALL_PRODUCT_TTL_MS) {
            return hiddenMallProductIds;
        }
        synchronized (hiddenMallProductLock) {
            now = System.currentTimeMillis();
            if (hiddenMallProductLoaded && now - hiddenMallProductLoadedAt < HIDDEN_MALL_PRODUCT_TTL_MS) {
                return hiddenMallProductIds;
            }
            try {
                Set<Long> hidden = new LinkedHashSet<>();
                collectHiddenProducts(hidden, ShopMallHomeProductRules.GIFT_IDENTITY,
                        benefitIssueApi.listProductsBoundToBenefitType(ShopMallHomeProductRules.GIFT_IDENTITY, null));
                collectHiddenProducts(hidden, ShopMallHomeProductRules.CUSTOMER_ACQUISITION,
                        benefitIssueApi.listProductsBoundToBenefitType(ShopMallHomeProductRules.CUSTOMER_ACQUISITION, null));
                Set<Long> frozen = Set.copyOf(hidden);
                hiddenMallProductIds = frozen;
                hiddenMallProductLoadedAt = System.currentTimeMillis();
                hiddenMallProductLoaded = true;
                return frozen;
            } catch (Exception ex) {
                if (hiddenMallProductLoaded) {
                    log.warn("读取权益套餐绑定失败，沿用上一次的商城隐藏商品", ex);
                    return hiddenMallProductIds;
                }
                log.warn("读取权益套餐绑定失败，本次商城列表不排除身份套餐和拓客套餐", ex);
                return Set.of();
            }
        }
    }

    private void collectHiddenProducts(Set<Long> hidden, String benefitType, java.util.List<BenefitBoundProductRef> refs) {
        if (CollUtil.isEmpty(refs)) {
            return;
        }
        for (BenefitBoundProductRef ref : refs) {
            if (ref == null || ref.getProductId() == null) {
                continue;
            }
            if (ShopMallHomeProductRules.hideFromMall(benefitType, ref.getParams())) {
                hidden.add(ref.getProductId());
            }
        }
    }

    /** C 端分页：按可见标签过滤，必要时向后最多补 5 页填满 size。 */
    private Page<ShopProduct> pageClientWithAudienceFilter(QueryWrapper<ShopProduct> queryWrapper) {
        ShopProductClientListQuery.selectListColumns(queryWrapper);
        Page<ShopProduct> request = CommonPageRequest.defaultPage();
        long pageSize = request.getSize();
        long current = request.getCurrent();
        AudienceUser audience = resolveClientAudienceUser();

        List<ShopProduct> collected = new ArrayList<>();
        long total = 0;
        long pages = 0;
        long pageNum = current;
        for (int refill = 0; refill <= ShopProductAudienceQuery.maxRefillPages(); refill++) {
            // 补页不再 COUNT。searchCount=false 时 getPages() 是 0，结束判断必须用第一次的页数。
            Page<ShopProduct> pageQuery = ShopProductClientListQuery.nextPage(pageNum, pageSize, refill == 0);
            Page<ShopProduct> fetched = this.page(pageQuery, queryWrapper);
            if (refill == 0) {
                total = fetched.getTotal();
                pages = fetched.getPages();
            }
            if (CollUtil.isEmpty(fetched.getRecords())) {
                break;
            }
            List<Long> ids = fetched.getRecords().stream()
                    .map(ShopProduct::getId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            Map<Long, List<TagConfig>> tagConfigs = shopProductTagService.loadEnabledTagConfigs(ids);
            collected.addAll(ShopProductAudienceQuery.filterVisible(fetched.getRecords(), audience, tagConfigs));
            if (collected.size() >= pageSize || pageNum >= pages) {
                break;
            }
            pageNum++;
        }

        List<ShopProduct> records = collected.size() > pageSize
                ? new ArrayList<>(collected.subList(0, (int) pageSize))
                : collected;
        Page<ShopProduct> result = new Page<>(current, pageSize, total);
        result.setRecords(records);
        fillClientPurchaseDisplayBatch(records);
        rewriteProductImages(records);
        return result;
    }

    @Override
    public List<ShopProduct> filterClientVisibleProducts(List<ShopProduct> products) {
        if (CollUtil.isEmpty(products)) {
            return List.of();
        }
        List<Long> ids = products.stream()
                .map(ShopProduct::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(ids)) {
            return List.of();
        }
        if (benefitIssueApi != null) {
            Set<Long> hidden = currentHiddenMallProductIds();
            if (CollUtil.isNotEmpty(hidden)) {
                products = products.stream()
                        .filter(product -> product == null || product.getId() == null || !hidden.contains(product.getId()))
                        .collect(Collectors.toList());
                if (CollUtil.isEmpty(products)) {
                    return List.of();
                }
                ids = products.stream()
                        .map(ShopProduct::getId)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());
            }
        }
        AudienceUser audience = resolveClientAudienceUser();
        Map<Long, List<TagConfig>> tagConfigs = shopProductTagService.loadEnabledTagConfigs(ids);
        return ShopProductAudienceQuery.filterVisible(products, audience, tagConfigs);
    }

    private AudienceUser resolveClientAudienceUser() {
        Long userId = resolveClientLoginUserId();
        if (userId == null) {
            return ShopProductAudienceRules.guest();
        }
        MemberProfileSnapshot snapshot = memberProfileApi.getSnapshot(userId);
        Long parentUserId = memberProfileApi.getDirectParentUserId(userId);
        List<Long> ancestors = memberProfileApi.listAncestorUserIds(userId);
        Set<Long> ancestorSet = ancestors == null ? Set.of() : new LinkedHashSet<>(ancestors);
        Set<String> identityTags = ShopProductAudienceRules.identityTagsOf(snapshot);
        return new AudienceUser(userId, parentUserId, ancestorSet, identityTags);
    }

    /** 列表一次拉图片、首单次数、签到档位，避免 N+1。 */
    private void fillClientPurchaseDisplayBatch(List<ShopProduct> products) {
        if (ObjectUtil.isEmpty(products)) {
            return;
        }
        List<Long> productIds = products.stream().map(ShopProduct::getId).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, List<ShopProductImage>> imageMap = new HashMap<>();
        if (ObjectUtil.isNotEmpty(productIds)) {
            List<ShopProductImage> images = shopProductImageService.lambdaQuery()
                    .in(ShopProductImage::getProductId, productIds)
                    .orderByAsc(ShopProductImage::getSortCode)
                    .orderByAsc(ShopProductImage::getId)
                    .list();
            imageMap = images.stream().collect(Collectors.groupingBy(ShopProductImage::getProductId));
        }
        Long loginUserId = resolveClientLoginUserId();
        Map<Long, Long> usedCountMap = new HashMap<>();
        if (loginUserId != null && ObjectUtil.isNotEmpty(productIds)) {
            List<ShopUserProductFirst> usedList = orderApi.listUserProductFirst(loginUserId, productIds);
            usedCountMap = usedList.stream().collect(Collectors.groupingBy(ShopUserProductFirst::getProductId, Collectors.counting()));
        }
        Collection<String> beneficiaryCodes = resolveClientBeneficiaryCodes(loginUserId);
        Map<Long, List<ShopProductFirstSignRule>> ruleMap = loadFirstSignRules(productIds);
        for (ShopProduct product : products) {
            List<ShopProductImage> images = imageMap.getOrDefault(product.getId(), Collections.emptyList());
            if (ObjectUtil.isEmpty(product.getImageList())) {
                product.setImageList(images);
            }
            Long used = usedCountMap.get(product.getId());
            List<ShopProductFirstSignRule> slots = ruleMap.getOrDefault(product.getId(), Collections.emptyList());
            product.setFirstSignRules(slots);
            fillClientPurchaseDisplay(product, used == null ? 0L : used,
                    loginUserId != null, beneficiaryCodes, slots);
        }
    }

    private void fillClientPurchaseDisplay(ShopProduct product) {
        if (product == null) {
            return;
        }
        if (ObjectUtil.isEmpty(product.getImageList())) {
            product.setImageList(shopProductImageService.listByProductId(product.getId()));
        }
        Long loginUserId = resolveClientLoginUserId();
        long used = 0L;
        if (loginUserId != null) {
            used = orderApi.countUserProductFirst(loginUserId, product.getId(), null);
        }
        List<ShopProductFirstSignRule> slots = product.getFirstSignRules();
        if (slots == null) {
            slots = shopProductFirstSignRuleService.listByProductId(product.getId());
            product.setFirstSignRules(slots);
        }
        fillClientPurchaseDisplay(product, used, loginUserId != null,
                resolveClientBeneficiaryCodes(loginUserId), slots);
    }

    /**
     * 按场景填购买按钮和弹窗：未登录按还能体验展示；标准价勿标成复购。
     */
    private void fillClientPurchaseDisplay(ShopProduct product, long usedCount, boolean loggedIn,
                                           Collection<String> beneficiaryCodes,
                                           List<ShopProductFirstSignRule> slots) {
        List<String> mainImages = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(product.getImageList())) {
            for (ShopProductImage image : product.getImageList()) {
                if (image == null || StrUtil.isBlank(image.getImageUrl())) {
                    continue;
                }
                if (StrUtil.isBlank(image.getImageType()) || "MAIN".equals(image.getImageType())) {
                    mainImages.add(image.getImageUrl());
                }
            }
        }
        if (mainImages.isEmpty() && StrUtil.isNotBlank(product.getMainImage())) {
            mainImages.add(product.getMainImage());
        }
        product.setMainImages(mainImages);

        boolean withinFirstWindow;
        if (!ShopProductPurchaseSceneHelper.isFirstExperienceEnabled(product)) {
            withinFirstWindow = false;
        } else if (!loggedIn) {
            // 未登录按还能体验展示，登录后再按已用次数收口
            withinFirstWindow = true;
        } else {
            int times = product.getFirstExperienceTimes() == null || product.getFirstExperienceTimes() < 1
                    ? 1 : product.getFirstExperienceTimes();
            withinFirstWindow = usedCount < times;
        }
        String scene = ShopProductPurchaseSceneHelper.resolveScene(product, withinFirstWindow);
        if (ShopProductPurchaseSceneHelper.FIRST.equals(scene)) {
            product.setPurchaseMode(ShopProductPurchaseSceneHelper.FIRST);
            product.setBuyButtonText("立即体验");
            product.setPopupTitle("欢迎参与首单体验");
            int times = product.getFirstExperienceTimes() == null || product.getFirstExperienceTimes() < 1
                    ? 1 : product.getFirstExperienceTimes();
            boolean unified = !"N".equalsIgnoreCase(product.getFirstSignUnified());
            BigDecimal unitPrice = resolveTipUnitPrice(product);
            int remain = FirstExperienceTipAssembler.remainTimes(times, usedCount);
            // 统一规则只拼一档；分档按剩余体验次数拼多行
            int assembleQty = unified ? 1 : Math.max(remain, 1);
            LotteryAccountResolver.RoleAccounts accounts = new LotteryAccountResolver.RoleAccounts(
                    StrUtil.blankToDefault(product.getLotteryAccountProvider(), LotteryAccountResolver.BALANCE),
                    StrUtil.blankToDefault(product.getLotteryAccountLeader(), LotteryAccountResolver.BALANCE),
                    StrUtil.blankToDefault(product.getLotteryAccountMember(), LotteryAccountResolver.BALANCE));
            product.setFirstExperienceTip(FirstExperienceTipAssembler.assemble(
                    true, times, unified, slots, usedCount, assembleQty, loggedIn,
                    accounts, beneficiaryCodes, unitPrice));
            product.setPopupLines(FirstExperienceTipAssembler.resolvePopupLines(
                    product.getPopupDesc(), product.getFirstExperienceTip(), times, product.getBalanceRatio()));
        } else if (ShopProductPurchaseSceneHelper.REPURCHASE.equals(scene)) {
            product.setPurchaseMode(ShopProductPurchaseSceneHelper.REPURCHASE);
            product.setBuyButtonText("立即复购");
            product.setPopupTitle("欢迎复购");
            List<String> repurchaseLines = FirstExperienceTipAssembler.customPopupLines(product.getRepurchasePopupDesc());
            product.setPopupLines(repurchaseLines.isEmpty()
                    ? CollectionUtil.newArrayList("复购不参与补贴。")
                    : repurchaseLines);
            product.setFirstExperienceTip(null);
        } else {
            // 标准价场景（未参与分佣 / 仅标准分配）：首页展示优惠价，勿误标复购
            product.setPurchaseMode(ShopProductPurchaseSceneHelper.STANDARD);
            product.setBuyButtonText("立即购买");
            product.setPopupTitle(null);
            product.setPopupLines(Collections.emptyList());
            product.setFirstExperienceTip(null);
        }
        product.setPopupProductName(product.getProductName());
    }

    /** 登录用户的身份码，给首单提示拼「可抽账户」。 */
    private Collection<String> resolveClientBeneficiaryCodes(Long loginUserId) {
        if (loginUserId == null) {
            return Collections.emptySet();
        }
        MemberProfileSnapshot ext = memberProfileApi.getSnapshot(loginUserId);
        return ext == null
                ? Collections.emptySet()
                : LotteryAccountResolver.extractBeneficiaryCodes(ext.getRoleCodesJson());
    }

    private Map<Long, List<ShopProductFirstSignRule>> loadFirstSignRules(List<Long> productIds) {
        if (ObjectUtil.isEmpty(productIds)) {
            return Collections.emptyMap();
        }
        return shopProductFirstSignRuleService.listByProductIds(productIds).stream()
                .collect(Collectors.groupingBy(ShopProductFirstSignRule::getProductId));
    }

    /** 提示金额优先默认 SKU 首单价，没有再回落客户端展示价。 */
    private BigDecimal resolveTipUnitPrice(ShopProduct product) {
        BigDecimal unitPrice = ShopProductClientResult.resolveClientUnitPrice(product);
        if (ObjectUtil.isEmpty(product.getSkuList())) {
            return unitPrice;
        }
        ShopProductSku sku = product.getSkuList().stream()
                .filter(item -> item != null && (Objects.equals(item.getId(), product.getDefaultSkuId())
                        || "Y".equalsIgnoreCase(item.getIsDefault())))
                .findFirst()
                .orElse(product.getSkuList().get(0));
        if (sku != null && ObjectUtil.isNotEmpty(sku.getFirstPrice())
                && sku.getFirstPrice().compareTo(BigDecimal.ZERO) > 0) {
            return sku.getFirstPrice();
        }
        return unitPrice;
    }

    private Long resolveClientLoginUserId() {
        try {
            if (StpClientUtil.isLogin()) {
                return StpClientUtil.getLoginIdAsLong();
            }
        } catch (Exception ignored) {
            // 匿名访问
        }
        return null;
    }

    /**
     * 购买人群：ALL 直接允许；未登录标 null 让前端去登录，不直接拒绝。
     */
    private void fillPurchaseCrowd(ShopProduct product) {
        java.util.Map<String, String> nameMap = new AllocationBeneficiaryQuerySupport(bizAllocationBeneficiaryMapper)
                .listEnabled(new BizAllocationBeneficiaryListParam())
                .stream()
                .collect(Collectors.toMap(BizAllocationBeneficiary::getBeneficiaryCode,
                        BizAllocationBeneficiary::getBeneficiaryName, (a, b) -> a));
        product.setPurchaseCrowdLabel(PurchaseEligibilityHelper.buildCrowdLabel(
                product.getPurchaseEligibility(), nameMap::get));
        if (PurchaseEligibilityHelper.isAll(product.getPurchaseEligibility())) {
            product.setPurchaseAllowed(true);
            return;
        }
        try {
            if (!StpClientUtil.isLogin()) {
                product.setPurchaseAllowed(null);
                return;
            }
            Long userId = StpClientUtil.getLoginIdAsLong();
            MemberProfileSnapshot ext = memberProfileApi.getSnapshot(userId);
            product.setPurchaseAllowed(PurchaseEligibilityHelper.isAllowed(
                    product.getPurchaseEligibility(),
                    ext == null ? null : ext.getIdentityTag()));
        } catch (Exception ignored) {
            product.setPurchaseAllowed(null);
        }
    }

    /** 调订单服务预览业绩配额；失败只打日志，不挡详情。 */
    private void fillProductPerfQuota(ShopProduct product) {
        product.setPerfRemainQty(null);
        product.setPerfNextThreshold(null);
        product.setPerfBlockReason(null);
        Long userId = resolveClientLoginUserId();
        if (userId == null || product.getPerfRuleId() == null) {
            return;
        }
        try {
            ProductPerfQuotaSnapshot.QuotaResult quota = orderApi.previewProductPerfQuota(
                    product.getTenantId(), userId, product.getId());
            if (quota != null) {
                product.setPerfRemainQty(quota.remainQty());
                product.setPerfNextThreshold(quota.nextThreshold());
                product.setPerfBlockReason(quota.blockReason());
            }
        } catch (Exception exception) {
            log.warn("预览商品业绩购买配额失败，productId={}，userId={}",
                    product.getId(), userId, exception);
        }
    }
}
