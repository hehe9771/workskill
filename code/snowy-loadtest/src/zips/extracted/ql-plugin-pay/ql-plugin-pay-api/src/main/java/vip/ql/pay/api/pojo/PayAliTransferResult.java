/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.api.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 支付宝单笔转账结果
 */
@Getter
@Setter
public class PayAliTransferResult {

    @Schema(description = "商家侧唯一订单号")
    private String outBizNo;

    @Schema(description = "支付宝转账单据号")
    private String orderId;

    @Schema(description = "支付宝支付资金流水号")
    private String payFundOrderId;

    @Schema(description = "转账状态")
    private String status;
}
