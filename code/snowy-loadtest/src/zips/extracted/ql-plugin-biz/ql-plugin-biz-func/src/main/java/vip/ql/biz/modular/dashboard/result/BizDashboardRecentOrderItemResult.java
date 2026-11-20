/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 经营驾驶舱近期订单项
 **/
@Getter
@Setter
public class BizDashboardRecentOrderItemResult {

    @Schema(description = "订单ID")
    private String id;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "买家")
    private String userName;

    @Schema(description = "实付金额")
    private BigDecimal payAmount;

    @Schema(description = "订单状态")
    private String orderStatus;

    @Schema(description = "订单状态标签")
    private String orderStatusLabel;

    @Schema(description = "创建时间")
    private Date createTime;
}
