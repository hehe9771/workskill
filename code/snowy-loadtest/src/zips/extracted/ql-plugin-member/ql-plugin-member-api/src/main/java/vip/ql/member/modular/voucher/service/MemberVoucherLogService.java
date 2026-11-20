/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.voucher.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.member.modular.voucher.entity.MemberVoucherLog;
import vip.ql.member.modular.voucher.param.MemberVoucherLogPageParam;

import java.math.BigDecimal;

/**
 * 会员抵扣券流水Service
 *
 * @author lyq
 */
public interface MemberVoucherLogService extends IService<MemberVoucherLog> {

    void appendLog(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                   BigDecimal afterBalance, String description, String remark, Long orderId,
                   String orderNo, Long productId, Long refundId);

    void appendLog(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                   BigDecimal afterBalance, String description, String remark, Long orderId,
                   String orderNo, Long productId, Long refundId, String payMethod);

    boolean existsGrant(Long orderId, Long productId);

    boolean existsOrderRefund(Long orderId);

    boolean existsSceneForOrder(Long orderId, String scene);

    /** 把该订单指定场景的未删除流水作废，返回作废条数。作废后 existsSceneForOrder 不再命中。 */
    int voidSceneForOrder(Long orderId, String scene);

    boolean existsRefundRestore(Long refundId);

    boolean existsClawback(Long refundId, Long productId);

    Page<MemberVoucherLog> clientPage(Long userId, MemberVoucherLogPageParam pageParam);

    Page<MemberVoucherLog> page(MemberVoucherLogPageParam pageParam);

    /**
     * 该订单 ORDER_GRANT 金额合计（退款扣回用）
     */
    BigDecimal sumGrantedAmount(Long orderId);
}
