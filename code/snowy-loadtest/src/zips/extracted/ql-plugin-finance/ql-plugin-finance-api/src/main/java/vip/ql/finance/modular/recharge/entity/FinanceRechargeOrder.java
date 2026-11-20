/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recharge.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 余额充值单实体
 */
@Getter
@Setter
@TableName("finance_recharge_order")
public class FinanceRechargeOrder extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "C端用户ID")
    private Long userId;

    @Schema(description = "充值金额")
    private BigDecimal amount;

    @Schema(description = "支付状态 10未付20已付")
    private String payStatus;

    @Schema(description = "支付商户单号")
    private String payTradeNo;

    @Schema(description = "充值单号")
    private String orderNo;

    @Schema(description = "支付方式 PAY_METHOD")
    private String payMethod;

    @Schema(description = "方向 INCREASE/DECREASE")
    private String direction;

    @Schema(description = "BALANCE/RECHARGE_CREDIT，空视为余额")
    private String assetType;

    @Schema(description = "用户ID")
    @TableField(exist = false)
    private Integer cid;

    @Schema(description = "账号")
    @TableField(exist = false)
    private String account;

    @Schema(description = "昵称")
    @TableField(exist = false)
    private String userName;

    @Schema(description = "充值后金额")
    @TableField(exist = false)
    private BigDecimal balanceAfter;

    @Schema(description = "备注")
    @TableField(exist = false)
    private String remark;
}
