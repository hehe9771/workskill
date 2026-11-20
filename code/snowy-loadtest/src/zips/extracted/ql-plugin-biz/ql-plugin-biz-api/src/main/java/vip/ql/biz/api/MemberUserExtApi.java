/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.api;

/**
 * 会员扩展Api
 * <p>
 * 供认证/注册等跨服务场景调用，完成会员扩展初始化与推荐人绑定。
 *
 * @author lyq
 **/
public interface MemberUserExtApi {

    /**
     * 注册时初始化会员扩展（member_user_ext）
     *
     * @param userId   会员用户ID
     * @param tenantId 租户ID，可为空
     **/
    void initOnRegister(String userId, String tenantId);

    /**
     * 客户端用户删除后，扣减注册用户统计。
     *
     * @param count 删除人数（已删除的有效用户数）
     */
    void onClientUsersDeleted(int count);

    /**
     * 注册时绑定推荐人（写入 agent_user / 推荐关系）
     *
     * @param userId       新注册会员用户ID
     * @param parentUserId 推荐人用户ID
     **/
    void bindReferrerOnRegister(String userId, String parentUserId);

    void consumeBalanceForOrder(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo, String remark);

    void refundBalanceForOrder(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo, String remark);

    void refundBalanceForOrder(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo, String remark, String bizId);
}
