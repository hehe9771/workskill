/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.result;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.util.ShopProductBuyGateRules;
import vip.ql.shop.modular.product.util.ShopProductQtyRules;
import vip.ql.shop.modular.product.util.ShopProductGiftPackageRules;
import vip.ql.shop.modular.product.util.ShopProductProxyPayRules;
import vip.ql.shop.modular.product.util.ShopProductStagePayRules;
import vip.ql.shop.modular.productimage.entity.ShopProductImage;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;

/**
 * 商城商品C端出参
 */
@Getter
@Setter
@Schema(description = "C端公开商品信息")
public class ShopProductClientResult {

    private Long id;
    private Long categoryId;
    private String categoryName;
    private String productName;
    private String summary;
    private String mainImage;
    private String popupBgImage;
    private BigDecimal firstPrice;
    private BigDecimal repurchasePrice;
    private BigDecimal standardPrice;
    /** 是否允许抵扣券抵扣 Y/N */
    private String allowVoucherDeduct;
    /** 是否允许自己支付 Y/N，空按允许 */
    private String allowSelfPay;
    /** 是否允许代付 Y/N */
    private String allowProxyPay;
    /** 是否允许阶段付 Y/N */
    private String allowStagePay;
    /** 阶段代付是否允许代抽 Y/N（阶段付关时固定 N） */
    private String stagePayLottery;
    /** 第一阶段代付比例% */
    private Integer stage1Ratio;
    /** 第一阶段允许的支付方式 */
    private String stage1PayMethods;
    /** 第二阶段代付比例% */
    private Integer stage2Ratio;
    /** 第二阶段允许的支付方式 */
    private String stage2PayMethods;
    /** 是否允许代抽 Y/N（代付关时固定 N） */
    private String proxyPayLottery;
    /** 转增套餐 Y/N */
    private String isGiftPackage;
    /** 最大抵扣比例%(1-100) */
    private Integer maxVoucherDeductRatio;
    /** 单件最高可抵扣券金额（元），按当前购价×抵扣比例 */
    private BigDecimal maxVoucherDeductionAmount;
    /** 是否允许补贴券抵扣 Y/N */
    private String allowSubsidyDeduct;
    /** 最大补贴券抵扣比例%(0-100) */
    private Integer maxSubsidyDeductRatio;
    /** 单件最高可补贴券金额（元），按当前购价×补贴比例 */
    private BigDecimal maxSubsidyDeductionAmount;
    private Integer stock;
    /** 起购数量，空按1 */
    private Integer minBuyQty;
    private Integer sales;
    private Integer favoriteCount;
    private BigDecimal productScore;
    private BigDecimal logisticsScore;
    private BigDecimal serviceScore;
    private Integer commentCount;
    private Integer saleCount;
    private String isHot;
    private String isNew;
    private String serviceGuarantee;
    private String deliveryMode;
    private String productForm;
    private String description;
    private Long defaultSkuId;
    private String firstExperienceEnabled;
    private String purchaseCrowdLabel;
    private Boolean purchaseAllowed;
    private Integer perfRemainQty;
    private BigDecimal perfNextThreshold;
    private String perfBlockReason;
    private String purchaseMode;
    private String buyButtonText;
    private String popupTitle;
    private String popupProductName;
    private List<String> popupLines;
    /** 首单体验提示（Task 8 填充） */
    private FirstExperienceTip firstExperienceTip;
    private List<String> mainImages;
    private List<Sku> skuList;
    private List<Image> imageList;
    private Long requirePurchasedProductId;
    private Long excludeIfPurchasedProductId;
    private String requirePurchasedProductName;
    private String excludeIfPurchasedProductName;
    private List<String> tagNames;

