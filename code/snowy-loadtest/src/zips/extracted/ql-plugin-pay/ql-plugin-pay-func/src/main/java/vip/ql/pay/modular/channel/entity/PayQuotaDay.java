/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 支付日额度账本
 */
@Getter
@Setter
@TableName("PAY_QUOTA_DAY")
public class PayQuotaDay extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户id")
    private String tenantId;

    @Schema(description = "统计日")
    private LocalDate statDate;

    @Schema(description = "额度范围类型 RULE|MERCHANT")
    private String scopeType;

    @Schema(description = "规则或商户ID")
    private Long scopeId;

    @Schema(description = "预占金额")
    private BigDecimal reservedAmount;

    @Schema(description = "已确认金额")
    private BigDecimal confirmedAmount;
}
