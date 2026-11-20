package vip.ql.shop.modular.meeting.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * C 端可报名的会议。
 */
@Getter
@Setter
public class ShopMeetingClientListItem {

    @Schema(description = "会议ID")
    private Long id;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "封面")
    private String coverUrl;

    @Schema(description = "地点")
    private String location;

    @Schema(description = "开始时间")
    private Date startTime;

    @Schema(description = "结束时间")
    private Date endTime;
}