    public static ShopProductClientResult from(ShopProduct source) {
        ShopProductClientResult result = new ShopProductClientResult();
        result.setId(source.getId());
        result.setCategoryId(source.getCategoryId());
        result.setCategoryName(source.getCategoryName());
        result.setProductName(source.getProductName());
        result.setSummary(source.getSummary());
        result.setMainImage(source.getMainImage());
        result.setPopupBgImage(source.getPopupBgImage());
        result.setFirstPrice(source.getFirstPrice());
        result.setRepurchasePrice(source.getRepurchasePrice());
        result.setStandardPrice(source.getStandardPrice());
        result.setAllowVoucherDeduct(source.getAllowVoucherDeduct());
        result.setAllowSelfPay(ShopProductProxyPayRules.selfPayAllowed(source) ? "Y" : "N");
        result.setAllowProxyPay(ShopProductProxyPayRules.yn(source.getAllowProxyPay(), "N"));
        result.setAllowStagePay(ShopProductStagePayRules.isAllowed(source) ? "Y" : "N");
        result.setStagePayLottery(ShopProductStagePayRules.clientLottery(source));
        result.setStage1Ratio(source.getStage1Ratio());
        result.setStage1PayMethods(ShopProductStagePayRules.normalizeMethods(source.getStage1PayMethods()));
        result.setStage2Ratio(source.getStage2Ratio());
        result.setStage2PayMethods(ShopProductStagePayRules.normalizeMethods(source.getStage2PayMethods()));
        result.setProxyPayLottery(ShopProductProxyPayRules.clientLottery(source));
        result.setIsGiftPackage(ShopProductGiftPackageRules.yn(source.getIsGiftPackage()));
        result.setMaxVoucherDeductRatio(source.getMaxVoucherDeductRatio());
        result.setMaxVoucherDeductionAmount(resolveMaxVoucherDeductionAmount(source));
        result.setAllowSubsidyDeduct(source.getAllowSubsidyDeduct());
        result.setMaxSubsidyDeductRatio(source.getMaxSubsidyDeductRatio());
        result.setMaxSubsidyDeductionAmount(resolveMaxSubsidyDeductionAmount(source));
        result.setStock(source.getStock());
        result.setMinBuyQty(ShopProductQtyRules.minQty(source.getMinBuyQty()));
        result.setSales(source.getSales());
        result.setFavoriteCount(source.getFavoriteCount());
        result.setProductScore(source.getProductScore());
        result.setLogisticsScore(source.getLogisticsScore());
        result.setServiceScore(source.getServiceScore());
        result.setCommentCount(source.getCommentCount());
        result.setSaleCount(source.getSaleCount());
        result.setIsHot(source.getIsHot());
        result.setIsNew(source.getIsNew());
        result.setServiceGuarantee(source.getServiceGuarantee());
        result.setDeliveryMode(source.getDeliveryMode());
        result.setProductForm(source.getProductForm());
        result.setDescription(vip.ql.common.util.HtmlSanitizeSupport.sanitize(source.getDescription()));
        result.setDefaultSkuId(source.getDefaultSkuId());
        result.setFirstExperienceEnabled(source.getFirstExperienceEnabled());
        result.setPurchaseCrowdLabel(source.getPurchaseCrowdLabel());
        result.setPurchaseAllowed(source.getPurchaseAllowed());
        result.setPerfRemainQty(source.getPerfRemainQty());
        result.setPerfNextThreshold(source.getPerfNextThreshold());
        result.setPerfBlockReason(source.getPerfBlockReason());
        result.setPurchaseMode(source.getPurchaseMode());
        result.setBuyButtonText(source.getBuyButtonText());
        result.setPopupTitle(source.getPopupTitle());
        result.setPopupProductName(source.getPopupProductName());
        result.setPopupLines(source.getPopupLines());
        result.setFirstExperienceTip(source.getFirstExperienceTip());
        result.setMainImages(source.getMainImages());
        result.setSkuList(source.getSkuList() == null
                ? Collections.emptyList()
                : source.getSkuList().stream().map(Sku::from).toList());
        result.setImageList(source.getImageList() == null
                ? Collections.emptyList()
                : source.getImageList().stream().map(Image::from).toList());
        result.setRequirePurchasedProductId(source.getRequirePurchasedProductId());
        result.setExcludeIfPurchasedProductId(source.getExcludeIfPurchasedProductId());
        if (source.getRequirePurchasedProductId() != null) {
            result.setRequirePurchasedProductName(StrUtil.blankToDefault(
                    source.getRequirePurchasedProductName(), ShopProductBuyGateRules.NAME_DELETED));
        }
        if (source.getExcludeIfPurchasedProductId() != null) {
            result.setExcludeIfPurchasedProductName(StrUtil.blankToDefault(
                    source.getExcludeIfPurchasedProductName(), ShopProductBuyGateRules.NAME_DELETED));
        }
        result.setTagNames(source.getTagNames() == null ? Collections.emptyList() : source.getTagNames());
        return result;
    }

