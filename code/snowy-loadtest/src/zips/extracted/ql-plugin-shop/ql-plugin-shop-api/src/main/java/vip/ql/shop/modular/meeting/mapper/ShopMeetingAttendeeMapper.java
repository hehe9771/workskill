/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import vip.ql.shop.modular.meeting.entity.ShopMeetingAttendee;
import vip.ql.shop.modular.meeting.result.ShopMeetingAttendeeRow;

import java.util.List;

/**
 * 培训会议参会人 Mapper
 **/
public interface ShopMeetingAttendeeMapper extends BaseMapper<ShopMeetingAttendee> {

    Page<ShopMeetingAttendeeRow> selectConfirmedPage(IPage<ShopMeetingAttendeeRow> page,
                                                      @Param("meetingId") Long meetingId,
                                                      @Param("userCode") Integer userCode,
                                                      @Param("phoneCipher") String phoneCipher);

    List<ShopMeetingAttendeeRow> selectConfirmedList(@Param("meetingId") Long meetingId);
}
