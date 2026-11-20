/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.horn.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 云喇叭厂商账号保存。密钥留空表示不修改已保存的密钥。
 */
@Getter
@Setter
public class ShopHornAccountSaveParam {

    @Schema(description = "厂商账号")
    @NotBlank(message = "厂商账号不能为空")
    private String username;

    @Schema(description = "厂商签名密钥，留空不修改")
    private String secret;

    @Schema(description = "接口根地址")
    private String baseUrl;

    @Schema(description = "状态 ENABLE/DISABLE")
    private String status;
}
