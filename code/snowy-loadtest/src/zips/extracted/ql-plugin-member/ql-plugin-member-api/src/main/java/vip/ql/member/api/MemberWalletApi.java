/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api;

import vip.ql.member.api.param.MemberBalanceLogQueryParam;
import vip.ql.member.api.param.MemberWalletChangeParam;
import vip.ql.member.api.param.MemberWalletFlowQueryParam;
import vip.ql.member.api.result.MemberAmountCountResult;
import vip.ql.member.api.result.MemberBalanceLogPageView;
import vip.ql.member.api.result.MemberBalanceLogView;
import vip.ql.member.api.result.MemberBalanceTransferPageView;
import vip.ql.member.api.result.MemberBalanceTransferView;
import vip.ql.member.api.result.MemberLogTableStats;
import vip.ql.member.api.result.MemberMonthAmountResult;
import vip.ql.member.api.result.MemberWalletFlowAggregateView;
import vip.ql.member.api.result.MemberWalletFlowView;
import vip.ql.member.api.result.MemberWalletSnapshot;
import vip.ql.member.modular.balance.param.MemberBalanceAsyncTransferParam;
import vip.ql.member.modular.balance.param.MemberBalanceLogPageParam;
import vip.ql.member.modular.balance.param.MemberBalanceTransferPageParam;
import vip.ql.member.modular.balance.result.MemberBalanceLookupResult;
import vip.ql.member.modular.balance.result.MemberUserBalanceSummaryResult;

import java.math.BigDecimal;
import java.util.List;

public interface MemberWalletApi {
    MemberWalletSnapshot getSnapshot(Long userId);
    int creditCommission(Long userId, BigDecimal amount);
    void consumeVoucherForOrder(MemberWalletChangeParam param);
    void freezeVoucher(MemberWalletChangeParam param);
    void unfreezeVoucher(MemberWalletChangeParam param);
    void captureOrderVoucherHold(MemberWalletChangeParam param);
    /** 订单事务回滚后撤销下单冻结。不写 ORDER_RELEASE，作废 ORDER_HOLD，之后同一订单可以再次 freeze。 */
    void rollbackVoucherHold(MemberWalletChangeParam param);
    boolean voucherSceneExists(Long orderId, String scene);
    void debitSubsidy(MemberWalletChangeParam param);
    void freezeSubsidy(MemberWalletChangeParam param);
    void unfreezeSubsidy(MemberWalletChangeParam param);
    void captureOrderSubsidyHold(MemberWalletChangeParam param);
    void rollbackSubsidyHold(MemberWalletChangeParam param);
    boolean subsidySceneExists(Long orderId, String scene);
    void consumeHealthVoucherForOrder(MemberWalletChangeParam param);
    void creditHealthVoucherForOrder(MemberWalletChangeParam param);
    void grantVoucherForOrder(MemberWalletChangeParam param);
    BigDecimal clawbackVoucherGrant(MemberWalletChangeParam param);
    void clawbackLotteryGrant(MemberWalletChangeParam param);
    void creditBalancePlain(MemberWalletChangeParam param);
    void creditRefundCredit(MemberWalletChangeParam param);
    void debitRefundCredit(MemberWalletChangeParam param);
    /** 按 scene+bizId 查退款金流水是否存在：原路出款前核对，防退款金已入账又原路退回双重出款。 */
    boolean refundFundLogExists(String scene, String bizId);
    void freezeBalance(MemberWalletChangeParam param);
    void unfreezeBalance(MemberWalletChangeParam param);
    void rollbackBalanceHold(MemberWalletChangeParam param);
    void voidBalanceHold(MemberWalletChangeParam param);
    void confirmFrozenBalance(MemberWalletChangeParam param);
    void captureOrderBalanceHold(MemberWalletChangeParam param);
    boolean balanceLogExists(String scene, String bizId);
    void freezeRefundCredit(MemberWalletChangeParam param);
    void unfreezeRefundCredit(MemberWalletChangeParam param);
    void confirmFrozenRefundCredit(MemberWalletChangeParam param);
    void consumeBalanceForOrder(MemberWalletChangeParam param);
    void debitBalanceAdjust(MemberWalletChangeParam param);
    void adminAdjustPoints(MemberWalletChangeParam param);
    void adminAdjustVoucher(MemberWalletChangeParam param);
    void adminAdjustRefundCredit(MemberWalletChangeParam param);
    void adminAdjustSubsidy(MemberWalletChangeParam param);
    void creditRechargeCredit(MemberWalletChangeParam param);
    void debitRechargeCredit(MemberWalletChangeParam param);
    void freezeRechargeCredit(MemberWalletChangeParam param);
    void unfreezeRechargeCredit(MemberWalletChangeParam param);
    void rollbackRechargeCreditHold(MemberWalletChangeParam param);
    void voidRechargeCreditHold(MemberWalletChangeParam param);
    void captureOrderRechargeHold(MemberWalletChangeParam param);
    boolean rechargeFundLogExists(String scene, String bizId);

