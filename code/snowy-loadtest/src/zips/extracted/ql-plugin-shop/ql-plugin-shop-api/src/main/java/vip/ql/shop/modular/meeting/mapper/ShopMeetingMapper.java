/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import vip.ql.shop.modular.meeting.entity.ShopMeeting;

/**
 * 培训会议 Mapper
 **/
public interface ShopMeetingMapper extends BaseMapper<ShopMeeting> {

    @Update("""
            UPDATE shop_meeting
            SET occupied_count = occupied_count + #{count}
            WHERE id = #{id}
              AND delete_flag = 'NOT_DELETE'
              AND status = 'ON'
              AND (capacity IS NULL OR occupied_count + #{count} <= capacity)
            """)
    int occupy(@Param("id") Long id, @Param("count") int count);

    @Update("""
            UPDATE shop_meeting
            SET occupied_count = GREATEST(occupied_count - #{count}, 0)
            WHERE id = #{id}
              AND delete_flag = 'NOT_DELETE'
            """)
    int releaseOccupied(@Param("id") Long id, @Param("count") int count);

    @Select("""
            SELECT COUNT(*) FROM shop_meeting_signup
            WHERE meeting_id = #{meetingId}
              AND delete_flag = 'NOT_DELETE'
              AND status IN ('PENDING_PAY', 'CONFIRMED')
            """)
    long countBlockingSignup(@Param("meetingId") Long meetingId);
}
