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
 * 报名人查看自己的报名详情。
 **/
@Getter
@Setter
public class ShopMeetingSignupDetailResult {

    @Schema(description = "报名单ID")
    private Long id;

    @Schema(description = "报名编号")
    private String signupNo;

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

    @Schema(description = "会议ID")
    private Long meetingId;

    @Schema(description = "会议标题")
    private String title;

    @Schema(description = "封面")
    private String coverUrl;

    @Schema(description = "会议开始")
    private Date startTime;

    @Schema(description = "会议结束")
    private Date endTime;

    @Schema(description = "地点")
    private String location;

    @Schema(description = "参会人")
    private List<AttendeeItem> attendees = new ArrayList<>();

    @Getter
    @Setter
    public static class AttendeeItem {

        @Schema(description = "姓名")
        private String memberName;

        @Schema(description = "用户编码")
        private Integer userCode;

        @Schema(description = "电话")
        private String phone;

        @Schema(description = "MALE/FEMALE")
        private String gender;

        @Schema(description = "省")
        private String provinceName;

        @Schema(description = "市")
        private String cityName;

        @Schema(description = "区")
        private String districtName;

        @Schema(description = "套餐名称")
        private String productName;

        @Schema(description = "规格名")
        private String skuName;

        @Schema(description = "单价")
        private BigDecimal price;
    }
}
