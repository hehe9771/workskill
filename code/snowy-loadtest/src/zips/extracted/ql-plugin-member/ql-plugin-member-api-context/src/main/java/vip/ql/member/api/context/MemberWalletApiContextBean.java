/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.context;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import vip.ql.member.api.MemberWalletApi;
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
import vip.ql.member.feign.MemberWalletFeign;
import vip.ql.member.modular.balance.param.MemberBalanceAsyncTransferParam;
import vip.ql.member.modular.balance.param.MemberBalanceLogPageParam;
import vip.ql.member.modular.balance.param.MemberBalanceTransferPageParam;
import vip.ql.member.modular.balance.result.MemberBalanceLookupResult;
import vip.ql.member.modular.balance.result.MemberUserBalanceSummaryResult;

import java.math.BigDecimal;
import java.util.List;

@Component
@Primary
@RequiredArgsConstructor
@ConditionalOnMissingBean(name = "memberWalletApiProvider")
public class MemberWalletApiContextBean implements MemberWalletApi {

    private final MemberWalletFeign memberWalletFeign;

    @Override
    public MemberWalletSnapshot getSnapshot(Long userId) {
        return memberWalletFeign.getSnapshot(userId);
    }

    @Override
    public int creditCommission(Long userId, BigDecimal amount) {
        return memberWalletFeign.creditCommission(userId, amount);
    }

    @Override
    public void consumeVoucherForOrder(MemberWalletChangeParam param) {
        memberWalletFeign.consumeVoucherForOrder(param);
    }

    @Override
    public void freezeVoucher(MemberWalletChangeParam param) {
        memberWalletFeign.freezeVoucher(param);
    }

    @Override
    public void unfreezeVoucher(MemberWalletChangeParam param) {
        memberWalletFeign.unfreezeVoucher(param);
    }

    @Override
    public void rollbackVoucherHold(MemberWalletChangeParam param) {
        memberWalletFeign.rollbackVoucherHold(param);
    }

    @Override
    public void captureOrderVoucherHold(MemberWalletChangeParam param) {
        memberWalletFeign.captureOrderVoucherHold(param);
    }

    @Override
    public boolean voucherSceneExists(Long orderId, String scene) {
        return memberWalletFeign.voucherSceneExists(orderId, scene);
    }

    @Override
    public void debitSubsidy(MemberWalletChangeParam param) {
        memberWalletFeign.debitSubsidy(param);
    }

    @Override
    public void freezeSubsidy(MemberWalletChangeParam param) {
        memberWalletFeign.freezeSubsidy(param);
    }

    @Override
    public void unfreezeSubsidy(MemberWalletChangeParam param) {
        memberWalletFeign.unfreezeSubsidy(param);
    }

    @Override
    public void rollbackSubsidyHold(MemberWalletChangeParam param) {
        memberWalletFeign.rollbackSubsidyHold(param);
    }

    @Override
    public void captureOrderSubsidyHold(MemberWalletChangeParam param) {
        memberWalletFeign.captureOrderSubsidyHold(param);
    }

    @Override
    public boolean subsidySceneExists(Long orderId, String scene) {
        return memberWalletFeign.subsidySceneExists(orderId, scene);
    }

    @Override
    public void consumeHealthVoucherForOrder(MemberWalletChangeParam param) {
        memberWalletFeign.consumeHealthVoucherForOrder(param);
    }

    @Override
    public void creditHealthVoucherForOrder(MemberWalletChangeParam param) {
        memberWalletFeign.creditHealthVoucherForOrder(param);
    }

    @Override
    public void grantVoucherForOrder(MemberWalletChangeParam param) {
        memberWalletFeign.grantVoucherForOrder(param);
    }

    @Override
    public BigDecimal clawbackVoucherGrant(MemberWalletChangeParam param) {
        return memberWalletFeign.clawbackVoucherGrant(param);
    }

    @Override
    public void clawbackLotteryGrant(MemberWalletChangeParam param) {
        memberWalletFeign.clawbackLotteryGrant(param);
    }

    @Override
    public void creditBalancePlain(MemberWalletChangeParam param) {
        memberWalletFeign.creditBalancePlain(param);
    }

    @Override
    public void creditRefundCredit(MemberWalletChangeParam param) {
        memberWalletFeign.creditRefundCredit(param);
    }

    @Override
    public void debitRefundCredit(MemberWalletChangeParam param) {
        memberWalletFeign.debitRefundCredit(param);
    }

    @Override
    public void freezeBalance(MemberWalletChangeParam param) {
        memberWalletFeign.freezeBalance(param);
    }

