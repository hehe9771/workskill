package vip.ql.finance.modular.recharge.service.impl;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.dev.api.DevDictApi;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import vip.ql.finance.modular.recharge.entity.FinanceRechargeOrder;
import vip.ql.finance.modular.recharge.mapper.FinanceRechargeOrderMapper;
import vip.ql.finance.modular.recharge.param.FinanceRechargeAdminCreateParam;
import vip.ql.finance.modular.recharge.param.FinanceRechargeOrderIdParam;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.api.result.MemberProfileSnapshot;
import vip.ql.member.api.MemberWalletApi;
import vip.ql.member.api.param.MemberWalletChangeParam;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FinanceRechargeAdminCreateTest {

    private FinanceRechargeOrderMapper rechargeMapper;
    private MemberWalletApi memberWalletApi;
    private MemberUserExtMapper memberUserExtMapper;
    private MemberProfileApi memberProfileApi;
    private DevDictApi devDictApi;
    private FinanceRechargeOrderServiceImpl service;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                FinanceRechargeOrder.class);
        rechargeMapper = mock(FinanceRechargeOrderMapper.class);
        memberWalletApi = mock(MemberWalletApi.class);
        memberUserExtMapper = mock(MemberUserExtMapper.class);
        memberProfileApi = mock(MemberProfileApi.class);
        devDictApi = mock(DevDictApi.class);
        when(devDictApi.getDictListByParentDictValue("PAY_METHOD")).thenReturn(List.of(
                dict("WECHAT", "{\"enabled\":true}"),
                dict("CASH", "{\"enabled\":true}")));
        service = new FinanceRechargeOrderServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", rechargeMapper);
        ReflectionTestUtils.setField(service, "memberWalletApi", memberWalletApi);
        vip.ql.pay.api.PayApi payApi = org.mockito.Mockito.mock(vip.ql.pay.api.PayApi.class);
        ReflectionTestUtils.setField(service, "payApi", payApi);
        vip.ql.pay.api.pojo.PayOrderInfo paid = new vip.ql.pay.api.pojo.PayOrderInfo();
        paid.setPayStatus(vip.ql.pay.api.enums.PayStatusEnum.PAID);
        paid.setPayAmount("20.00");
        org.mockito.Mockito.when(payApi.getOrderInfo(org.mockito.ArgumentMatchers.any())).thenReturn(paid);
        ReflectionTestUtils.setField(service, "memberUserExtMapper", memberUserExtMapper);
        ReflectionTestUtils.setField(service, "memberProfileApi", memberProfileApi);
        ReflectionTestUtils.setField(service, "devDictApi", devDictApi);
    }

    @Test
    void adminCreateRejectsUnknownUser() {
        when(memberProfileApi.resolveToInternalIdLong("999")).thenReturn(null);

        FinanceRechargeAdminCreateParam param = new FinanceRechargeAdminCreateParam();
        param.setUserId(999L);
        param.setAmount(new BigDecimal("20.00"));

        assertThrows(CommonException.class, () -> service.adminCreate(param));
        verify(rechargeMapper, never()).insert(any());
        verify(memberWalletApi, never()).creditBalancePlain(any());
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void adminCreateResolvesUserCodeToInternalId() {
        stubPaidInsert();
        stubUser(1001L);
        when(memberProfileApi.resolveToInternalIdLong("2139818")).thenReturn(1001L);
        when(memberUserExtMapper.selectById(1001L)).thenReturn(new MemberUserExt());

        FinanceRechargeAdminCreateParam param = new FinanceRechargeAdminCreateParam();
        param.setUserId(2139818L);
        param.setAmount(new BigDecimal("20.00"));

        FinanceRechargeOrder order = service.adminCreate(param);

        assertEquals(1001L, order.getUserId());
        verify(rechargeMapper).insert(any());
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void adminCreateCreatesPaidOrderAndCreditsBalanceWithRemark() {
        stubPaidInsert();
        stubUser(1001L);
        when(memberUserExtMapper.selectById(1001L)).thenReturn(new MemberUserExt());

        FinanceRechargeAdminCreateParam param = new FinanceRechargeAdminCreateParam();
        param.setUserId(1001L);
        param.setAmount(new BigDecimal("20.00"));
        param.setRemark("线下转账代充");

        FinanceRechargeOrder order = service.adminCreate(param);

        ArgumentCaptor<FinanceRechargeOrder> captor = ArgumentCaptor.forClass(FinanceRechargeOrder.class);
        verify(rechargeMapper).insert(captor.capture());
        assertEquals(1001L, captor.getValue().getUserId());
        assertEquals("20", captor.getValue().getPayStatus());
        assertEquals("INCREASE", captor.getValue().getDirection());
        assertEquals(new BigDecimal("20.00"), captor.getValue().getAmount());
        assertEquals(captor.getValue().getOrderNo(), captor.getValue().getPayTradeNo());

        verify(memberWalletApi).creditBalancePlain(any(MemberWalletChangeParam.class));
    }

    @Test
    void adminCreateIncreaseRequiresPayMethodWhenAssetTypeSet() {
        stubUser(1001L);
        FinanceRechargeAdminCreateParam param = baseParam();
        param.setAssetType("BALANCE");
        param.setDirection("INCREASE");
        param.setPayMethod(null);

        CommonException ex = assertThrows(CommonException.class, () -> service.adminCreate(param));
        assertTrue(ex.getMessage().contains("支付方式"));
        verify(rechargeMapper, never()).insert(any());
    }

    @Test
    void adminCreateDecreaseRejectsPayMethod() {
        stubUser(1001L);
        FinanceRechargeAdminCreateParam param = baseParam();
        param.setDirection("DECREASE");
        param.setPayMethod("WECHAT");

        CommonException ex = assertThrows(CommonException.class, () -> service.adminCreate(param));
        assertTrue(ex.getMessage().contains("支付方式"));
        verify(rechargeMapper, never()).insert(any());
        verify(memberWalletApi, never()).debitBalanceAdjust(any());
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void adminCreateDecreaseDebitsAndWritesAdjust() {
        stubPaidInsert();
        stubUser(1001L);
        when(memberUserExtMapper.selectById(1001L)).thenReturn(new MemberUserExt());

        FinanceRechargeAdminCreateParam param = baseParam();
        param.setDirection("DECREASE");
        param.setAmount(new BigDecimal("4.00"));

        FinanceRechargeOrder order = service.adminCreate(param);

        assertEquals("DECREASE", order.getDirection());
        assertNull(order.getPayMethod());
        assertEquals("20", order.getPayStatus());
        verify(memberWalletApi).debitBalanceAdjust(any(MemberWalletChangeParam.class));
    }

    @Test
    void adminCreateDecreaseFailsWhenShort() {
        stubUser(1001L);
        when(memberUserExtMapper.selectById(1001L)).thenReturn(new MemberUserExt());
        org.mockito.Mockito.doThrow(new CommonException("余额不足")).when(memberWalletApi).debitBalanceAdjust(any());

        FinanceRechargeAdminCreateParam param = baseParam();
        param.setDirection("DECREASE");
        param.setAmount(new BigDecimal("4.00"));

        CommonException ex = assertThrows(CommonException.class, () -> service.adminCreate(param));
        assertTrue(ex.getMessage().contains("余额不足"));
        verify(rechargeMapper, never()).insert(any());
    }

    @Test
    void adminCreatePointsDoesNotInsertRechargeOrder() {
        stubUser(1001L);
        FinanceRechargeAdminCreateParam param = baseParam();
        param.setAssetType("POINTS");
        param.setDirection("INCREASE");
        param.setPayMethod("CASH");
        param.setAmount(new BigDecimal("3"));

        service.adminCreate(param);

        verify(rechargeMapper, never()).insert(any());
        verify(memberWalletApi).adminAdjustPoints(any(MemberWalletChangeParam.class));
    }

    @Test
    void adminCreateRejectsNonIntegerPoints() {
        stubUser(1001L);
        FinanceRechargeAdminCreateParam param = baseParam();
        param.setAssetType("POINTS");
        param.setAmount(new BigDecimal("1.5"));

        CommonException ex = assertThrows(CommonException.class, () -> service.adminCreate(param));
        assertTrue(ex.getMessage().contains("积分必须为整数"));
        verify(rechargeMapper, never()).insert(any());
        verify(memberWalletApi, never()).adminAdjustPoints(any());
    }

    @Test
    void adminCreateIncreaseRejectsInvalidPayMethod() {
        stubUser(1001L);
        FinanceRechargeAdminCreateParam param = baseParam();
        param.setAssetType("BALANCE");
        param.setDirection("INCREASE");
        param.setPayMethod("BITCOIN");

        CommonException ex = assertThrows(CommonException.class, () -> service.adminCreate(param));
        assertTrue(ex.getMessage().contains("支付方式无效"));
        verify(rechargeMapper, never()).insert(any());
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void adminCreateVoucherIncreaseWritesPaidOrderAndVoucherLog() {
        stubPaidInsert();
        stubUser(1001L);
        FinanceRechargeAdminCreateParam param = baseParam();
        param.setAssetType("VOUCHER");
        param.setDirection("INCREASE");
        param.setPayMethod("WECHAT");
        param.setAmount(new BigDecimal("2.00"));

        FinanceRechargeOrder order = service.adminCreate(param);

        assertEquals("VOUCHER", order.getAssetType());
        assertEquals("INCREASE", order.getDirection());
        verify(rechargeMapper).insert(any());
        verify(memberWalletApi).adminAdjustVoucher(argThat(p ->
                p.getOrderId() != null && p.getOrderNo() != null
                        && p.getAmount().compareTo(new BigDecimal("2.00")) == 0));
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void adminCreateVoucherDecreaseWritesPaidOrderAndDebits() {
        stubPaidInsert();
        stubUser(1001L);
        FinanceRechargeAdminCreateParam param = baseParam();
        param.setAssetType("VOUCHER");
        param.setDirection("DECREASE");
        param.setAmount(new BigDecimal("2.00"));

        FinanceRechargeOrder order = service.adminCreate(param);

        assertEquals("DECREASE", order.getDirection());
        assertNull(order.getPayMethod());
        verify(memberWalletApi).adminAdjustVoucher(argThat(p ->
                p.getAmount().compareTo(new BigDecimal("-2.00")) == 0 && p.getOrderId() != null));
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void adminCreateRechargeCreditDecreaseWritesPaidOrderAndDebits() {
        stubPaidInsert();
        stubUser(7L);
        FinanceRechargeAdminCreateParam param = new FinanceRechargeAdminCreateParam();
        param.setUserId(7L);
        param.setAssetType("RECHARGE_CREDIT");
        param.setDirection("DECREASE");
        param.setAmount(new BigDecimal("3.00"));
        param.setRemark("扣充值金");

        FinanceRechargeOrder order = service.adminCreate(param);

        assertEquals("RECHARGE_CREDIT", order.getAssetType());
        assertEquals("DECREASE", order.getDirection());
        assertEquals("20", order.getPayStatus());
        verify(memberWalletApi).adminAdjustRechargeCredit(argThat(p ->
                p.getUserId().equals(7L)
                        && p.getAmount().compareTo(new BigDecimal("-3.00")) == 0
                        && p.getOrderId() != null
                        && "扣充值金".equals(p.getRemark())));
        verify(rechargeMapper).insert(any());
    }

    @Test
    void adminCreateSubsidyDoesNotInsertRechargeOrder() {
        stubUser(1001L);
        FinanceRechargeAdminCreateParam param = baseParam();
        param.setAssetType("SUBSIDY");
        param.setDirection("INCREASE");
        param.setPayMethod("WECHAT");
        param.setAmount(new BigDecimal("6.00"));
        param.setRemark("补贴代充");

        service.adminCreate(param);

        verify(rechargeMapper, never()).insert(any());
        verify(memberWalletApi).adminAdjustSubsidy(argThat(p ->
                p.getUserId().equals(1001L)
                        && p.getAmount().compareTo(new BigDecimal("6.00")) == 0
                        && "WECHAT".equals(p.getPayMethod())
                        && "补贴代充".equals(p.getRemark())));
    }

    @Test
    void adminCreateRefundCreditDoesNotInsertRechargeOrder() {
        stubUser(1001L);
        FinanceRechargeAdminCreateParam param = baseParam();
        param.setAssetType("REFUND_CREDIT");
        param.setDirection("INCREASE");
        param.setPayMethod("CASH");
        param.setAmount(new BigDecimal("8.50"));

        service.adminCreate(param);

        verify(rechargeMapper, never()).insert(any());
        verify(memberWalletApi).adminAdjustRefundCredit(any(MemberWalletChangeParam.class));
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void adminIncreaseRechargeCreditWritesPaidOrderAndCreditsWallet() {
        stubPaidInsert();
        stubUser(7L);
        FinanceRechargeAdminCreateParam param = new FinanceRechargeAdminCreateParam();
        param.setUserId(7L);
        param.setAssetType("RECHARGE_CREDIT");
        param.setDirection("INCREASE");
        param.setAmount(new BigDecimal("20.00"));
        param.setPayMethod("CASH");
        FinanceRechargeOrder order = service.adminCreate(param);
        assertEquals("RECHARGE_CREDIT", order.getAssetType());
        assertEquals("20", order.getPayStatus());
        verify(memberWalletApi).creditRechargeCredit(argThat(p ->
                p.getUserId().equals(7L) && p.getAmount().compareTo(new BigDecimal("20.00")) == 0));
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void markPaidLegacyOrderStillCreditsBalance() {
        FinanceRechargeOrder order = unpaidOrder();
        order.setAssetType(null);
        when(rechargeMapper.selectById(order.getId())).thenReturn(order);
        when(rechargeMapper.update(isNull(), any(Wrapper.class))).thenReturn(1);
        service.markPaid(idOf(order));
        verify(memberWalletApi).creditBalancePlain(any());
        verify(memberWalletApi, never()).creditRechargeCredit(any());
    }

    private void stubUser(Long userId) {
        when(memberProfileApi.resolveToInternalIdLong(String.valueOf(userId))).thenReturn(userId);
        MemberProfileSnapshot snapshot = new MemberProfileSnapshot();
        snapshot.setUserId(userId);
        when(memberProfileApi.getSnapshot(userId)).thenReturn(snapshot);
        when(memberUserExtMapper.selectById(userId)).thenReturn(new MemberUserExt());
    }

    private void stubExtBalance(BigDecimal balance) {
        MemberUserExt ext = new MemberUserExt();
        ext.setId(1L);
        ext.setTenantId("tenant-1");
        ext.setBalance(balance);
        when(memberUserExtMapper.selectByIdForUpdate(1001L)).thenReturn(ext);
    }

    private void stubPaidInsert() {
        when(rechargeMapper.selectOne(any())).thenReturn(null);
        when(rechargeMapper.insert(any())).thenReturn(1);
    }

    private static FinanceRechargeAdminCreateParam baseParam() {
        FinanceRechargeAdminCreateParam param = new FinanceRechargeAdminCreateParam();
        param.setUserId(1001L);
        param.setAmount(new BigDecimal("20.00"));
        return param;
    }

    private static FinanceRechargeOrder unpaidOrder() {
        FinanceRechargeOrder order = new FinanceRechargeOrder();
        order.setId(9001L);
        order.setUserId(7L);
        order.setOrderNo("RC-1");
        order.setAmount(new BigDecimal("20.00"));
        order.setPayStatus("10");
        return order;
    }

    private static FinanceRechargeOrderIdParam idOf(FinanceRechargeOrder order) {
        FinanceRechargeOrderIdParam param = new FinanceRechargeOrderIdParam();
        param.setId(order.getId());
        return param;
    }

    private static JSONObject dict(String value, String extJson) {
        JSONObject row = new JSONObject();
        row.set("dictValue", value);
        row.set("extJson", extJson);
        return row;
    }
}
