/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api;

import vip.ql.signin.api.result.SignInChanceDrawRecordResult;
import vip.ql.signin.api.result.SignInRules;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 签到红包对外部域的依赖端口（规则、余额入账、订单号查询）。
 * 实现侧：订单经 OrderApi；会员/财务经 Feign 调 ql-biz-app。
 *
 * @author lyq
 */
public interface SignInSupport {

    /** 读取红包/签到全局规则 */
    SignInRules getRules();

    /** 统计指定订单奖励流水条数（用于动态规则等订单窗口） */
    long countRewardLogs(Long userId, Long orderId, Date fromInclusive, Date toInclusive);

    /** 批量统计各订单奖励流水条数，不存在的订单不返回 */
    Map<Long, Long> countRewardLogsByOrderIds(
            Long userId, Collection<Long> orderIds, Date fromInclusive, Date toInclusive);

    /** 按签到包统计今日抽取次数；sign_package_id 为空的旧流水不计入 */
    long countRewardLogsByPackageId(Long userId, Long signPackageId, Date fromInclusive, Date toInclusive);

    /** 批量按签到包统计抽取次数 */
    Map<Long, Long> countRewardLogsByPackageIds(
            Long userId, Collection<Long> signPackageIds, Date fromInclusive, Date toInclusive);

    /** 查询指定订单奖励流水 */
    List<SignInChanceDrawRecordResult> listRewardLogs(Long userId, Long orderId);

    /** 查询指定签到包奖励流水 */
    List<SignInChanceDrawRecordResult> listRewardLogs(Long userId, Long orderId, Long signPackageId);

    /** 签到余额入账并写流水 */
    void creditBalance(Long userId, BigDecimal amount, Long orderId, String orderNo, Long signPackageId);

    /** 签到补贴券入账并写流水 */
    void creditRewardSubsidy(Long userId, BigDecimal amount, Long orderId, String orderNo, Long signPackageId);

    /** 签到佣金入账：PENDING alloc + 立即 settle */
    void creditRewardCommission(Long userId, BigDecimal amount, Long orderId, String orderNo,
                                Long signPackageId, Long productId, String identityTagSnapshot,
                                Integer experienceSeq);

    /**
     * 签到代金券入账（已废弃：抵扣券改由订单 timeBasis 一次性发放，签到不再入账）。
     * @deprecated 勿再调用；保留仅为兼容旧调用方，实现应为 no-op。
     */
    @Deprecated
    void creditVoucher(Long userId, BigDecimal amount);

    /** 读取会员角色 JSON；无角色返回 "[]" */
    String findRoleCodesJson(Long userId);

    /**
     * 用户抽奖名单一键覆盖：ALLOW / DENY / null（无行或覆盖为空则跟随身份）。
     */
    String findOneClickOverride(Long userId);

    /** 按订单 ID 查订单号，不存在返回 null */
    String findOrderNo(Long orderId);

    /** 批量按订单 ID 查订单号，不存在的订单不返回 */
    Map<Long, String> findOrderNos(Collection<Long> orderIds);
}