    @Override
    public void unfreezeBalance(MemberWalletChangeParam param) {
        memberWalletFeign.unfreezeBalance(param);
    }

    @Override
    public void rollbackBalanceHold(MemberWalletChangeParam param) {
        memberWalletFeign.rollbackBalanceHold(param);
    }

    @Override
    public void voidBalanceHold(MemberWalletChangeParam param) {
        memberWalletFeign.voidBalanceHold(param);
    }

    @Override
    public void confirmFrozenBalance(MemberWalletChangeParam param) {
        memberWalletFeign.confirmFrozenBalance(param);
    }

    @Override
    public void captureOrderBalanceHold(MemberWalletChangeParam param) {
        memberWalletFeign.captureOrderBalanceHold(param);
    }

    @Override
    public boolean balanceLogExists(String scene, String bizId) {
        return memberWalletFeign.balanceLogExists(scene, bizId);
    }

    @Override
    public void freezeRefundCredit(MemberWalletChangeParam param) {
        memberWalletFeign.freezeRefundCredit(param);
    }

    @Override
    public void unfreezeRefundCredit(MemberWalletChangeParam param) {
        memberWalletFeign.unfreezeRefundCredit(param);
    }

    @Override
    public void confirmFrozenRefundCredit(MemberWalletChangeParam param) {
        memberWalletFeign.confirmFrozenRefundCredit(param);
    }

    @Override
    public void creditRechargeCredit(MemberWalletChangeParam param) {
        memberWalletFeign.creditRechargeCredit(param);
    }

    @Override
    public void debitRechargeCredit(MemberWalletChangeParam param) {
        memberWalletFeign.debitRechargeCredit(param);
    }

    @Override
    public void freezeRechargeCredit(MemberWalletChangeParam param) {
        memberWalletFeign.freezeRechargeCredit(param);
    }

    @Override
    public void unfreezeRechargeCredit(MemberWalletChangeParam param) {
        memberWalletFeign.unfreezeRechargeCredit(param);
    }

    @Override
    public void rollbackRechargeCreditHold(MemberWalletChangeParam param) {
        memberWalletFeign.rollbackRechargeCreditHold(param);
    }

    @Override
    public void voidRechargeCreditHold(MemberWalletChangeParam param) {
        memberWalletFeign.voidRechargeCreditHold(param);
    }

    @Override
    public void captureOrderRechargeHold(MemberWalletChangeParam param) {
        memberWalletFeign.captureOrderRechargeHold(param);
    }

    @Override
    public boolean rechargeFundLogExists(String scene, String bizId) {
        return memberWalletFeign.rechargeFundLogExists(scene, bizId);
    }

    @Override
    public boolean refundFundLogExists(String scene, String bizId) {
        return memberWalletFeign.refundFundLogExists(scene, bizId);
    }

    @Override
    public MemberWalletFlowView rechargeFundLogInfo(String scene, String bizId) {
        return memberWalletFeign.rechargeFundLogInfo(scene, bizId);
    }

    @Override
    public MemberWalletFlowView balanceLogInfo(String scene, String bizId) {
        return memberWalletFeign.balanceLogInfo(scene, bizId);
    }

    @Override
    public void consumeBalanceForOrder(MemberWalletChangeParam param) {
        memberWalletFeign.consumeBalanceForOrder(param);
    }

    @Override
    public void debitBalanceAdjust(MemberWalletChangeParam param) {
        memberWalletFeign.debitBalanceAdjust(param);
    }

    @Override
    public void adminAdjustPoints(MemberWalletChangeParam param) {
        memberWalletFeign.adminAdjustPoints(param);
    }

    @Override
    public void adminAdjustVoucher(MemberWalletChangeParam param) {
        memberWalletFeign.adminAdjustVoucher(param);
    }

    @Override
    public void adminAdjustRefundCredit(MemberWalletChangeParam param) {
        memberWalletFeign.adminAdjustRefundCredit(param);
    }

    @Override
    public void adminAdjustSubsidy(MemberWalletChangeParam param) {
        memberWalletFeign.adminAdjustSubsidy(param);
    }

    @Override
    public void adminAdjustRechargeCredit(MemberWalletChangeParam param) {
        memberWalletFeign.adminAdjustRechargeCredit(param);
    }

    @Override
    public void creditSubsidy(MemberWalletChangeParam param) {
        memberWalletFeign.creditSubsidy(param);
    }

    @Override
    public void refundVoucherForOrder(MemberWalletChangeParam param) {
        memberWalletFeign.refundVoucherForOrder(param);
    }

