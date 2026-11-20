/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.feign.provider;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RestController;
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

@RestController
public class MemberWalletFeignProvider implements MemberWalletFeign {

    @Resource(name = "memberWalletApiProvider")
    private MemberWalletApi memberWalletApi;

    @Override
    public MemberWalletSnapshot getSnapshot(Long userId) {
        return memberWalletApi.getSnapshot(userId);
    }

    @Override
    public int creditCommission(Long userId, BigDecimal amount) {
        return memberWalletApi.creditCommission(userId, amount);
    }

    @Override
    public void consumeVoucherForOrder(MemberWalletChangeParam param) {
        memberWalletApi.consumeVoucherForOrder(param);
    }

    @Override
    public void freezeVoucher(MemberWalletChangeParam param) {
        memberWalletApi.freezeVoucher(param);
    }

    @Override
    public void unfreezeVoucher(MemberWalletChangeParam param) {
        memberWalletApi.unfreezeVoucher(param);
    }

    @Override
    public void rollbackVoucherHold(MemberWalletChangeParam param) {
        memberWalletApi.rollbackVoucherHold(param);
    }

    @Override
    public void captureOrderVoucherHold(MemberWalletChangeParam param) {
        memberWalletApi.captureOrderVoucherHold(param);
    }

    @Override
    public boolean voucherSceneExists(Long orderId, String scene) {
        return memberWalletApi.voucherSceneExists(orderId, scene);
    }

    @Override
    public void debitSubsidy(MemberWalletChangeParam param) {
        memberWalletApi.debitSubsidy(param);
    }

    @Override
    public void freezeSubsidy(MemberWalletChangeParam param) {
        memberWalletApi.freezeSubsidy(param);
    }

    @Override
    public void unfreezeSubsidy(MemberWalletChangeParam param) {
        memberWalletApi.unfreezeSubsidy(param);
    }

    @Override
    public void rollbackSubsidyHold(MemberWalletChangeParam param) {
        memberWalletApi.rollbackSubsidyHold(param);
    }

    @Override
    public void captureOrderSubsidyHold(MemberWalletChangeParam param) {
        memberWalletApi.captureOrderSubsidyHold(param);
    }

    @Override
    public boolean subsidySceneExists(Long orderId, String scene) {
        return memberWalletApi.subsidySceneExists(orderId, scene);
    }

    @Override
    public void consumeHealthVoucherForOrder(MemberWalletChangeParam param) {
        memberWalletApi.consumeHealthVoucherForOrder(param);
    }

    @Override
    public void creditHealthVoucherForOrder(MemberWalletChangeParam param) {
        memberWalletApi.creditHealthVoucherForOrder(param);
    }

    @Override
    public void grantVoucherForOrder(MemberWalletChangeParam param) {
        memberWalletApi.grantVoucherForOrder(param);
    }

    @Override
    public BigDecimal clawbackVoucherGrant(MemberWalletChangeParam param) {
        return memberWalletApi.clawbackVoucherGrant(param);
    }

    @Override
    public void clawbackLotteryGrant(MemberWalletChangeParam param) {
        memberWalletApi.clawbackLotteryGrant(param);
    }

    @Override
    public void creditBalancePlain(MemberWalletChangeParam param) {
        memberWalletApi.creditBalancePlain(param);
    }

    @Override
    public void creditRefundCredit(MemberWalletChangeParam param) {
        memberWalletApi.creditRefundCredit(param);
    }

    @Override
    public void debitRefundCredit(MemberWalletChangeParam param) {
        memberWalletApi.debitRefundCredit(param);
    }

    @Override
    public void freezeBalance(MemberWalletChangeParam param) {
        memberWalletApi.freezeBalance(param);
    }

    @Override
    public void unfreezeBalance(MemberWalletChangeParam param) {
        memberWalletApi.unfreezeBalance(param);
    }

    @Override
    public void rollbackBalanceHold(MemberWalletChangeParam param) {
        memberWalletApi.rollbackBalanceHold(param);
    }

    @Override
    public void voidBalanceHold(MemberWalletChangeParam param) {
        memberWalletApi.voidBalanceHold(param);
    }

