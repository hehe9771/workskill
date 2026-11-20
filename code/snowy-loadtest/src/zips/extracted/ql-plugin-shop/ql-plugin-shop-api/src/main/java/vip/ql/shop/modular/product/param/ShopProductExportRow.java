/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品维护ExportRow
 */
@Getter
@Setter
public class ShopProductExportRow {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("分类ID")
    private Long categoryId;

    @ExcelProperty("分类名称")
    private String categoryName;

    @ExcelProperty("商品名称")
    private String productName;

    @ExcelProperty("商品编码")
    private String productCode;

    @ExcelProperty("商品简介")
    private String summary;

    @ExcelProperty("品牌ID")
    private Long brandId;

    @ExcelProperty("品牌名称")
    private String brandName;

    @ExcelProperty("商品主图")
    private String mainImage;

    @ExcelProperty("商品视频")
    private String videoUrl;

    @ExcelProperty("默认首购价")
    private BigDecimal firstPrice;

    @ExcelProperty("默认复购价")
    private BigDecimal repurchasePrice;

    @ExcelProperty("默认标准价")
    private BigDecimal standardPrice;

    @ExcelProperty("默认结算价")
    private BigDecimal costPrice;

    @ExcelProperty("重量kg")
    private BigDecimal weight;

    @ExcelProperty("体积m3")
    private BigDecimal volume;

    @ExcelProperty("最低权益等级")
    private String minBenefitLevel;

    @ExcelProperty("是否会员权益商品")
    private String memberBenefitEnabledLabel;

    @ExcelProperty("禁止支付方式")
    private String bannedPayMethods;

    @ExcelProperty("赠送盟主名额")
    private Integer giftPromoterQuota;

    @ExcelProperty("赠送配送站名额")
    private Integer giftStationQuota;

    @ExcelProperty("允许代付")
    private String allowProxyPayLabel;

    @ExcelProperty("允许代抽")
    private String proxyPayLotteryLabel;

    @ExcelProperty("总库存")
    private Integer stock;

    @ExcelProperty("销量")
    private Integer sales;

    @ExcelProperty("收藏数")
    private Integer favoriteCount;

    @ExcelProperty("商品评分")
    private BigDecimal productScore;

    @ExcelProperty("物流评分")
    private BigDecimal logisticsScore;

    @ExcelProperty("客服评分")
    private BigDecimal serviceScore;

    @ExcelProperty("评论总数")
    private Integer commentCount;

    @ExcelProperty("销售总数")
    private Integer saleCount;

    @ExcelProperty("排序")
    private Integer sortCode;

    @ExcelProperty("热门推荐")
    private String isHotLabel;

    @ExcelProperty("新品")
    private String isNewLabel;

    @ExcelProperty("上架状态")
    private String statusLabel;

    @ExcelProperty("参与云仓体系")
    private String allowCloudStockLabel;

    @ExcelProperty("允许售后")
    private String allowAfterSaleLabel;

    @ExcelProperty("允许取消")
    private String allowCancelLabel;

    @ExcelProperty("前置完成商品ID")
    private Long requirePurchasedProductId;

    @ExcelProperty("互斥完成商品ID")
    private Long excludeIfPurchasedProductId;

    @ExcelProperty("起购数量")
    private Integer minBuyQty;

    @ExcelProperty("限购数量")
    private Integer maxBuyQty;

    @ExcelProperty("服务保障")
    private String serviceGuaranteeLabel;

    @ExcelProperty("适用门店")
    private String applyStoreLabel;

    @ExcelProperty("配送方式")
    private String deliveryModeLabel;

    @ExcelProperty("供应商ID")
    private Long supplierId;

    @ExcelProperty("供应商名称")
    private String supplierName;

    @ExcelProperty("商品来源")
    private String addSourceLabel;

    @ExcelProperty("商品描述")
    private String description;

    @ExcelProperty("默认规格ID")
    private Long defaultSkuId;

    @ExcelProperty("创建时间")
    private Date createTime;
}
