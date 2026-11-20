/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

/**
 * 支付路由规则
 */
@Getter
@Setter
@TableName("PAY_ROUTE_RULE")
public class PayRouteRule extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户id")
    private String tenantId;

    @Schema(description = "规则编码")
    private String ruleCode;

    @Schema(description = "规则名称")
    private String ruleName;

    @Schema(description = "支付平台")
    private String payPlatform;

    @Schema(description = "插件编码")
    private String pluginCode;

    @Schema(description = "最小金额")
    private BigDecimal minAmount;

    @Schema(description = "最大金额")
    private BigDecimal maxAmount;

    @Schema(description = "支持场景 JSON")
    private String supportScenes;

    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    @Schema(description = "适用用户 NEW新用户 OLD老用户 空不限")
    private String userCohort;

    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    @Schema(description = "适用订单 EXPERIENCE体验单 NORMAL非体验单 空不限")
    private String orderKind;

    @Schema(description = "优先级，越大越优先")
    private Integer priority;

    @Schema(description = "手续费率(百分数)，如 0.6 表示 0.6%")
    private BigDecimal feeRate;

    @Schema(description = "时段规则类型 1全天 2指定时段 3工作日全天 5工作日指定时段")
    private Integer timeRuleType;

    @JsonFormat(pattern = "HH:mm:ss")
    @Schema(description = "开放开始时间")
    private LocalTime startTime;

    @JsonFormat(pattern = "HH:mm:ss")
    @Schema(description = "开放结束时间")
    private LocalTime endTime;

    @Schema(description = "工作日 1-7 逗号分隔")
    private String weekdays;

    @Schema(description = "通道日收款额度 NULL或<=0不限")
    private BigDecimal dailyQuota;

    @Schema(description = "子商户分发 1轮询 2权重 3随机")
    private Integer routeStrategy;

    @Schema(description = "状态 0禁用 1启用")
    private Integer status;

    @TableField(exist = false)
    @Schema(description = "绑定商户ID。传入则按该列表启用关联，未包含的已有关联改为禁用；不传则不改关联")
    private List<Long> merchantIds;
}