    /** 按 scene+bizId 反查未删除充值金流水的实际持有人与金额；代付单的冻结/消费腿可能记在代付人头上。 */
    MemberWalletFlowView rechargeFundLogInfo(String scene, String bizId);

    /** 按 scene+bizId 反查未删除余额流水的实际持有人与金额。 */
    MemberWalletFlowView balanceLogInfo(String scene, String bizId);
    void adminAdjustRechargeCredit(MemberWalletChangeParam param);
    void creditSubsidy(MemberWalletChangeParam param);
    void refundVoucherForOrder(MemberWalletChangeParam param);
    BigDecimal sumGrantedVoucher(Long orderId);
    BigDecimal sumSubsidyScene(Long orderId, String scene);
    boolean hasConsumeBalanceLog(Long userId, Long orderId);
    void assertGiftAllowed(Long loginUserId, Long fromRoleId);
    MemberUserBalanceSummaryResult transferSummary(Long userId, String roleId);
    MemberBalanceLookupResult transferLookup(Long fromUserId, Long toUserId);
    MemberBalanceTransferView submitRoleToUserTransfer(Long fromUserId, MemberBalanceAsyncTransferParam param);
    MemberBalanceTransferPageView pageRoleToUserTransfer(Long userId, MemberBalanceTransferPageParam pageParam);
    MemberBalanceTransferView roleToUserTransferDetail(Long userId, String id);
    void appendBalanceLog(MemberBalanceLogView log);
    boolean hasBalanceLog(Long userId, Long orderId, String scene);
    MemberBalanceLogPageView pageBalanceLog(MemberBalanceLogPageParam pageParam);
    List<MemberBalanceLogView> listBalanceLogs(MemberBalanceLogQueryParam param);
    BigDecimal sumBalanceLog(MemberBalanceLogQueryParam param);
    long countBalanceLogs(MemberBalanceLogQueryParam param);
    Long lastBalanceLogTime(MemberBalanceLogQueryParam param);
    Long lastSubsidyLogTime(MemberBalanceLogQueryParam param);
    MemberLogTableStats balanceLogTableStats();
    List<String> listBalanceLogUserIds(Long startMillis, Long endMillis);
    List<MemberMonthAmountResult> sumPositiveBalanceLogByMonth(Long startMillis, Long endMillis);
    MemberAmountCountResult aggregateBalanceLogs(MemberBalanceLogQueryParam param);
    List<MemberWalletFlowAggregateView> aggregateWalletFlows(MemberWalletFlowQueryParam param);
    List<MemberWalletFlowView> listWalletFlows(MemberWalletFlowQueryParam param);
    MemberBalanceTransferView getTransfer(Long id);
    void saveTransfer(MemberBalanceTransferView transfer);
}
