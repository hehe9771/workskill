/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.param.MemberUserAdjustBalanceParam;
import vip.ql.member.modular.user.param.MemberUserAdjustPointsParam;
import vip.ql.member.modular.user.param.MemberUserBatchUpdateParam;
import vip.ql.member.modular.user.param.MemberUserEditBasicParam;
import vip.ql.member.modular.user.param.MemberUserIdParam;
import vip.ql.member.modular.user.param.MemberUserResetPasswordParam;
import vip.ql.member.modular.user.param.MemberUserUpdateRemarkParam;
import vip.ql.member.modular.user.param.MemberUserUpdateRoleParam;
import vip.ql.member.modular.user.result.MemberClientProfileResult;

/**
 * 会员扩展Service
 *
 * @author lyq
 */
public interface MemberUserExtService extends IService<MemberUserExt> {

    MemberUserExt ensureExt(Long userId, String tenantId);

    void initOnRegister(Long userId, String tenantId);

    /** 客户端批量删除用户后扣减注册统计 */
    void onClientUsersDeleted(int count);

    void bindReferrerOnRegister(Long userId, Long parentUserId);

    MemberClientProfileResult getProfile(Long userId);

    void adjustBalance(MemberUserAdjustBalanceParam param);

    /**
     * 佣金扣减级联：扣会员余额并写负向 ADJUST 流水（描述「管理员调整」）。CAS 失败抛「余额不足」。
     */
    void debitBalanceAdjust(Long userId, java.math.BigDecimal amount, String remark, Long orderId, String orderNo);

    /**
     * 订单余额支付扣款（member_user_ext.balance），写 CONSUME 流水。
     */
    void consumeBalanceForOrder(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo, String remark);

    /**
     * 订单签到抵扣券支付扣款（member_user_ext.voucher_balance）。与体检券入口分离。写 ORDER_PAY 流水。
     */
    void consumeVoucherForOrder(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo, String remark);

    void freezeVoucher(Long userId, java.math.BigDecimal amount, String scene, Long orderId, String orderNo, String remark);

    void unfreezeVoucher(Long userId, java.math.BigDecimal amount, String scene, Long orderId, String orderNo, String remark);

    /** 订单事务回滚后撤销下单冻结：解冻并作废 ORDER_HOLD 流水，让下次 freeze 真的冻结。 */
    void rollbackVoucherHold(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo, String remark);

    void captureOrderVoucherHold(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo, String remark);

    /**
     * 补贴券正数入账并写流水。金额须为正数。
     */
    void creditSubsidy(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo, String scene);

    /**
     * 补贴券正数入账并写流水。signPackageId 写入流水供日限按包统计。
     */
    void creditSubsidy(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo, String scene,
                       Long signPackageId);

    /**
     * 补贴券正数入账并写流水。refundId 非空时先锁账户再按 refund_id 幂等，已入账则跳过。
     */
    void creditSubsidy(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo, String scene,
                       Long signPackageId, Long refundId);

    /**
     * 补贴券正数入账。bizId 非空时按用户、场景、业务号幂等，已入账则跳过。
     */
    void creditSubsidy(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo, String scene,
                       Long signPackageId, Long refundId, String bizId);

    /**
     * 补贴券扣款并写流水。余额不足抛 CommonException（支付路径）。
     */
    void debitSubsidy(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo, String scene,
                      Long refundId);

    void freezeSubsidy(Long userId, java.math.BigDecimal amount, String scene, Long orderId, String orderNo, String remark);

    void unfreezeSubsidy(Long userId, java.math.BigDecimal amount, String scene, Long orderId, String orderNo, String remark);

    void rollbackSubsidyHold(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo, String remark);

    void captureOrderSubsidyHold(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo, String remark);

    /**
     * 订单体检抵用券支付扣款（member_user_ext.health_voucher_balance）。调用方须保证仅复购。
     */
    void consumeHealthVoucherForOrder(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo, String remark);

    /**
     * 体检商品支付成功：非红包应付部分入 health_voucher_balance。
     */
    void creditHealthVoucherForOrder(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo, String remark);

    /**
     * 订单余额支付退款回补（member_user_ext.balance），写 REFUND 流水。幂等：同订单已退过则跳过。
     */
    void refundBalanceForOrder(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo, String remark);

    void refundBalanceForOrder(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo, String remark, String bizId);

    /**
     * 订单签到抵扣券退款回补（member_user_ext.voucher_balance）。幂等由调用方 order.voucher_refunded 保证。写 ORDER_REFUND 流水。
     */
    void refundVoucherForOrder(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo, String remark);

    /** 售后部分回补：同一 refundId 只回补一次，同订单不同售后单可分别回补。 */
    void refundVoucherForOrder(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo, String remark,
                               Long refundId);

    /**
     * 按分佣时间发放抵扣券入账，写 ORDER_GRANT 流水。幂等：同 orderId+productId 已发放则跳过。
     */
    void grantVoucherForOrder(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo,
                              Long productId, String remark);

    /**
     * 退款扣回已发放抵扣券。返回实际扣回额（≤请求且≤余额）。写 REFUND_CLAWBACK 流水。
     * 幂等：同 refundId+productId 已扣回则返回 0。
     */
    java.math.BigDecimal clawbackVoucherGrant(Long userId, java.math.BigDecimal amount, Long orderId,
                                              String orderNo, Long productId, Long refundId, String remark);

