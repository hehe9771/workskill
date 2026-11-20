/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 参会人分页参数
 **/
@Getter
@Setter
public class ShopMeetingAttendeePageParam {

    @Schema(description = "会议ID")
    private Long meetingId;

    @Schema(description = "参会人用户编码")
    private String userCode;

    @Schema(description = "电话，明文")
    private String phone;
}
