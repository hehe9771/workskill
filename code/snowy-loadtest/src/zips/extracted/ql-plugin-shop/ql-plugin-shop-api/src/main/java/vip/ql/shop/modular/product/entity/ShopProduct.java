/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import org.dromara.core.trans.anno.Trans;
import org.dromara.core.trans.constant.TransType;
import vip.ql.common.pojo.CommonEntity;
import vip.ql.shop.modular.brand.entity.ShopBrand;
import vip.ql.shop.modular.productcategory.entity.ShopProductCategory;
import vip.ql.shop.modular.productimage.entity.ShopProductImage;
import vip.ql.shop.modular.productparam.entity.ShopProductParam;
import vip.ql.shop.modular.productperf.entity.ShopProductPerfStep;
import vip.ql.shop.modular.productspec.entity.ShopProductSpec;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;
import vip.ql.shop.modular.productbundle.entity.ShopProductBundleItem;
import vip.ql.shop.modular.product.result.ShopProductClientResult;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 商品维护实体
 *
 * @author 百花缭乱
 **/
@Getter
@Setter
@TableName("shop_product")
public class ShopProduct extends CommonEntity {

    /** 主键 */
    @TableId
    @Schema(description = "主键")
    private Long id;

    /** 2.0 商品号。空值表示还没有对照，不能拿雪花主键去填。 */
    @Schema(description = "2.0商品号")
    private Integer legacyProductId;

    /** 租户ID */
    @Schema(description = "租户ID")
    private String tenantId;

    /** 分类ID */
    @Schema(description = "分类ID")
    @Trans(type = TransType.SIMPLE, target = ShopProductCategory.class, fields = "categoryName", alias = "category", ref = "categoryName")
    private Long categoryId;

    /** 分类名称（翻译字段） */
    @Schema(description = "分类名称")
    @TableField(exist = false)
    private String categoryName;

    /** 商品名称 */
    @Schema(description = "商品名称")
    private String productName;

    /** 商品编码 */
    @Schema(description = "商品编码")
    private String productCode;

    /** 商品简介 */
    @Schema(description = "商品简介")
    private String summary;

    /** 品牌 */
    @Schema(description = "品牌")
    @Trans(type = TransType.SIMPLE, target = ShopBrand.class, fields = {"brandName", "brandLogo"}, refs = {"brandName", "brandLogo"})
    private Long brandId;

    /** 品牌名称（翻译字段） */
    @Schema(description = "品牌名称")
    @TableField(exist = false)
    private String brandName;

    /** 品牌logo（翻译字段） */
    @Schema(description = "品牌logo")
    @TableField(exist = false)
    private String brandLogo;

    /** 商品主图 */
    @Schema(description = "商品主图")
    private String mainImage;

    /** 购买弹窗背景图 */
    @Schema(description = "购买弹窗背景图")
    private String popupBgImage;

    /** 首单弹窗说明，留空时按体验规则自动生成 */
    @Schema(description = "首单弹窗说明")
    private String popupDesc;

    /** 复购弹窗说明，留空时使用默认复购文案 */
    @Schema(description = "复购弹窗说明")
    private String repurchasePopupDesc;

    /** 商品视频 */
    @Schema(description = "商品视频")
    private String videoUrl;

    /** 默认首购价（随默认规格同步更新） */
    @Schema(description = "默认首购价")
    private BigDecimal firstPrice;

    /** 默认复购价（随默认规格同步更新） */
    @Schema(description = "默认复购价")
    private BigDecimal repurchasePrice;

    @Schema(description = "默认标准价")
    private BigDecimal standardPrice;

    /** 默认结算价（随默认规格同步更新） */
    @Schema(description = "默认结算价")
    private BigDecimal costPrice;

    @Schema(description = "重量kg")
    private BigDecimal weight;

    @Schema(description = "体积m3")
    private BigDecimal volume;

    @Schema(description = "最低会员等级编码")
    private String minBenefitLevel;

    @Schema(description = "是否会员权益商品 Y/N，仅 Y 参与会员等级折扣")
    private String memberBenefitEnabled;

    @Schema(description = "禁止支付方式CSV")
    private String bannedPayMethods;

