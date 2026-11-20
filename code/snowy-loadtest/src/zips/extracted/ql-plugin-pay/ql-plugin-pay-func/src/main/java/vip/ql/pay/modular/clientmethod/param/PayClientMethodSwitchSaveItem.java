/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.clientmethod.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * C端支付方式开关保存项。
 */
@Getter
@Setter
public class PayClientMethodSwitchSaveItem {

    @NotBlank(message = "支付方式不能为空")
    @Schema(description = "PAY_METHOD 编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String payMethod;

    @NotBlank(message = "支付场景不能为空")
    @Schema(description = "PAY_SCENE 编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String payScene;

    @NotNull(message = "启用状态不能为空")
    @Schema(description = "是否启用", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean enabled;
}
