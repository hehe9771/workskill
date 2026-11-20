/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.param;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * 占座入参。报名人由登录态写入，不接受客户端传入。
 **/
@Getter
@Setter
public class ShopMeetingReserveCommand {

    @Schema(description = "会议ID")
    private Long meetingId;

    @JsonIgnore
    @Schema(description = "报名人用户ID")
    private Long buyerUserId;

    @Schema(description = "参会人")
    private List<Attendee> attendees = new ArrayList<>();

    @Getter
    @Setter
    public static class Attendee {

        @Schema(description = "用户编码")
        private String userCode;

        @Schema(description = "电话")
        private String phone;

        @Schema(description = "MALE/FEMALE")
        private String gender;

        @Schema(description = "省地区ID")
        private String provinceId;

        @Schema(description = "市地区ID")
        private String cityId;

        @Schema(description = "区地区ID")
        private String districtId;

        @Schema(description = "省")
        private String provinceName;

        @Schema(description = "市")
        private String cityName;

        @Schema(description = "区")
        private String districtName;

        @Schema(description = "套餐规格ID，不选时为空")
        private Long skuId;
    }
}