    @Override
    public BigDecimal sumGrantedVoucher(Long orderId) {
        return memberWalletFeign.sumGrantedVoucher(orderId);
    }

    @Override
    public BigDecimal sumSubsidyScene(Long orderId, String scene) {
        return memberWalletFeign.sumSubsidyScene(orderId, scene);
    }

    @Override
    public boolean hasConsumeBalanceLog(Long userId, Long orderId) {
        return memberWalletFeign.hasConsumeBalanceLog(userId, orderId);
    }

    @Override
    public void assertGiftAllowed(Long loginUserId, Long fromRoleId) {
        memberWalletFeign.assertGiftAllowed(loginUserId, fromRoleId);
    }

    @Override
    public MemberUserBalanceSummaryResult transferSummary(Long userId, String roleId) {
        return memberWalletFeign.transferSummary(userId, roleId);
    }

    @Override
    public MemberBalanceLookupResult transferLookup(Long fromUserId, Long toUserId) {
        return memberWalletFeign.transferLookup(fromUserId, toUserId);
    }

    @Override
    public MemberBalanceTransferView submitRoleToUserTransfer(Long fromUserId, MemberBalanceAsyncTransferParam param) {
        return memberWalletFeign.submitRoleToUserTransfer(fromUserId, param);
    }

    @Override
    public MemberBalanceTransferPageView pageRoleToUserTransfer(Long userId, MemberBalanceTransferPageParam pageParam) {
        return memberWalletFeign.pageRoleToUserTransfer(userId, pageParam);
    }

    @Override
    public MemberBalanceTransferView roleToUserTransferDetail(Long userId, String id) {
        return memberWalletFeign.roleToUserTransferDetail(userId, id);
    }

    @Override
    public void appendBalanceLog(MemberBalanceLogView log) {
        memberWalletFeign.appendBalanceLog(log);
    }

    @Override
    public boolean hasBalanceLog(Long userId, Long orderId, String scene) {
        return memberWalletFeign.hasBalanceLog(userId, orderId, scene);
    }

    @Override
    public MemberBalanceLogPageView pageBalanceLog(MemberBalanceLogPageParam pageParam) {
        return memberWalletFeign.pageBalanceLog(pageParam);
    }

    @Override
    public List<MemberBalanceLogView> listBalanceLogs(MemberBalanceLogQueryParam param) {
        return memberWalletFeign.listBalanceLogs(param);
    }

    @Override
    public BigDecimal sumBalanceLog(MemberBalanceLogQueryParam param) {
        return memberWalletFeign.sumBalanceLog(param);
    }

    @Override
    public long countBalanceLogs(MemberBalanceLogQueryParam param) {
        return memberWalletFeign.countBalanceLogs(param);
    }

    @Override
    public Long lastBalanceLogTime(MemberBalanceLogQueryParam param) {
        return memberWalletFeign.lastBalanceLogTime(param);
    }

    @Override
    public Long lastSubsidyLogTime(MemberBalanceLogQueryParam param) {
        return memberWalletFeign.lastSubsidyLogTime(param);
    }

    @Override
    public MemberLogTableStats balanceLogTableStats() {
        return memberWalletFeign.balanceLogTableStats();
    }

    @Override
    public List<String> listBalanceLogUserIds(Long startMillis, Long endMillis) {
        return memberWalletFeign.listBalanceLogUserIds(startMillis, endMillis);
    }

    @Override
    public List<MemberMonthAmountResult> sumPositiveBalanceLogByMonth(Long startMillis, Long endMillis) {
        return memberWalletFeign.sumPositiveBalanceLogByMonth(startMillis, endMillis);
    }

    @Override
    public MemberAmountCountResult aggregateBalanceLogs(MemberBalanceLogQueryParam param) {
        return memberWalletFeign.aggregateBalanceLogs(param);
    }

    @Override
    public List<MemberWalletFlowAggregateView> aggregateWalletFlows(MemberWalletFlowQueryParam param) {
        return memberWalletFeign.aggregateWalletFlows(param);
    }

    @Override
    public List<MemberWalletFlowView> listWalletFlows(MemberWalletFlowQueryParam param) {
        return memberWalletFeign.listWalletFlows(param);
    }

    @Override
    public MemberBalanceTransferView getTransfer(Long id) {
        return memberWalletFeign.getTransfer(id);
    }

    @Override
    public void saveTransfer(MemberBalanceTransferView transfer) {
        memberWalletFeign.saveTransfer(transfer);
    }
}
