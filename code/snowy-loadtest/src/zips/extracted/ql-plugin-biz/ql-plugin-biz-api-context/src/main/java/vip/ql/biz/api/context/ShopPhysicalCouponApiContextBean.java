/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.api.context;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import vip.ql.biz.feign.ShopPhysicalCouponFeign;
import vip.ql.shop.api.ShopPhysicalCouponApi;

@Component
@Primary
@RequiredArgsConstructor
@ConditionalOnMissingBean(name = "shopPhysicalCouponApiProvider")
public class ShopPhysicalCouponApiContextBean implements ShopPhysicalCouponApi {

    private final ShopPhysicalCouponFeign shopPhysicalCouponFeign;

    @Override
    public void issueByTemplate(Long orderId, Long templateId, int quantity, String sourceBindingId) {
        shopPhysicalCouponFeign.issueByTemplate(orderId, templateId, quantity, sourceBindingId);
    }

    @Override
    public void issueToUser(Long userId, Long templateId, int qty) {
        shopPhysicalCouponFeign.issueToUser(userId, templateId, qty);
    }

    @Override
    public void revokeHolding(Long userId, Long templateId, int qty) {
        shopPhysicalCouponFeign.revokeHolding(userId, templateId, qty);
    }
}
