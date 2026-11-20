/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户编码校验只回编码和姓名。
 */
@Getter
@Setter
public class ShopMeetingClientMemberResult {

    @Schema(description = "用户编码")
    private Integer userCode;

    @Schema(description = "姓名")
    private String name;
}
