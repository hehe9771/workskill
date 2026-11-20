/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import vip.ql.shop.modular.meeting.entity.ShopMeetingAttendee;
import vip.ql.shop.modular.meeting.param.ShopMeetingAttendeePageParam;
import vip.ql.shop.modular.meeting.result.ShopMeetingAttendeeRow;

import java.io.IOException;

/**
 * 培训会议参会人
 **/
public interface ShopMeetingAttendeeService extends IService<ShopMeetingAttendee> {

    Page<ShopMeetingAttendeeRow> page(ShopMeetingAttendeePageParam pageParam);

    void export(Long meetingId, HttpServletResponse response) throws IOException;
}
