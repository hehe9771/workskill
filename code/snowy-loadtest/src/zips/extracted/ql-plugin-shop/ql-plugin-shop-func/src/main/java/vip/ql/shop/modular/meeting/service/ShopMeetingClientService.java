/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.service;

import vip.ql.shop.modular.meeting.result.ShopMeetingClientDetailResult;
import vip.ql.shop.modular.meeting.result.ShopMeetingClientListItem;
import vip.ql.shop.modular.meeting.result.ShopMeetingClientMemberResult;

import java.util.List;

/**
 * C 端会议详情和用户编码校验。
 */
public interface ShopMeetingClientService {

    ShopMeetingClientDetailResult detail(Long id, Long buyerUserId);

    ShopMeetingClientMemberResult member(String userCode);

    List<ShopMeetingClientListItem> listOpen();
}
