/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.risk.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;
import java.math.BigDecimal;

/**
 * 财务风控预警实体
 */
@Getter
@Setter
@TableName("finance_risk_alert")
public class FinanceRiskAlert extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "来源类型 WITHDRAW/TRANSFER/REVENUE")
    private String sourceType;

    @Schema(description = "来源业务ID")
    private Long sourceId;

    @Schema(description = "关联用户ID")
    private Long userId;

    @TableField(exist = false)
    @Schema(description = "用户编号（CID）")
    private Integer cid;

    @Schema(description = "风险等级 low/medium/high")
    private String level;

    @Schema(description = "预警标题")
    private String title;

    @Schema(description = "处置方式")
    private String disposal;

    @Schema(description = "状态 PENDING/HANDLED/IGNORED")
    private String status;

    @Schema(description = "规则编码")
    private String ruleCode;

    @Schema(description = "账号")
    @TableField(exist = false)
    private String account;

    @Schema(description = "用户名称")
    @TableField(exist = false)
    private String userName;

    @Schema(description = "用户身份")
    @TableField(exist = false)
    private String identityTagName;

    @Schema(description = "涉及金额")
    @TableField(exist = false)
    private BigDecimal involvedAmount;
}
