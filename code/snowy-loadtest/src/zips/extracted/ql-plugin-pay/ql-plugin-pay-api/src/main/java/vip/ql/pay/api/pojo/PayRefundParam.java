/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.api.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 退款参数
 *
 * @author yubaoshan
 **/
@Getter
@Setter
public class PayRefundParam {

    @Schema(description = "商户订单号")
    @NotBlank(message = "outTradeNo不能为空")
    private String outTradeNo;

    @Schema(description = "退款金额，单位元，字符串类型，如 0.01")
    @NotBlank(message = "refundAmount不能为空")
    private String refundAmount;

    @Schema(description = "渠道退款单号。同一笔业务退款重试必须传同一个值")
    private String outRefundNo;
}