    @Schema(description = "赠送盟主名额（权益模板名额用尽后购买追加；已停写，改走权益绑定）")
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Integer giftPromoterQuota;

    @Schema(description = "赠送配送站名额（权益模板名额用尽后购买追加；已停写，改走权益绑定）")
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Integer giftStationQuota;

    @Schema(description = "允许自己支付Y/N，默认允许")
    private String allowSelfPay;

    @Schema(description = "允许代付Y/N")
    private String allowProxyPay;

    @Schema(description = "允许代抽Y/N")
    private String proxyPayLottery;

    @Schema(description = "允许代付的角色编码，逗号分隔；空不限制。USER=普通用户")
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String proxyPayRoles;

    @Schema(description = "代付允许的支付方式，逗号分隔。空表示微信、支付宝、余额、充值金，不能用券")
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String proxyPayMethods;

    @Schema(description = "允许阶段付Y/N，与代付分开")
    private String allowStagePay;

    @Schema(description = "阶段代付允许代抽Y/N")
    private String stagePayLottery;

    @Schema(description = "第一阶段代付比例%")
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Integer stage1Ratio;

    @Schema(description = "第一阶段允许的支付方式，逗号分隔")
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String stage1PayMethods;

    @Schema(description = "第二阶段代付比例%")
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Integer stage2Ratio;

    @Schema(description = "第二阶段允许的支付方式，逗号分隔")
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String stage2PayMethods;

    @Schema(description = "转增套餐 Y/N")
    private String isGiftPackage;

    @Schema(description = "启用购买业绩规则 Y/N")
    private String perfRuleEnabled;

    @Schema(description = "业绩统计时间模式 LONG_TERM/DAYS")
    private String perfTimeMode;

    @Schema(description = "业绩统计窗口天数")
    private Integer perfWindowDays;

    @Schema(description = "绑定购买业绩规则ID")
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Long perfRuleId;

    /** 总库存 */
    @Schema(description = "总库存")
    private Integer stock;

    /** 供应商待审的价格和库存。审核通过前不写到在售字段。 */
    @Schema(description = "待审价格库存快照")
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String pendingPriceStock;

    /** 销量 */
    @Schema(description = "销量")
    private Integer sales;

    /** 收藏数 */
    @Schema(description = "收藏数")
    private Integer favoriteCount;

    /** 商品评分均分 */
    @Schema(description = "商品评分均分")
    private BigDecimal productScore;

    /** 物流评分均分 */
    @Schema(description = "物流评分均分")
    private BigDecimal logisticsScore;

    /** 客服评分均分 */
    @Schema(description = "客服评分均分")
    private BigDecimal serviceScore;

    /** 评论总数 */
    @Schema(description = "评论总数")
    private Integer commentCount;

    /** 销售总数 */
    @Schema(description = "销售总数")
    private Integer saleCount;

    /** 排序 */
    @Schema(description = "排序")
    private Integer sortCode;

    /** 热门推荐 */
    @Schema(description = "热门推荐")
    private String isHot;

    /** 新品 */
    @Schema(description = "新品")
    private String isNew;

    /** 上架状态 */
    @Schema(description = "上架状态")
    private String status;

    @Schema(description = "参与云仓体系 Y/N")
    private String allowCloudStock;

    @Schema(description = "允许售后Y/N")
    private String allowAfterSale;

    @Schema(description = "允许取消Y/N")
    private String allowCancel;

    @Schema(description = "购买前必须已完成的商品ID")
    private Long requirePurchasedProductId;

    @Schema(description = "已完成则不能购买本商品的商品ID")
    private Long excludeIfPurchasedProductId;

    @Schema(description = "前置商品名称")
    @TableField(exist = false)
    private String requirePurchasedProductName;

    @Schema(description = "互斥商品名称")
    @TableField(exist = false)
    private String excludeIfPurchasedProductName;

    @Schema(description = "起购数量，空按1")
    private Integer minBuyQty;

    @Schema(description = "每人限购数量，空不限制")
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Integer maxBuyQty;

    @TableField(exist = false)
    @Schema(description = "功能标签ID")
    private List<Long> tagIds;

    @TableField(exist = false)
    @Schema(description = "功能标签名称")
    private List<String> tagNames;