    static BigDecimal resolveMaxVoucherDeductionAmount(ShopProduct source) {
        if (source == null || !"Y".equalsIgnoreCase(source.getAllowVoucherDeduct())) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        Integer ratio = source.getMaxVoucherDeductRatio();
        if (ratio == null || ratio < 1) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal unitPrice = resolveClientUnitPrice(source);
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return unitPrice.multiply(BigDecimal.valueOf(ratio))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    static BigDecimal resolveMaxSubsidyDeductionAmount(ShopProduct source) {
        if (source == null || !"Y".equalsIgnoreCase(source.getAllowSubsidyDeduct())) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        Integer ratio = source.getMaxSubsidyDeductRatio();
        if (ratio == null || ratio < 1) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal unitPrice = resolveClientUnitPrice(source);
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return unitPrice.multiply(BigDecimal.valueOf(ratio))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public static BigDecimal resolveClientUnitPrice(ShopProduct source) {
        String mode = StrUtil.blankToDefault(source.getPurchaseMode(), "");
        if ("REPURCHASE".equalsIgnoreCase(mode)) {
            return firstPositive(source.getRepurchasePrice(), source.getFirstPrice(), source.getStandardPrice());
        }
        if ("STANDARD".equalsIgnoreCase(mode)) {
            return firstPositive(source.getStandardPrice(), source.getFirstPrice(), source.getRepurchasePrice());
        }
        return firstPositive(source.getFirstPrice(), source.getRepurchasePrice(), source.getStandardPrice());
    }

    private static BigDecimal firstPositive(BigDecimal... values) {
        if (values == null) {
            return null;
        }
        for (BigDecimal value : values) {
            if (ObjectUtil.isNotEmpty(value) && value.compareTo(BigDecimal.ZERO) > 0) {
                return value;
            }
        }
        return null;
    }

    @Getter
    @Setter
    public static class Sku {
        private Long id;
        private String specDesc;
        private BigDecimal firstPrice;
        private BigDecimal repurchasePrice;
        private BigDecimal standardPrice;
        private Integer stock;
        private Integer sales;
        private String mainImage;
        private String isDefault;
        private String status;

        private static Sku from(ShopProductSku source) {
            Sku result = new Sku();
            result.setId(source.getId());
            result.setSpecDesc(source.getSpecDesc());
            result.setFirstPrice(source.getFirstPrice());
            result.setRepurchasePrice(source.getRepurchasePrice());
            result.setStandardPrice(source.getStandardPrice());
            result.setStock(source.getStock());
            result.setSales(source.getSales());
            result.setMainImage(source.getMainImage());
            result.setIsDefault(source.getIsDefault());
            result.setStatus(source.getStatus());
            return result;
        }
    }

    @Getter
    @Setter
    public static class Image {
        private String imageUrl;
        private String imageType;
        private Integer sortCode;

        private static Image from(ShopProductImage source) {
            Image result = new Image();
            result.setImageUrl(source.getImageUrl());
            result.setImageType(source.getImageType());
            result.setSortCode(source.getSortCode());
            return result;
        }
    }

    @Getter
    @Setter
    public static class FirstExperienceTip {
        private Integer remainingTimes;
        private Boolean unified;
        /** 未登录且规则含佣金 */
        private Boolean loginRequiredHint;
        private List<FirstExperienceTipItem> items;
    }

    @Getter
    @Setter
    public static class FirstExperienceTipItem {
        private Integer seq;
        private String lotteryAccount;
        private String actualAccount;
        private Integer subsidyRatio;
        private BigDecimal poolAmount;
        private Integer signTimes;
        private Integer dailySignTimes;
    }
}
