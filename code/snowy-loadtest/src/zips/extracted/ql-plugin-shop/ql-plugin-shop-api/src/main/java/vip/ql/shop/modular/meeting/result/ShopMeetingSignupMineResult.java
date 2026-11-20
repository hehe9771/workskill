/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 当前会员的一张报名单。
 **/
@Getter
@Setter
public class ShopMeetingSignupMineResult {

    @Schema(description = "报名单ID")
    private Long id;

    @Schema(description = "报名编号")
    private String signupNo;

    @Schema(description = "会议ID")
    private Long meetingId;

    @Schema(description = "会议标题")
    private String meetingTitle;

    @Schema(description = "PENDING_PAY/CONFIRMED/CLOSED")
    private String status;

    @Schema(description = "状态文案")
    private String statusText;

    @Schema(description = "应付金额")
    private BigDecimal payAmount;

    @Schema(description = "参会人数")
    private Integer attendeeCount;

    @Schema(description = "报名时间")
    private Date createTime;

    @Schema(description = "报名人")
    private List<ShopMeetingSignupDetailResult.AttendeeItem> attendees = new ArrayList<>();
}
