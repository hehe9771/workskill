/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.modular.user.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户修改签名图片参数
 *
 * @author yubaoshan
 **/
@Getter
@Setter
public class ClientUserSignatureParam {

    /** 签名图片base64编码 */
    @Schema(description = "signature")
    @NotBlank(message = "signature签名图片不能为空")
    private String signature;
}