    /**
     * 人工退款追回已抽首单奖励。CAS 全额扣余额/抵扣券/补贴券，任一不足抛「余额不足/券不足」。
     */
    void clawbackLotteryGrant(Long userId, java.math.BigDecimal balance, java.math.BigDecimal voucher,
                              java.math.BigDecimal subsidy, Long orderId, String orderNo);

    void adjustPoints(MemberUserAdjustPointsParam param);

    /**
     * 管理员调整积分。正向写入 payMethod，负向 payMethod 存 null。变动为 0 抛「变动不能为 0」。
     */
    void adminAdjustPoints(Long userId, int signedChange, String remark, String payMethod);

    /**
     * 管理员调整抵扣券。正向写入 payMethod，负向 payMethod 存 null。变动为 0 抛「变动不能为 0」。
     */
    void adminAdjustVoucher(Long userId, java.math.BigDecimal signedAmount, String remark, String payMethod);

    /**
     * 管理员调整抵扣券，并把充值单号写进流水，方便充值记录对上变动后余额。
     */
    void adminAdjustVoucher(Long userId, java.math.BigDecimal signedAmount, String remark, String payMethod,
                            Long orderId, String orderNo);

    /**
     * 管理员调整退款金。正向写入 payMethod，负向 payMethod 存 null。变动为 0 抛「变动不能为 0」。
     * 不走 creditRefundCredit 的 scene+bizId 幂等。
     */
    void adminAdjustRefundCredit(Long userId, java.math.BigDecimal signedAmount, String remark, String payMethod);

    /**
     * 管理员调整补贴券。正向写入 payMethod，负向 payMethod 存 null。变动为 0 抛「变动不能为 0」。
     */
    void adminAdjustSubsidy(Long userId, java.math.BigDecimal signedAmount, String remark, String payMethod);

    /**
     * 业务加积分。bizId 非空且 scene+bizId 已存在则跳过（幂等）。
     */
    void creditPoints(Long userId, int points, String scene, Long orderId, String orderNo, String bizId, String remark);

    /**
     * 业务扣积分。strict=true 不足抛错；strict=false 尽力扣到 0。
     * bizId 非空且已存在则跳过并返回 0。返回实际扣减额（正数）。
     */
    int debitPoints(Long userId, int points, String scene, Long orderId, String orderNo, String bizId, String remark,
                    boolean strict);

    /**
     * 余额入账并写流水，不按订单跳过。
     */
    void creditBalancePlain(Long userId, java.math.BigDecimal amount, String scene, Long orderId, String orderNo,
                            String remark);

    /**
     * 余额入账。scene+bizId 已有流水则跳过。
     */
    void creditBalancePlain(Long userId, java.math.BigDecimal amount, String scene, Long orderId, String orderNo,
                            String remark, String bizId);

    void freezeBalance(Long userId, java.math.BigDecimal amount, String scene, Long orderId, String orderNo,
                       String bizId, String remark);

    void unfreezeBalance(Long userId, java.math.BigDecimal amount, String scene, Long orderId, String orderNo,
                         String bizId, String remark);

    /** 拉起或支付失败：解冻余额并作废冻结流水，不写解冻流水。 */
    void rollbackBalanceHold(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo,
                             String bizId, String remark);

    /** 冻结已经结转成消费时只作废冻结流水，不再解冻。 */
    void voidBalanceHold(Long userId, String bizId);

    void confirmFrozenBalance(Long userId, java.math.BigDecimal amount, String scene, Long orderId, String orderNo,
                              String bizId, String remark);

    /**
     * 支付成功：把已冻结余额结转为商城下单扣款。可用余额不变，只减冻结并记一条 CONSUME。
     * scene+bizId 已有扣款流水则跳过。没有对应冻结时直接返回。
     */
    void captureOrderBalanceHold(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo,
                                 String bizId, String remark);

    /**
     * 退款金入账。scene+bizId 已存在则跳过。
     */
    void creditRefundCredit(Long userId, java.math.BigDecimal amount, String scene, Long orderId, String orderNo,
                            String bizId, String remark);

    /**
     * 退款金扣减。scene+bizId 已存在则跳过；余额不足抛「退款金不足」。
     */
    void debitRefundCredit(Long userId, java.math.BigDecimal amount, String scene, Long orderId, String orderNo,
                           String bizId, String remark);

    void freezeRefundCredit(Long userId, java.math.BigDecimal amount, String scene, Long orderId, String orderNo,
                            String bizId, String remark);

    void unfreezeRefundCredit(Long userId, java.math.BigDecimal amount, String scene, Long orderId, String orderNo,
                              String bizId, String remark);

    void confirmFrozenRefundCredit(Long userId, java.math.BigDecimal amount, String scene, Long orderId,
                                   String orderNo, String bizId, String remark);

    void updateRemark(MemberUserUpdateRemarkParam param);

    void batchUpdate(MemberUserBatchUpdateParam param);

    void updateRole(MemberUserUpdateRoleParam param);

    void softDelete(MemberUserIdParam param);

    void resetPassword(MemberUserResetPasswordParam param);

    void editBasic(MemberUserEditBasicParam param);

}
