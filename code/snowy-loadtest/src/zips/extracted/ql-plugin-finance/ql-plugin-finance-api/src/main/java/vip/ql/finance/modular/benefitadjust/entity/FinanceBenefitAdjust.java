/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.benefitadjust.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 权益调整单实体
 */
@Getter
@Setter
@TableName("finance_benefit_adjust")
public class FinanceBenefitAdjust extends CommonEntity {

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

    @Schema(description = "权益类型")
    private String benefitType;

    @Schema(description = "名额种类 PROMOTER/STATION")
    private String quotaKind;

    @Schema(description = "权益项ID")
    private Long itemId;

    @Schema(description = "权益项名称快照")
    private String itemName;

    @Schema(description = "绑定ID快照")
    private Long bindingId;

    @Schema(description = "方向 ADD/DEDUCT")
    private String direction;

    @Schema(description = "调整数量")
    private Integer qty;

    @Schema(description = "调整前数量")
    private Integer qtyBefore;

    @Schema(description = "调整后数量")
    private Integer qtyAfter;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "支付方式 WECHAT/ALIPAY/CASH/BANK/OFFLINE")
    private String payMethod;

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
}
