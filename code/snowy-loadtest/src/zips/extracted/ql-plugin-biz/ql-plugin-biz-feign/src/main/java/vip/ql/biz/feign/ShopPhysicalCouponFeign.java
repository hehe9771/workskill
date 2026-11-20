/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.common.consts.FeignConstant;
import vip.ql.shop.api.ShopPhysicalCouponApi;

@FeignClient(name = FeignConstant.BIZ_APP, contextId = "ShopPhysicalCouponFeign", primary = false)
public interface ShopPhysicalCouponFeign extends ShopPhysicalCouponApi {

    @Override
    @PostMapping("/feign/biz/physicalCoupon/issueByTemplate")
    void issueByTemplate(@RequestParam(value = "orderId", required = false) Long orderId,
                         @RequestParam(value = "templateId", required = false) Long templateId,
                         @RequestParam("quantity") int quantity,
                         @RequestParam(value = "sourceBindingId", required = false) String sourceBindingId);

    @Override
    @PostMapping("/feign/biz/physicalCoupon/issueToUser")
    void issueToUser(@RequestParam(value = "userId", required = false) Long userId,
                     @RequestParam(value = "templateId", required = false) Long templateId,
                     @RequestParam("qty") int qty);

    @Override
    @PostMapping("/feign/biz/physicalCoupon/revokeHolding")
    void revokeHolding(@RequestParam(value = "userId", required = false) Long userId,
                       @RequestParam(value = "templateId", required = false) Long templateId,
                       @RequestParam("qty") int qty);
}
