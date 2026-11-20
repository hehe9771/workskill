/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.service;

import vip.ql.shop.modular.meeting.param.ShopMeetingReserveCommand;
import vip.ql.shop.modular.meeting.result.ShopMeetingReserveResult;
import vip.ql.shop.modular.meeting.result.ShopMeetingSignupDetailResult;
import vip.ql.shop.modular.meeting.result.ShopMeetingSignupMineResult;

import java.util.List;
import java.util.Map;

/**
 * 会议报名占座。应付为 0 时直接确认，不创建订单。
 * 应付大于 0 时由提交服务创建订单后调用 attachOrder。
 **/
public interface ShopMeetingSignupService {

    ShopMeetingReserveResult reserve(ShopMeetingReserveCommand command);

    /**
     * 把虚拟订单和订单商品行写回报名单、参会人。同一事务内调用。
     */
    void attachOrder(Long signupId, Long orderId, String orderNo, Map<Long, Long> attendeeIdToOrderProductId);

    /**
     * 支付成功后把待支付报名改为已报名。没有报名单，或已经是已报名，直接返回。
     * 已关闭会抛异常。调用方在支付事务里必须接住，不能把购史带回滚。
     */
    void confirmByOrderId(Long orderId);

    /**
     * 未支付关单后释放占座：报名单改已关闭，参会人改已释放，删占座，并按实际删掉的行回减占用人数。
     * 已经关闭的不再减占用人数。
     */
    void releaseByOrderId(Long orderId);

    /**
     * 与 {@link #releaseByOrderId(Long)} 同一套释放。这张报名还没有订单时用它。
     */
    void releaseBySignupId(Long signupId);

    /** 这张订单是否挂了报名单。 */
    boolean isMeetingOrder(Long orderId);

    /**
     * 退款完成后按订单商品行释放参会人。部分退款只释放对上的人。整单退完再释放没有商品行的人。
     * 只改仍是占用中的人，并按实际删掉的占座回减人数。已经释放的不再减。
     * 全部参会人都已释放时，报名单改为已关闭；否则保持已报名。
     */
    void releaseByRefund(Long orderId, List<Long> orderProductIds, boolean fullyRefunded);

    /**
     * 后台取消报名。待支付走未支付关单，占座由关单释放。
     * 没有订单的已报名直接释放。已有订单的已报名拒绝，需先退款。
     */
    void cancel(Long signupId);

    ShopMeetingSignupDetailResult signupDetail(Long id, Long buyerUserId);

    List<ShopMeetingSignupMineResult> mine(Long buyerUserId);
}
