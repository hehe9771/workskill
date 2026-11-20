/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.birthday.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 生日有礼编辑参数
 **/
@Getter
@Setter
public class MarketingBirthdayGiftEditParam extends MarketingBirthdayGiftAddParam {

    @NotNull(message = "id不能为空")
    private Long id;
}
