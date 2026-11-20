/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.commissionadjust.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 佣金补扣操作单实体
 */
@Getter
@Setter
@TableName("finance_commission_adjust")
public class FinanceCommissionAdjust extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "角色ID")
    private Long roleId;

    @Schema(description = "角色编码（BizRole.beneficiaryCode）")
    private String roleCode;

    @Schema(description = "方向 ADD/DEDUCT")
    private String direction;

    @Schema(description = "操作金额")
    private BigDecimal amount;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "分佣明细ID")
    private Long allocDetailId;

    @Schema(description = "角色账户变动金额")
    private BigDecimal roleAmount;

    @Schema(description = "会员余额扣减金额")
    private BigDecimal balanceAmount;

    @Schema(description = "欠款金额")
    private BigDecimal debtAmount;

    @Schema(description = "欠款单ID")
    private Long debtId;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "用户编号")
    @TableField(exist = false)
    private Integer cid;

    @Schema(description = "账号")
    @TableField(exist = false)
    private String account;

    @Schema(description = "用户名称")
    @TableField(exist = false)
    private String userName;

    @Schema(description = "角色账户区域（省市区拼接）")
    @TableField(exist = false)
    private String roleRegion;

    @Schema(description = "补扣后角色账户余额")
    @TableField(exist = false)
    private BigDecimal roleBalanceAfter;
}