    @Schema(description = "商品类型 WATER/NON_WATER/SPECIAL")
    private String productType;

    @Schema(description = "商品形态 SINGLE普通/BUNDLE套餐/VIRTUAL虚拟")
    private String productForm;

    @Schema(description = "每件商品含桶数（按桶分佣：数量×桶数）")
    private Integer barrelsPerItem;

    @Schema(description = "每件商品含箱数（按箱分佣：数量×箱数）")
    private Integer boxesPerItem;

    @Schema(description = "首单限购 Y/N")
    private String firstOrderLimit;

    @Schema(description = "首单红包 Y/N")
    private String firstOrderRedPacket;

    @Schema(description = "是否统一签到规则 Y/N")
    private String firstSignUnified;

    @Schema(description = "首单签到规则槽位")
    @TableField(exist = false)
    private List<ShopProductFirstSignRule> firstSignRules;

    @Schema(description = "体检消费 Y/N：支付成功非红包应付入体检抵用券")
    private String healthConsume;

    @Schema(description = "是否允许抵扣券抵扣 Y/N")
    private String allowVoucherDeduct;

    @Schema(description = "最大抵扣比例%(1-100)")
    private Integer maxVoucherDeductRatio;

    @Schema(description = "是否允许补贴券抵扣 Y/N")
    private String allowSubsidyDeduct;

    @Schema(description = "最大补贴券抵扣比例%(0-100)")
    private Integer maxSubsidyDeductRatio;

    @Schema(description = "余额最大抵扣比例%(0-100)，0 或空表示不限制，默认 50")
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Integer maxBalanceDeductRatio;

    @Schema(description = "充值金最大抵扣比例%(0-100)，0 或空表示不限制")
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Integer maxRechargeCreditDeductRatio;

    @Schema(description = "签到次数")
    private Integer signTimes;

    @Schema(description = "购买1件赠送积分，0=不赠")
    private Integer givePoints;

    @Schema(description = "红包余额比例%")
    private Integer balanceRatio;

    @Schema(description = "红包代金券比例%")
    private Integer voucherRatio;

    @Schema(description = "购买人群 ALL | SERVICE_ALLIANCE_ONLY(兼容) | beneficiaryCode逗号分隔")
    private String purchaseEligibility;

    /** C端展示：购买人群文案 */
    @Schema(description = "购买人群展示文案")
    @TableField(exist = false)
    private String purchaseCrowdLabel;

    /** C端：当前用户是否可购（未登录为 null） */
    @Schema(description = "当前用户是否可购")
    @TableField(exist = false)
    private Boolean purchaseAllowed;

    @Schema(description = "当前用户业绩规则剩余可买件数")
    @TableField(exist = false)
    private Integer perfRemainQty;

    @Schema(description = "下一档待解锁直推业绩")
    @TableField(exist = false)
    private BigDecimal perfNextThreshold;

    @Schema(description = "业绩规则不可购原因")
    @TableField(exist = false)
    private String perfBlockReason;

    @Schema(description = "需要盟主或服务商推荐 Y/N")
    private String requireReferrer;

    @Schema(description = "需要物流 Y/N")
    private String needLogistics;

    @Schema(description = "配置状态")
    private String configStatus;

    @Schema(description = "复购不限量 Y/N")
    private String repurchaseUnlimited;

    /** 服务保障 */
    @Schema(description = "服务保障")
    private String serviceGuarantee;

    /** 适用门店 */
    @Schema(description = "适用门店：ALL全部/PART部分/PLATFORM仅平台")
    private String applyStore;

    /** 配送方式 */
    @Schema(description = "配送方式，逗号分隔多选")
    private String deliveryMode;

    /** 运费模板ID */
    @Schema(description = "运费模板ID")
    private Long freightTemplateId;

    /** 供应商ID */
    @Schema(description = "供应商ID")
    private Long supplierId;

    /** 供应商名称（翻译字段） */
    @Schema(description = "供应商名称")
    @TableField(exist = false)
    private String supplierName;

    @Schema(description = "添加来源 PLATFORM/SUPPLIER")
    private String addSource;

    @Schema(description = "审核备注")
    private String auditRemark;

