/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.roleaccount.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 角色资金流水
 */
@Getter
@Setter
@TableName("finance_role_flow")
public class FinanceRoleFlow extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "角色ID")
    private Long roleId;

    @Schema(description = "账户ID")
    private Long accountId;

    @Schema(description = "场景")
    private String scene;

    @Schema(description = "历史场景号，签到佣金为6")
    private Integer legacyScene;

    @Schema(description = "变动金额")
    private BigDecimal amount;

    @Schema(description = "变动前余额")
    private BigDecimal beforeBalance;

    @Schema(description = "变动后余额")
    private BigDecimal afterBalance;

    @Schema(description = "业务类型")
    private String bizType;

    @Schema(description = "业务ID")
    private String bizId;

    @Schema(description = "备注")
    private String remark;

    /** 门户展示用，不落库。分佣流水对应的订单编号。 */
    @TableField(exist = false)
    private String orderNo;

    /** 门户展示用，不落库。分佣流水对应的商品名称。 */
    @TableField(exist = false)
    private String productName;

    /** 门户展示用，不落库。该商品行的购买金额。 */
    @TableField(exist = false)
    private BigDecimal purchasePrice;

    /** 门户展示用，不落库。汇总到服务商时标明佣金来源角色。 */
    @TableField(exist = false)
    private String sourceRoleName;

    /** 门户和收支明细展示用，不落库。佣金提现打到的户名。 */
    @TableField(exist = false)
    private String payeeAccountName;
}
