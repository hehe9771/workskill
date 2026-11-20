/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.referrerchange.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * C端按用户编码或手机号绑定/更改推荐人
 */
@Getter
@Setter
public class MemberReferrerKeywordParam {

    @NotBlank(message = "请输入用户编码或手机号")
    @Schema(description = "用户编码或手机号")
    private String keyword;
}
