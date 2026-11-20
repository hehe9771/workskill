/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;
import java.util.List;

/**
 * 秒杀商品实体
 **/
@Getter
@Setter
@TableName("marketing_seckill_product")
public class MarketingSeckillProduct extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "秒杀活动ID")
    private Long activityId;

    @Schema(description = "商城商品ID")
    private Long shopProductId;

    @Schema(description = "秒杀标题")
    private String seckillTitle;

    @Schema(description = "简介")
    private String seckillIntro;

    @Schema(description = "主图")
    private String mainImage;

    @Schema(description = "轮播图逗号分隔")
    private String sliderImages;

    @Schema(description = "详情")
    private String description;

    @Schema(description = "展示秒杀价")
    private BigDecimal seckillPrice;

    @Schema(description = "原价")
    private BigDecimal originalPrice;

    @Schema(description = "成本价")
    private BigDecimal costPrice;

    @Schema(description = "总库存")
    private Integer stock;

    @Schema(description = "销量")
    private Integer salesCount;

    @Schema(description = "限购总量0不限")
    private Integer totalLimit;

    @Schema(description = "单次限购0不限")
    private Integer singleBuyLimit;

    @Schema(description = "参与时段ID逗号分隔")
    private String timeSlotIds;

    @Schema(description = "上架状态 ON/OFF")
    private String listingStatus;

    @Schema(description = "是否热门 YES/NO")
    private String isHot;

    @Schema(description = "排序")
    private Integer sortCode;

    @TableField(exist = false)
    @Schema(description = "规格列表")
    private List<MarketingSeckillSku> skuList;

    @TableField(exist = false)
    @Schema(description = "活动名称")
    private String activityName;

    @TableField(exist = false)
    @Schema(description = "商城商品名称")
    private String shopProductName;

    @TableField(exist = false)
    @Schema(description = "参与时段ID列表")
    private List<Long> timeSlotIdList;
}