    @Override
    public void confirmFrozenBalance(MemberWalletChangeParam param) {
        memberWalletApi.confirmFrozenBalance(param);
    }

    @Override
    public void captureOrderBalanceHold(MemberWalletChangeParam param) {
        memberWalletApi.captureOrderBalanceHold(param);
    }

    @Override
    public boolean balanceLogExists(String scene, String bizId) {
        return memberWalletApi.balanceLogExists(scene, bizId);
    }

    @Override
    public void freezeRefundCredit(MemberWalletChangeParam param) {
        memberWalletApi.freezeRefundCredit(param);
    }

    @Override
    public void unfreezeRefundCredit(MemberWalletChangeParam param) {
        memberWalletApi.unfreezeRefundCredit(param);
    }

    @Override
    public void confirmFrozenRefundCredit(MemberWalletChangeParam param) {
        memberWalletApi.confirmFrozenRefundCredit(param);
    }

    @Override
    public void creditRechargeCredit(MemberWalletChangeParam param) {
        memberWalletApi.creditRechargeCredit(param);
    }

    @Override
    public void debitRechargeCredit(MemberWalletChangeParam param) {
        memberWalletApi.debitRechargeCredit(param);
    }

    @Override
    public void freezeRechargeCredit(MemberWalletChangeParam param) {
        memberWalletApi.freezeRechargeCredit(param);
    }

    @Override
    public void unfreezeRechargeCredit(MemberWalletChangeParam param) {
        memberWalletApi.unfreezeRechargeCredit(param);
    }

    @Override
    public void rollbackRechargeCreditHold(MemberWalletChangeParam param) {
        memberWalletApi.rollbackRechargeCreditHold(param);
    }

    @Override
    public void voidRechargeCreditHold(MemberWalletChangeParam param) {
        memberWalletApi.voidRechargeCreditHold(param);
    }

    @Override
    public void captureOrderRechargeHold(MemberWalletChangeParam param) {
        memberWalletApi.captureOrderRechargeHold(param);
    }

    @Override
    public boolean rechargeFundLogExists(String scene, String bizId) {
        return memberWalletApi.rechargeFundLogExists(scene, bizId);
    }

    @Override
    public boolean refundFundLogExists(String scene, String bizId) {
        return memberWalletApi.refundFundLogExists(scene, bizId);
    }

    @Override
    public MemberWalletFlowView rechargeFundLogInfo(String scene, String bizId) {
        return memberWalletApi.rechargeFundLogInfo(scene, bizId);
    }

    @Override
    public MemberWalletFlowView balanceLogInfo(String scene, String bizId) {
        return memberWalletApi.balanceLogInfo(scene, bizId);
    }

    @Override
    public void consumeBalanceForOrder(MemberWalletChangeParam param) {
        memberWalletApi.consumeBalanceForOrder(param);
    }

    @Override
    public void debitBalanceAdjust(MemberWalletChangeParam param) {
        memberWalletApi.debitBalanceAdjust(param);
    }

    @Override
    public void adminAdjustPoints(MemberWalletChangeParam param) {
        memberWalletApi.adminAdjustPoints(param);
    }

    @Override
    public void adminAdjustVoucher(MemberWalletChangeParam param) {
        memberWalletApi.adminAdjustVoucher(param);
    }

    @Override
    public void adminAdjustRefundCredit(MemberWalletChangeParam param) {
        memberWalletApi.adminAdjustRefundCredit(param);
    }

    @Override
    public void adminAdjustSubsidy(MemberWalletChangeParam param) {
        memberWalletApi.adminAdjustSubsidy(param);
    }

    @Override
    public void adminAdjustRechargeCredit(MemberWalletChangeParam param) {
        memberWalletApi.adminAdjustRechargeCredit(param);
    }

    @Override
    public void creditSubsidy(MemberWalletChangeParam param) {
        memberWalletApi.creditSubsidy(param);
    }

    @Override
    public void refundVoucherForOrder(MemberWalletChangeParam param) {
        memberWalletApi.refundVoucherForOrder(param);
    }

    @Override
    public BigDecimal sumGrantedVoucher(Long orderId) {
        return memberWalletApi.sumGrantedVoucher(orderId);
    }

