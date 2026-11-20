/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productparam.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.util.Date;

/**
 * 商品参数表实体
 *
 * @author 百花缭乱
 **/
@Getter
@Setter
@TableName("shop_product_param")
public class ShopProductParam extends CommonEntity {

    /** 主键 */
    @TableId
    @Schema(description = "主键")
    private Long id;

    /** 租户ID */
    @Schema(description = "租户ID")
    private String tenantId;

    /** 商品ID */
    @Schema(description = "商品ID")
    private Long productId;

    /** 参数名 */
    @Schema(description = "参数名")
    private String paramName;

    /** 参数值 */
    @Schema(description = "参数值")
    private String paramValue;

    /** 排序 */
    @Schema(description = "排序")
    private Integer sortCode;
}
