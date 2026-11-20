/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.refundfund.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.member.modular.refundfund.entity.MemberRefundFundLog;
import vip.ql.member.modular.refundfund.param.MemberRefundFundLogPageParam;

import java.math.BigDecimal;
import java.util.List;

/**
 * 会员退款金流水Service
 *
 * @author lyq
 */
public interface MemberRefundFundLogService extends IService<MemberRefundFundLog> {

    void appendLog(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                   BigDecimal afterRefundCredit, String description, String remark, Long orderId,
                   String orderNo, String bizId);

    void appendLog(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                   BigDecimal afterRefundCredit, String description, String remark, Long orderId,
                   String orderNo, String bizId, String payMethod);

    boolean exists(String scene, String bizId);

    Page<MemberRefundFundLog> clientPage(Long userId, MemberRefundFundLogPageParam pageParam);

    Page<MemberRefundFundLog> page(MemberRefundFundLogPageParam pageParam);

    /**
     * 充值记录要带上的退款金增减条数。userIds 为 null 不限用户，空列表表示没有匹配用户。
     * 不含提现确认和金额为 0 的流水。
     */
    long countForRecharge(List<Long> userIds, String orderNo);

    /**
     * 按创建时间倒序取退款金增减，跨月表。语义同 {@link #countForRecharge}。
     */
    List<MemberRefundFundLog> listLatestForRecharge(List<Long> userIds, String orderNo, int limit);
}
