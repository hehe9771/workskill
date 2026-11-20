/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 商品操作/审核日志
 */
@Getter
@Setter
@TableName("shop_product_audit_log")
public class ShopProductAuditLog extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "操作类型")
    private String actionType;

    @Schema(description = "操作描述")
    private String actionDesc;

    @Schema(description = "变更前状态")
    private String beforeStatus;

    @Schema(description = "变更后状态")
    private String afterStatus;

    @Schema(description = "操作人ID")
    private String operatorId;

    @Schema(description = "操作人名称")
    private String operatorName;

    @Schema(description = "备注")
    private String remark;
}
