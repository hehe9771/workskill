/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.support;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.ql.shop.modular.product.entity.ShopProduct;

import java.util.Set;

/**
 * C 端商品列表的列选择和分页计数。详情正文只在详情接口按主键读取。
 */
public final class ShopProductClientListQuery {

    /**
     * 列表卡片和购买按钮用到的列。不含 DESCRIPTION（text），也不含视频、重量、审核备注这类列表不展示的列。
     * 首单按钮仍要分佣、体验次数、弹窗说明和入账账户，这些留在同一份选择里，补页复用。
     */
    private static final Set<String> LIST_PROPERTIES = Set.of(
            "id",
            "categoryId",
            "productName",
            "summary",
            "mainImage",
            "popupBgImage",
            "popupDesc",
            "repurchasePopupDesc",
            "firstPrice",
            "repurchasePrice",
            "standardPrice",
            "allowVoucherDeduct",
            "allowSelfPay",
            "allowProxyPay",
            "proxyPayLottery",
            "allowStagePay",
            "stagePayLottery",
            "stage1Ratio",
            "stage1PayMethods",
            "stage2Ratio",
            "stage2PayMethods",
            "isGiftPackage",
            "maxVoucherDeductRatio",
            "allowSubsidyDeduct",
            "maxSubsidyDeductRatio",
            "stock",
            "minBuyQty",
            "sales",
            "favoriteCount",
            "productScore",
            "logisticsScore",
            "serviceScore",
            "commentCount",
            "saleCount",
            "sortCode",
            "isHot",
            "isNew",
            "status",
            "serviceGuarantee",
            "deliveryMode",
            "productForm",
            "requirePurchasedProductId",
            "excludeIfPurchasedProductId",
            "balanceRatio",
            "lotteryAccountProvider",
            "lotteryAccountLeader",
            "lotteryAccountMember",
            "repurchaseAllocRuleId",
            "defaultAllocRuleId",
            "participateCommission",
            "firstExperienceEnabled",
            "firstExperienceTimes",
            "firstSignUnified",
            "defaultSkuId",
            "createTime"
    );

    private ShopProductClientListQuery() {
    }

    public static void selectListColumns(QueryWrapper<ShopProduct> queryWrapper) {
        queryWrapper.select(ShopProduct.class, field -> LIST_PROPERTIES.contains(field.getProperty()));
    }

    /** 只有第一次分页计数。补页沿用第一次的 total，避免最多 6 次 COUNT(*)。 */
    public static Page<ShopProduct> nextPage(long current, long size, boolean searchCount) {
        return new Page<>(current, size, searchCount);
    }
}
