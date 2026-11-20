/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.param;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 兑换卡商品保存参数
 **/
@Getter
@Setter
public class MarketingGiftcardProductSaveParam {

    @NotNull(message = "giftcardId不能为空")
    private Long giftcardId;

    @Valid
    private List<MarketingGiftcardProductParam> productList;
}
