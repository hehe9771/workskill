/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.voucher.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 会员抵扣券流水
 */
@Getter
@Setter
@TableName("member_voucher_log")
public class MemberVoucherLog extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户编号")
    private Integer cid;

    @Schema(description = "场景")
    private String scene;

    @Schema(description = "变动金额")
    private BigDecimal amount;

    @Schema(description = "变动前复购券")
    @TableField(exist = false)
    private BigDecimal beforeVoucherBalance;

    @Schema(description = "变动后抵扣券余额")
    private BigDecimal afterVoucherBalance;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "支付方式 PAY_METHOD")
    private String payMethod;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "商品ID（发券）")
    private Long productId;

    @Schema(description = "退款单ID（扣回幂等）")
    private Long refundId;
}
