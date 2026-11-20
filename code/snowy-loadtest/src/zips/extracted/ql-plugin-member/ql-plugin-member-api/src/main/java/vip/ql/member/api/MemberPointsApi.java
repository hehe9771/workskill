/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api;

/**
 * 会员积分账本对外 API。订单/营销等跨插件只依赖本接口，禁止直接依赖 member-func 实现细节。
 *
 * @author lyq
 */
public interface MemberPointsApi {

    /**
     * 业务加积分。bizId 非空且 scene+bizId 已存在则跳过（幂等）。
     */
    void creditPoints(Long userId, int points, String scene, Long orderId, String orderNo, String bizId,
                      String remark);

    /**
     * 业务扣积分。strict=true 不足抛错；strict=false 尽力扣到 0。
     * bizId 非空且已存在则跳过并返回 0。返回实际扣减额（正数）。
     */
    int debitPoints(Long userId, int points, String scene, Long orderId, String orderNo, String bizId,
                    String remark, boolean strict);
}
