/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productperf.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 商城商品业绩Step
 */
@Getter
@Setter
@TableName("shop_product_perf_step")
public class ShopProductPerfStep extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "排序")
    private Integer sortCode;

    @Schema(description = "所需直推业绩")
    private BigDecimal requiredDirectPerf;

    @Schema(description = "可购买件数")
    private Integer quotaQty;
}
