/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.physicalcoupon.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 实物券模板
 */
@Getter
@Setter
@TableName("shop_physical_coupon_template")
public class ShopPhysicalCouponTemplate extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "券种名称")
    private String couponName;

    @Schema(description = "面额单位")
    private String unit;

    @Schema(description = "绑定套餐商品ID")
    private Long productId;

    @TableField(exist = false)
    @Schema(description = "绑定套餐商品名称")
    private String productName;

    @Schema(description = "支付成功发放数量N")
    private Integer issueQty;

    @Schema(description = "状态 ENABLE/DISABLE")
    private String status;

    @Schema(description = "备注")
    private String remark;
}
