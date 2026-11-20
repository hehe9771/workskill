/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.api;

/**
 * 实物券写操作对外 API。招商进程经 Feign 调用 ql-biz-app。
 *
 * @author lyq
 */
public interface ShopPhysicalCouponApi {

    void issueByTemplate(Long orderId, Long templateId, int quantity, String sourceBindingId);

    void issueToUser(Long userId, Long templateId, int qty);

    void revokeHolding(Long userId, Long templateId, int qty);
}
