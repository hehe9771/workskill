/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 礼品卡改状态参数
 **/
@Getter
@Setter
public class MarketingGiftcardChangeStatusParam {

    @NotNull(message = "id不能为空")
    private Long id;

    @NotBlank(message = "状态不能为空")
    private String status;
}
