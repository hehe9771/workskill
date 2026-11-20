/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 财务资金资金池Ie详情出参
 */
@Getter
@Setter
public class FinanceFundPoolIeDetailResult {

    @Schema(description = "流水类型：收入/支出")
    private String flowType;

    @Schema(description = "分类名")
    private String category;

    @Schema(description = "来源订单号")
    private String orderNo;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户编号（CID）")
    private Integer cid;

    @Schema(description = "用户名称")
    private String userName;

    @Schema(description = "收款户名，佣金提现使用")
    private String accountName;

    @Schema(description = "身份")
    private String identity;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "业务时间")
    private Date bizTime;

    @Schema(description = "状态")
    private String status;
}
