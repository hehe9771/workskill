/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.api.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 创建支付订单返回值
 *
 * @author yubaoshan
 **/
@Getter
@Setter
public class PayCreateResult {

    @Schema(description = "支付订单主键（pay_order 表 id）")
    private Long id;

    @Schema(description = "最终生效的商户订单号；业务方未传则为自动生成的值")
    private String outTradeNo;
}
