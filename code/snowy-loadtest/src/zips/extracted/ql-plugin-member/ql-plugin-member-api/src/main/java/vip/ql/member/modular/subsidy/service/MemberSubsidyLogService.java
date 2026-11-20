/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.subsidy.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.member.modular.subsidy.entity.MemberSubsidyLog;
import vip.ql.member.modular.subsidy.param.MemberSubsidyLogPageParam;

import java.math.BigDecimal;
import java.util.List;

/**
 * 会员补贴券流水Service
 *
 * @author lyq
 */
public interface MemberSubsidyLogService extends IService<MemberSubsidyLog> {

    void appendLog(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                   BigDecimal afterBalance, String description, String remark, Long orderId,
                   String orderNo, Long productId, Long refundId, Long signPackageId);

    void appendLog(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                   BigDecimal afterBalance, String description, String remark, Long orderId,
                   String orderNo, Long productId, Long refundId, Long signPackageId, String payMethod);

    /** 带业务幂等键的流水。抽奖补贴券用它挡住超时重试。 */
    void appendLogWithBiz(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                          BigDecimal afterBalance, String description, String remark, Long orderId,
                          String orderNo, Long productId, Long refundId, Long signPackageId, String bizId);

    boolean existsRefund(Long refundId);

    /** 同一用户、场景、业务号已有补贴流水。 */
    boolean existsBiz(Long userId, String scene, String bizId);

    boolean existsSceneForOrder(Long orderId, String scene);

    /** 把该订单指定场景的未删除流水作废，返回作废条数。作废后 existsSceneForOrder 不再命中。 */
    int voidSceneForOrder(Long orderId, String scene);

    /**
     * 该订单指定场景金额合计（退款回补用 ORDER_REFUND）。
     */
    BigDecimal sumSceneAmount(Long orderId, String scene);

    Page<MemberSubsidyLog> page(MemberSubsidyLogPageParam pageParam);

    Page<MemberSubsidyLog> clientPage(Long userId, MemberSubsidyLogPageParam pageParam);

    BigDecimal sumIncomeAmount(Long userId);

    BigDecimal sumExpenseAmount(Long userId);

    /**
     * 充值记录要带上的补贴券增减条数。userIds 为 null 不限用户，空列表表示没有匹配用户。
     * 只含管理员调整和佣金转入，不含下单、签到和金额为 0 的流水。
     */
    long countForRecharge(List<Long> userIds, String orderNo);

    /**
     * 按创建时间倒序取补贴券增减，跨月表。语义同 {@link #countForRecharge}。
     */
    List<MemberSubsidyLog> listLatestForRecharge(List<Long> userIds, String orderNo, int limit);
}
