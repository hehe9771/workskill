/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.horn.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 云喇叭厂商账号。不回传密钥明文。
 */
@Getter
@Setter
public class ShopHornAccountResult {

    @Schema(description = "厂商账号")
    private String username;

    @Schema(description = "接口根地址")
    private String baseUrl;

    @Schema(description = "状态 ENABLE/DISABLE")
    private String status;

    @Schema(description = "是否已保存密钥")
    private Boolean secretConfigured;
}
