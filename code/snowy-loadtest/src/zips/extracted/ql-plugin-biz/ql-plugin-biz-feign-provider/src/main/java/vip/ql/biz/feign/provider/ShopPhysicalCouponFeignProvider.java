/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.feign.provider;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.biz.feign.ShopPhysicalCouponFeign;
import vip.ql.shop.api.ShopPhysicalCouponApi;

/**
 * 实物券写操作 Feign 服务端（部署于 ql-biz-app）。
 */
@RestController
public class ShopPhysicalCouponFeignProvider implements ShopPhysicalCouponFeign {

    @Resource(name = "shopPhysicalCouponApiProvider")
    private ShopPhysicalCouponApi shopPhysicalCouponApi;

    @Override
    public void issueByTemplate(Long orderId, Long templateId, int quantity, String sourceBindingId) {
        shopPhysicalCouponApi.issueByTemplate(orderId, templateId, quantity, sourceBindingId);
    }

    @Override
    public void issueToUser(Long userId, Long templateId, int qty) {
        shopPhysicalCouponApi.issueToUser(userId, templateId, qty);
    }

    @Override
    public void revokeHolding(Long userId, Long templateId, int qty) {
        shopPhysicalCouponApi.revokeHolding(userId, templateId, qty);
    }
}
