/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.debt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 财务欠款实体
 */
@Getter
@Setter
@TableName("finance_debt")
public class FinanceDebt extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "欠款金额")
    private BigDecimal debtAmount;

    @Schema(description = "来源类型")
    private String sourceType;

    @Schema(description = "来源业务ID")
    private Long sourceId;

    @Schema(description = "状态 UNPAID/PAID")
    private String status;

    @Schema(description = "账号")
    @TableField(exist = false)
    private String account;

    @Schema(description = "用户名称")
    @TableField(exist = false)
    private String userName;
}
