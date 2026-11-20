/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 经营驾驶舱角色收益项
 **/
@Getter
@Setter
public class BizDashboardRoleRevenueItemResult {

    @Schema(description = "角色名称")
    private String name;

    @Schema(description = "分润金额")
    private BigDecimal amount;
}
