/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 秒杀规格实体
 **/
@Getter
@Setter
@TableName("marketing_seckill_sku")
public class MarketingSeckillSku extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "活动ID")
    private Long activityId;

    @Schema(description = "秒杀商品ID")
    private Long seckillProductId;

    @Schema(description = "商城SKU ID")
    private Long shopSkuId;

    @Schema(description = "规格描述")
    private String specDesc;

    @Schema(description = "规格图")
    private String skuImage;

    @Schema(description = "秒杀价")
    private BigDecimal seckillPrice;

    @Schema(description = "原价")
    private BigDecimal originalPrice;

    @Schema(description = "库存")
    private Integer stock;

    @Schema(description = "销量")
    private Integer salesCount;

    @Schema(description = "是否启用 YES/NO")
    private String enabled;

    @Schema(description = "排序")
    private Integer sortCode;
}
