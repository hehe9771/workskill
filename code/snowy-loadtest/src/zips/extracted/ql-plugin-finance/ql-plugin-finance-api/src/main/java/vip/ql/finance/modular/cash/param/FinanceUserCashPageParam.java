/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 提现申请分页参数
 */
@Getter
@Setter
public class FinanceUserCashPageParam {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户账号（模糊匹配）")
    private String account;

    @Schema(description = "资产类型 BALANCE/COMMISSION/REFUND_CREDIT/RECHARGE_CREDIT/CASH_EARNINGS")
    private String assetType;

    @Schema(description = "收款账号（模糊匹配）")
    private String payeeAccountNo;

    @Schema(description = "收款户名（模糊匹配）")
    private String payeeAccountName;

    @Schema(description = "审核状态")
    private String applyStatus;

    @Schema(description = "打款状态")
    private String payStatus;

    @Schema(description = "身份标签")
    private String identityTag;

    @Schema(description = "收款类型 bank/alipay/wechat")
    private String payeeType;

    @Schema(description = "省份")
    private String regionProvince;

    @Schema(description = "城市")
    private String regionCity;

    @Schema(description = "申请开始时间 yyyy-MM-dd HH:mm:ss")
    private String createTimeStart;

    @Schema(description = "申请结束时间 yyyy-MM-dd HH:mm:ss")
    private String createTimeEnd;
}
