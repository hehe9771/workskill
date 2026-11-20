/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.coupon.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * C端用户简要信息
 **/
@Getter
@Setter
public class MarketingClientUserResult {

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "头像")
    private String userAvatar;

    @Schema(description = "手机号")
    private String phone;
}
