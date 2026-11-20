/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.physicalcoupon.provider;

import jakarta.annotation.Resource;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import vip.ql.order.api.OrderApi;
import vip.ql.order.modular.manage.entity.ShopOrder;
import vip.ql.shop.api.ShopPhysicalCouponApi;
import vip.ql.shop.modular.physicalcoupon.service.ShopPhysicalCouponService;

@Service("shopPhysicalCouponApiProvider")
@Primary
public class ShopPhysicalCouponApiProvider implements ShopPhysicalCouponApi {

    @Resource
    private ShopPhysicalCouponService shopPhysicalCouponService;
    @Resource
    private OrderApi orderApi;

    @Override
    public void issueByTemplate(Long orderId, Long templateId, int quantity, String sourceBindingId) {
        ShopOrder order = orderApi.getById(orderId);
        shopPhysicalCouponService.issueByTemplate(order, templateId, quantity, sourceBindingId);
    }

    @Override
    public void issueToUser(Long userId, Long templateId, int qty) {
        shopPhysicalCouponService.issueToUser(userId, templateId, qty);
    }

    @Override
    public void revokeHolding(Long userId, Long templateId, int qty) {
        shopPhysicalCouponService.revokeHolding(userId, templateId, qty);
    }
}
