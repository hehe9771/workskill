/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.group.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 拼团规格实体
 **/
@Getter
@Setter
@TableName("marketing_group_sku")
public class MarketingGroupSku extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "拼团活动ID")
    private Long activityId;

    @Schema(description = "商城SKU ID")
    private Long shopSkuId;

    @Schema(description = "规格描述")
    private String specDesc;

    @Schema(description = "规格图片")
    private String skuImage;

    @Schema(description = "成本价")
    private BigDecimal costPrice;

    @Schema(description = "日常售价")
    private BigDecimal regularPrice;

    @Schema(description = "拼团价")
    private BigDecimal groupPrice;

    @Schema(description = "库存")
    private Integer stock;

    @Schema(description = "限量")
    private Integer limitCount;

    @Schema(description = "重量")
    private BigDecimal weight;

    @Schema(description = "是否参与")
    private String enabled;

    @Schema(description = "排序")
    private Integer sortCode;
}