    @Schema(description = "审核时间")
    private Date auditTime;

    @Schema(description = "审核人")
    private String auditUser;

    /** 是否押金商品 */
    @Schema(description = "是否押金商品 Y/N")
    private String depositFlag;

    /** 单件押金金额 */
    @Schema(description = "单件押金金额")
    private BigDecimal depositAmount;

    /** 购买后授予角色类型ID */
    @Schema(description = "购买后授予角色类型ID")
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Long grantRoleTypeId;

    /** 购买后授予角色层级ID */
    @Schema(description = "购买后授予角色层级ID")
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Long grantRoleLevelId;

    @Schema(description = "是否参与首单体验 Y/N")
    private String firstExperienceEnabled;

    @Schema(description = "首单体验次数（用户+商品，默认1）")
    private Integer firstExperienceTimes;

    @Schema(description = "第一次购买这个商品时禁用的支付方式，逗号分隔")
    private String firstPayMethods;

    @Schema(description = "体验单现金支付比例% 0-100")
    private Integer firstCashPayRatio;

    @Schema(description = "前置抵扣账户，逗号分隔：SUBSIDY/VOUCHER/COUPON")
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String preDeductAccounts;

    @Schema(description = "服务商入账 BALANCE/SUBSIDY/COMMISSION")
    private String lotteryAccountProvider;

    @Schema(description = "盟主入账 BALANCE/SUBSIDY/COMMISSION")
    private String lotteryAccountLeader;

    @Schema(description = "普通用户入账 BALANCE/SUBSIDY/COMMISSION")
    private String lotteryAccountMember;

    @Schema(description = "首单体验分配规则ID(biz_allocation_rule)")
    private Long firstAllocRuleId;

    @Schema(description = "复购分配规则ID(biz_allocation_rule)")
    private Long repurchaseAllocRuleId;

    @Schema(description = "普通订单分配规则ID(不参与首单体验)")
    private Long defaultAllocRuleId;

    @Schema(description = "是否参与分佣 Y/N")
    private String participateCommission;

    /** 商品描述 */
    @Schema(description = "商品描述")
    private String description;

    /** 默认规格ID */
    @Schema(description = "默认规格ID")
    private Long defaultSkuId;

    /** SKU列表（详情填充） */
    @Schema(description = "SKU列表")
    @TableField(exist = false)
    private List<ShopProductSku> skuList;

    @Schema(description = "套餐组成列表")
    @TableField(exist = false)
    private List<ShopProductBundleItem> bundleItems;

    /** 参数列表（详情填充） */
    @Schema(description = "参数列表")
    @TableField(exist = false)
    private List<ShopProductParam> paramList;

    /** 商品图片列表（详情填充） */
    @Schema(description = "商品图片列表")
    @TableField(exist = false)
    private List<ShopProductImage> imageList;

    @Schema(description = "购买业绩规则档位")
    @TableField(exist = false)
    private List<ShopProductPerfStep> perfSteps;

    /** 规格组列表（详情填充） */
    @Schema(description = "规格组列表")
    @TableField(exist = false)
    private List<ShopProductSpec> specGroupList;

    /** C端：主图 URL 列表 */
    @Schema(description = "主图URL列表")
    @TableField(exist = false)
    private List<String> mainImages;

    /** C端：购买模式 FIRST / REPURCHASE */
    @Schema(description = "购买模式 FIRST/REPURCHASE")
    @TableField(exist = false)
    private String purchaseMode;

    /** C端：购买按钮文案 */
    @Schema(description = "购买按钮文案")
    @TableField(exist = false)
    private String buyButtonText;

    /** C端：弹窗标题 */
    @Schema(description = "弹窗标题")
    @TableField(exist = false)
    private String popupTitle;

    /** C端：弹窗商品名 */
    @Schema(description = "弹窗商品名")
    @TableField(exist = false)
    private String popupProductName;

    /** C端：弹窗正文行 */
    @Schema(description = "弹窗正文行")
    @TableField(exist = false)
    private List<String> popupLines;

    /** C端：首单体验提示 */
    @Schema(description = "首单体验提示")
    @TableField(exist = false)
    private ShopProductClientResult.FirstExperienceTip firstExperienceTip;
}
