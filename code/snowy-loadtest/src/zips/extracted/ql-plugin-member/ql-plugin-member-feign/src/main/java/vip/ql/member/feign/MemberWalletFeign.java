/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.common.consts.FeignConstant;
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

@FeignClient(name = FeignConstant.MEMBER_APP, contextId = "MemberWalletFeign", primary = false)
public interface MemberWalletFeign {

    @PostMapping("/feign/member/wallet/getSnapshot")
    MemberWalletSnapshot getSnapshot(@RequestParam("userId") Long userId);

    @PostMapping("/feign/member/wallet/creditCommission")
    int creditCommission(@RequestParam("userId") Long userId, @RequestParam("amount") BigDecimal amount);

    @PostMapping("/feign/member/wallet/consumeVoucherForOrder")
    void consumeVoucherForOrder(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/freezeVoucher")
    void freezeVoucher(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/unfreezeVoucher")
    void unfreezeVoucher(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/rollbackVoucherHold")
    void rollbackVoucherHold(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/captureOrderVoucherHold")
    void captureOrderVoucherHold(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/voucherSceneExists")
    boolean voucherSceneExists(@RequestParam("orderId") Long orderId, @RequestParam("scene") String scene);

    @PostMapping("/feign/member/wallet/debitSubsidy")
    void debitSubsidy(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/freezeSubsidy")
    void freezeSubsidy(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/unfreezeSubsidy")
    void unfreezeSubsidy(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/rollbackSubsidyHold")
    void rollbackSubsidyHold(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/captureOrderSubsidyHold")
    void captureOrderSubsidyHold(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/subsidySceneExists")
    boolean subsidySceneExists(@RequestParam("orderId") Long orderId, @RequestParam("scene") String scene);

    @PostMapping("/feign/member/wallet/consumeHealthVoucherForOrder")
    void consumeHealthVoucherForOrder(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/creditHealthVoucherForOrder")
    void creditHealthVoucherForOrder(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/grantVoucherForOrder")
    void grantVoucherForOrder(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/clawbackVoucherGrant")
    BigDecimal clawbackVoucherGrant(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/clawbackLotteryGrant")
    void clawbackLotteryGrant(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/creditBalancePlain")
    void creditBalancePlain(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/creditRefundCredit")
    void creditRefundCredit(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/debitRefundCredit")
    void debitRefundCredit(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/freezeBalance")
    void freezeBalance(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/unfreezeBalance")
    void unfreezeBalance(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/rollbackBalanceHold")
    void rollbackBalanceHold(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/voidBalanceHold")
    void voidBalanceHold(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/confirmFrozenBalance")
    void confirmFrozenBalance(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/captureOrderBalanceHold")
    void captureOrderBalanceHold(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/balanceLogExists")
    boolean balanceLogExists(@RequestParam("scene") String scene, @RequestParam("bizId") String bizId);

    @PostMapping("/feign/member/wallet/freezeRefundCredit")
    void freezeRefundCredit(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/unfreezeRefundCredit")
    void unfreezeRefundCredit(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/confirmFrozenRefundCredit")
    void confirmFrozenRefundCredit(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/creditRechargeCredit")
    void creditRechargeCredit(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/debitRechargeCredit")
    void debitRechargeCredit(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/freezeRechargeCredit")
    void freezeRechargeCredit(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/unfreezeRechargeCredit")
    void unfreezeRechargeCredit(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/rollbackRechargeCreditHold")
    void rollbackRechargeCreditHold(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/voidRechargeCreditHold")
    void voidRechargeCreditHold(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/captureOrderRechargeHold")
    void captureOrderRechargeHold(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/rechargeFundLogExists")
    boolean rechargeFundLogExists(@RequestParam("scene") String scene, @RequestParam("bizId") String bizId);

    @PostMapping("/feign/member/wallet/refundFundLogExists")
    boolean refundFundLogExists(@RequestParam("scene") String scene, @RequestParam("bizId") String bizId);

    @PostMapping("/feign/member/wallet/rechargeFundLogInfo")
    MemberWalletFlowView rechargeFundLogInfo(@RequestParam("scene") String scene, @RequestParam("bizId") String bizId);

    @PostMapping("/feign/member/wallet/balanceLogInfo")
    MemberWalletFlowView balanceLogInfo(@RequestParam("scene") String scene, @RequestParam("bizId") String bizId);

    @PostMapping("/feign/member/wallet/consumeBalanceForOrder")
    void consumeBalanceForOrder(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/debitBalanceAdjust")
    void debitBalanceAdjust(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/adminAdjustPoints")
    void adminAdjustPoints(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/adminAdjustVoucher")
    void adminAdjustVoucher(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/adminAdjustRefundCredit")
    void adminAdjustRefundCredit(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/adminAdjustSubsidy")
    void adminAdjustSubsidy(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/adminAdjustRechargeCredit")
    void adminAdjustRechargeCredit(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/creditSubsidy")
    void creditSubsidy(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/refundVoucherForOrder")
    void refundVoucherForOrder(@RequestBody MemberWalletChangeParam param);

    @PostMapping("/feign/member/wallet/sumGrantedVoucher")
    BigDecimal sumGrantedVoucher(@RequestParam("orderId") Long orderId);

    @PostMapping("/feign/member/wallet/sumSubsidyScene")
    BigDecimal sumSubsidyScene(@RequestParam("orderId") Long orderId, @RequestParam("scene") String scene);

    @PostMapping("/feign/member/wallet/hasConsumeBalanceLog")
    boolean hasConsumeBalanceLog(@RequestParam("userId") Long userId, @RequestParam("orderId") Long orderId);

    @PostMapping("/feign/member/wallet/assertGiftAllowed")
    void assertGiftAllowed(@RequestParam("loginUserId") Long loginUserId, @RequestParam("fromRoleId") Long fromRoleId);

    @PostMapping("/feign/member/wallet/transferSummary")
    MemberUserBalanceSummaryResult transferSummary(@RequestParam("userId") Long userId, @RequestParam("roleId") String roleId);

    @PostMapping("/feign/member/wallet/transferLookup")
    MemberBalanceLookupResult transferLookup(@RequestParam("fromUserId") Long fromUserId, @RequestParam("toUserId") Long toUserId);

    @PostMapping("/feign/member/wallet/submitRoleToUserTransfer")
    MemberBalanceTransferView submitRoleToUserTransfer(@RequestParam("fromUserId") Long fromUserId,
                                                       @RequestBody MemberBalanceAsyncTransferParam param);

    @PostMapping("/feign/member/wallet/pageRoleToUserTransfer")
    MemberBalanceTransferPageView pageRoleToUserTransfer(@RequestParam("userId") Long userId,
                                                         @RequestBody MemberBalanceTransferPageParam pageParam);

    @PostMapping("/feign/member/wallet/roleToUserTransferDetail")
    MemberBalanceTransferView roleToUserTransferDetail(@RequestParam("userId") Long userId, @RequestParam("id") String id);

    @PostMapping("/feign/member/wallet/appendBalanceLog")
    void appendBalanceLog(@RequestBody MemberBalanceLogView log);

    @PostMapping("/feign/member/wallet/hasBalanceLog")
    boolean hasBalanceLog(@RequestParam("userId") Long userId, @RequestParam("orderId") Long orderId,
                          @RequestParam("scene") String scene);

    @PostMapping("/feign/member/wallet/pageBalanceLog")
    MemberBalanceLogPageView pageBalanceLog(@RequestBody MemberBalanceLogPageParam pageParam);

    @PostMapping("/feign/member/wallet/listBalanceLogs")
    List<MemberBalanceLogView> listBalanceLogs(@RequestBody MemberBalanceLogQueryParam param);

    @PostMapping("/feign/member/wallet/sumBalanceLog")
    BigDecimal sumBalanceLog(@RequestBody MemberBalanceLogQueryParam param);

    @PostMapping("/feign/member/wallet/countBalanceLogs")
    long countBalanceLogs(@RequestBody MemberBalanceLogQueryParam param);

    @PostMapping("/feign/member/wallet/lastBalanceLogTime")
    Long lastBalanceLogTime(@RequestBody MemberBalanceLogQueryParam param);

    @PostMapping("/feign/member/wallet/lastSubsidyLogTime")
    Long lastSubsidyLogTime(@RequestBody MemberBalanceLogQueryParam param);

    @PostMapping("/feign/member/wallet/balanceLogTableStats")
    MemberLogTableStats balanceLogTableStats();

    @PostMapping("/feign/member/wallet/listBalanceLogUserIds")
    List<String> listBalanceLogUserIds(@RequestParam(value = "startMillis", required = false) Long startMillis,
                                       @RequestParam(value = "endMillis", required = false) Long endMillis);

    @PostMapping("/feign/member/wallet/sumPositiveBalanceLogByMonth")
    List<MemberMonthAmountResult> sumPositiveBalanceLogByMonth(
            @RequestParam(value = "startMillis", required = false) Long startMillis,
            @RequestParam(value = "endMillis", required = false) Long endMillis);

    @PostMapping("/feign/member/wallet/aggregateBalanceLogs")
    MemberAmountCountResult aggregateBalanceLogs(@RequestBody MemberBalanceLogQueryParam param);

    @PostMapping("/feign/member/wallet/aggregateWalletFlows")
    List<MemberWalletFlowAggregateView> aggregateWalletFlows(@RequestBody MemberWalletFlowQueryParam param);

    @PostMapping("/feign/member/wallet/listWalletFlows")
    List<MemberWalletFlowView> listWalletFlows(@RequestBody MemberWalletFlowQueryParam param);

    @PostMapping("/feign/member/wallet/getTransfer")
    MemberBalanceTransferView getTransfer(@RequestParam("id") Long id);

    @PostMapping("/feign/member/wallet/saveTransfer")
    void saveTransfer(@RequestBody MemberBalanceTransferView transfer);
}
