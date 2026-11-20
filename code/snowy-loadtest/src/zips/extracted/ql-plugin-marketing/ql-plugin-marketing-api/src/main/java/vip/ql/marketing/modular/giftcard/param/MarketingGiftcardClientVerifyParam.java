/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.param;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * C端礼品卡校验参数
 **/
@Getter
@Setter
public class MarketingGiftcardClientVerifyParam {

    @NotBlank(message = "卡号不能为空")
    private String cardNumber;

    @NotBlank(message = "卡密不能为空")
    private String cardPassword;
}
