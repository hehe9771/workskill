/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting;

import java.util.ArrayList;
import java.util.List;

/**
 * 退款释放哪些参会人。纯规则，不访问数据库。
 * 商品行列表非空时，只放对上订单商品行的人；整单退完再放没有商品行的人。
 * 整单退完且商品行列表为 null 或空时，放全部参会人。部分退且列表为空时不放任何人。
 */
public final class MeetingRefundReleaseRules {

    private MeetingRefundReleaseRules() {
    }

    public record Attendee(Long id, Long orderProductId) {
    }

    public static List<Long> attendeeIds(List<Attendee> attendees, List<Long> orderProductIds, boolean fullyRefunded) {
        if (attendees == null || attendees.isEmpty()) {
            return List.of();
        }
        List<Long> productIds = orderProductIds == null ? List.of() : orderProductIds;
        boolean releaseAll = fullyRefunded && productIds.isEmpty();
        List<Long> released = new ArrayList<>();
        for (Attendee attendee : attendees) {
            if (attendee == null || attendee.id() == null) {
                continue;
            }
            if (releaseAll) {
                released.add(attendee.id());
                continue;
            }
            Long productId = attendee.orderProductId();
            boolean matched = productId != null && productIds.contains(productId);
            boolean noProduct = productId == null && fullyRefunded;
            if (matched || noProduct) {
                released.add(attendee.id());
            }
        }
        return released;
    }
}
