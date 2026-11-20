/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 培训会议占座。不软删，也没有租户列。释放时物理删除。
 **/
@Getter
@Setter
@TableName("shop_meeting_hold")
public class ShopMeetingHold {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "会议ID")
    private Long meetingId;

    @Schema(description = "参会会员ID")
    private Long memberId;

    @Schema(description = "报名单ID")
    private Long signupId;

    @Schema(description = "参会人ID")
    private Long attendeeId;

    @Schema(description = "占座时间")
    private Date createTime;
}
