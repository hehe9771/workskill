/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.mapper;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import vip.ql.shop.modular.meeting.entity.ShopMeetingHold;

/**
 * 培训会议占座。表上没有 tenant_id，写入时跳过租户行。
 **/
public interface ShopMeetingHoldMapper extends BaseMapper<ShopMeetingHold> {

    @InterceptorIgnore(tenantLine = "true")
    @Insert("""
            INSERT INTO shop_meeting_hold (id, meeting_id, member_id, signup_id, attendee_id, create_time)
            VALUES (#{id}, #{meetingId}, #{memberId}, #{signupId}, #{attendeeId}, #{createTime})
            """)
    int insertHold(ShopMeetingHold hold);

    /** 物理删除本次占座，返回实际删掉的行数。表上没有租户列。 */
    @InterceptorIgnore(tenantLine = "true")
    @Delete("DELETE FROM shop_meeting_hold WHERE signup_id = #{signupId}")
    int deleteBySignupId(@Param("signupId") Long signupId);

    /** 物理删除一名参会人的占座，返回实际删掉的行数。表上没有租户列。 */
    @InterceptorIgnore(tenantLine = "true")
    @Delete("DELETE FROM shop_meeting_hold WHERE attendee_id = #{attendeeId}")
    int deleteByAttendeeId(@Param("attendeeId") Long attendeeId);
}
