/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 秒杀订单关联实体
 **/
@Getter
@Setter
@TableName("marketing_seckill_order")
public class MarketingSeckillOrder extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "商城订单ID")
    private Long orderId;

    @Schema(description = "买家用户ID")
    private Long userId;

    @Schema(description = "秒杀活动ID")
    private Long activityId;

    @Schema(description = "秒杀商品ID")
    private Long seckillProductId;

    @Schema(description = "秒杀规格ID")
    private Long seckillSkuId;

    @Schema(description = "商城SKU ID")
    private Long shopSkuId;

    @Schema(description = "购买数量")
    private Integer quantity;

    @Schema(description = "库存是否已回滚 YES/NO")
    private String stockRestored;
}