    @Override
    public BigDecimal sumSubsidyScene(Long orderId, String scene) {
        return memberWalletApi.sumSubsidyScene(orderId, scene);
    }

    @Override
    public boolean hasConsumeBalanceLog(Long userId, Long orderId) {
        return memberWalletApi.hasConsumeBalanceLog(userId, orderId);
    }

    @Override
    public void assertGiftAllowed(Long loginUserId, Long fromRoleId) {
        memberWalletApi.assertGiftAllowed(loginUserId, fromRoleId);
    }

    @Override
    public MemberUserBalanceSummaryResult transferSummary(Long userId, String roleId) {
        return memberWalletApi.transferSummary(userId, roleId);
    }

    @Override
    public MemberBalanceLookupResult transferLookup(Long fromUserId, Long toUserId) {
        return memberWalletApi.transferLookup(fromUserId, toUserId);
    }

    @Override
    public MemberBalanceTransferView submitRoleToUserTransfer(Long fromUserId, MemberBalanceAsyncTransferParam param) {
        return memberWalletApi.submitRoleToUserTransfer(fromUserId, param);
    }

    @Override
    public MemberBalanceTransferPageView pageRoleToUserTransfer(Long userId, MemberBalanceTransferPageParam pageParam) {
        return memberWalletApi.pageRoleToUserTransfer(userId, pageParam);
    }

    @Override
    public MemberBalanceTransferView roleToUserTransferDetail(Long userId, String id) {
        return memberWalletApi.roleToUserTransferDetail(userId, id);
    }

    @Override
    public void appendBalanceLog(MemberBalanceLogView log) {
        memberWalletApi.appendBalanceLog(log);
    }

    @Override
    public boolean hasBalanceLog(Long userId, Long orderId, String scene) {
        return memberWalletApi.hasBalanceLog(userId, orderId, scene);
    }

    @Override
    public MemberBalanceLogPageView pageBalanceLog(MemberBalanceLogPageParam pageParam) {
        return memberWalletApi.pageBalanceLog(pageParam);
    }

    @Override
    public List<MemberBalanceLogView> listBalanceLogs(MemberBalanceLogQueryParam param) {
        return memberWalletApi.listBalanceLogs(param);
    }

    @Override
    public BigDecimal sumBalanceLog(MemberBalanceLogQueryParam param) {
        return memberWalletApi.sumBalanceLog(param);
    }

    @Override
    public long countBalanceLogs(MemberBalanceLogQueryParam param) {
        return memberWalletApi.countBalanceLogs(param);
    }

    @Override
    public Long lastBalanceLogTime(MemberBalanceLogQueryParam param) {
        return memberWalletApi.lastBalanceLogTime(param);
    }

    @Override
    public Long lastSubsidyLogTime(MemberBalanceLogQueryParam param) {
        return memberWalletApi.lastSubsidyLogTime(param);
    }

    @Override
    public MemberLogTableStats balanceLogTableStats() {
        return memberWalletApi.balanceLogTableStats();
    }

    @Override
    public List<String> listBalanceLogUserIds(Long startMillis, Long endMillis) {
        return memberWalletApi.listBalanceLogUserIds(startMillis, endMillis);
    }

    @Override
    public List<MemberMonthAmountResult> sumPositiveBalanceLogByMonth(Long startMillis, Long endMillis) {
        return memberWalletApi.sumPositiveBalanceLogByMonth(startMillis, endMillis);
    }

    @Override
    public MemberAmountCountResult aggregateBalanceLogs(MemberBalanceLogQueryParam param) {
        return memberWalletApi.aggregateBalanceLogs(param);
    }

    @Override
    public List<MemberWalletFlowAggregateView> aggregateWalletFlows(MemberWalletFlowQueryParam param) {
        return memberWalletApi.aggregateWalletFlows(param);
    }

    @Override
    public List<MemberWalletFlowView> listWalletFlows(MemberWalletFlowQueryParam param) {
        return memberWalletApi.listWalletFlows(param);
    }

    @Override
    public MemberBalanceTransferView getTransfer(Long id) {
        return memberWalletApi.getTransfer(id);
    }

    @Override
    public void saveTransfer(MemberBalanceTransferView transfer) {
        memberWalletApi.saveTransfer(transfer);
    }
}
