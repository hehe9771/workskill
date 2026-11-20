/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.rechargefund.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 会员充值金流水
 */
@Getter
@Setter
@TableName("member_recharge_fund_log")
public class MemberRechargeFundLog extends CommonEntity {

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

    @Schema(description = "变动前充值金")
    @TableField(exist = false)
    private BigDecimal beforeRechargeCredit;

    @Schema(description = "变动后充值金")
    private BigDecimal afterRechargeCredit;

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

    @Schema(description = "幂等业务ID")
    private String bizId;
}
