/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.agentdeposit.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 区域代理订金管理分页参数
 */
@Getter
@Setter
public class FinanceAgentDepositPageParam {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户姓名（模糊）")
    private String userName;

    @Schema(description = "业务单号（模糊）")
    private String orderNo;

    @Schema(description = "状态 wait_finance/rejected/closed 等")
    private String status;

    @Schema(description = "财务确认状态 none/confirmed/refunded")
    private String financeConfirmStatus;

    @Schema(description = "退款状态 none/pending/done")
    private String refundStatus;

    @Schema(description = "代理级别 beneficiaryCode agentProvince/agentCity/agentDistrict")
    private String beneficiaryCode;

    @Schema(description = "省")
    private String province;

    @Schema(description = "市")
    private String city;

    @Schema(description = "区")
    private String district;
}
