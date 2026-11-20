/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.shop.modular.meeting.entity.ShopMeeting;
import vip.ql.shop.modular.meeting.param.ShopMeetingAddParam;
import vip.ql.shop.modular.meeting.param.ShopMeetingEditParam;
import vip.ql.shop.modular.meeting.param.ShopMeetingIdParam;
import vip.ql.shop.modular.meeting.param.ShopMeetingPageParam;

import java.io.Serializable;
import java.util.List;

/**
 * 培训会议后台服务
 **/
public interface ShopMeetingService extends IService<ShopMeeting> {

    Page<ShopMeeting> page(ShopMeetingPageParam pageParam);

    void add(ShopMeetingAddParam addParam);

    void edit(ShopMeetingEditParam editParam);

    void delete(List<ShopMeetingIdParam> idParamList);

    ShopMeeting detail(ShopMeetingIdParam idParam);

    ShopMeeting queryEntity(Serializable id);
}
