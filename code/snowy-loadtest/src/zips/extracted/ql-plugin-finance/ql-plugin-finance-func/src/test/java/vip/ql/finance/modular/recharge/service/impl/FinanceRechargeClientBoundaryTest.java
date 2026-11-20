package vip.ql.finance.modular.recharge.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.recharge.controller.FinanceRechargeClientController;
import vip.ql.finance.modular.recharge.entity.FinanceRechargeOrder;
import vip.ql.finance.modular.recharge.enums.FinanceRechargeDirectionEnum;
import vip.ql.finance.modular.recharge.mapper.FinanceRechargeOrderMapper;
import vip.ql.finance.modular.recharge.param.FinanceRechargeClientCreateParam;
import vip.ql.finance.modular.recharge.param.FinanceRechargeOrderIdParam;
import vip.ql.finance.modular.recharge.param.FinanceRechargeOrderPageParam;
import vip.ql.finance.modular.recharge.result.FinanceRechargeClientResult;
import vip.ql.finance.modular.recharge.service.FinanceRechargeOrderService;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.api.MemberWalletApi;
import vip.ql.member.api.param.MemberWalletChangeParam;
import vip.ql.member.api.result.MemberProfileSnapshot;
import vip.ql.member.modular.balance.entity.MemberBalanceLog;
import vip.ql.member.modular.balance.mapper.MemberBalanceLogMapper;
import vip.ql.member.modular.rechargefund.entity.MemberRechargeFundLog;
import vip.ql.member.modular.rechargefund.mapper.MemberRechargeFundLogMapper;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FinanceRechargeClientBoundaryTest {

    private FinanceRechargeOrderMapper rechargeMapper;
    private MemberWalletApi memberWalletApi;
    private MemberUserExtMapper memberUserExtMapper;
    private FinanceRechargeOrderServiceImpl service;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                FinanceRechargeOrder.class);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addParameter("current", "1");
        request.addParameter("size", "20");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        rechargeMapper = mock(FinanceRechargeOrderMapper.class);
        memberWalletApi = mock(MemberWalletApi.class);
        memberUserExtMapper = mock(MemberUserExtMapper.class);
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
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void myPageIgnoresInjectedUserIdAndReturnsPublicFieldsOnly() {
        FinanceRechargeOrder order = new FinanceRechargeOrder();
        order.setId(9001L);
        order.setUserId(2001L);
        order.setPayTradeNo("internal-trade-no");
        order.setAmount(new BigDecimal("20.00"));
        when(rechargeMapper.selectPage(any(Page.class), any(Wrapper.class))).thenAnswer(invocation -> {
            Page<FinanceRechargeOrder> page = invocation.getArgument(0);
            page.setRecords(List.of(order));
            page.setTotal(1);
            return page;
        });
        FinanceRechargeOrderPageParam param = new FinanceRechargeOrderPageParam();
        param.setUserId(2L);

        Page<FinanceRechargeClientResult> result = service.clientPage(2001L, param);

        ArgumentCaptor<QueryWrapper<FinanceRechargeOrder>> captor = ArgumentCaptor.forClass(QueryWrapper.class);
        verify(rechargeMapper).selectPage(any(Page.class), captor.capture());
        QueryWrapper<FinanceRechargeOrder> query = captor.getValue();
        assertTrue(query.getSqlSegment().contains("user_id"));
        assertTrue(query.getParamNameValuePairs().containsValue(2001L));
        assertFalse(query.getParamNameValuePairs().containsValue("other-user"));
        assertEquals(9001L, result.getRecords().get(0).getId());
        assertFalse(hasField(FinanceRechargeClientResult.class, "userId"));
        assertFalse(hasField(FinanceRechargeClientResult.class, "payTradeNo"));
        assertFalse(hasField(FinanceRechargeClientResult.class, "tenantId"));
        assertFalse(hasField(FinanceRechargeClientResult.class, "updateUser"));
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void clientPageKeepsNullOrIncreaseDirectionWhileAdminPageDoesNotFilter() {
        when(rechargeMapper.selectPage(any(Page.class), any(Wrapper.class))).thenAnswer(invocation -> {
            Page<FinanceRechargeOrder> page = invocation.getArgument(0);
            page.setRecords(List.of());
            page.setTotal(0);
            return page;
        });
        String increase = FinanceRechargeDirectionEnum.INCREASE.getValue();
        String decrease = FinanceRechargeDirectionEnum.DECREASE.getValue();

        service.clientPage(2001L, new FinanceRechargeOrderPageParam());
        service.page(new FinanceRechargeOrderPageParam());

        ArgumentCaptor<QueryWrapper<FinanceRechargeOrder>> captor = ArgumentCaptor.forClass(QueryWrapper.class);
        verify(rechargeMapper, times(2)).selectPage(any(Page.class), captor.capture());
        QueryWrapper<FinanceRechargeOrder> clientQuery = captor.getAllValues().get(0);
        QueryWrapper<FinanceRechargeOrder> adminQuery = captor.getAllValues().get(1);
        String clientSql = clientQuery.getSqlSegment();
        assertTrue(clientSql.contains("direction"));
        assertTrue(clientSql.contains("IS NULL"));
        assertTrue(clientSql.contains("OR"));
        assertTrue(clientQuery.getParamNameValuePairs().containsValue(increase));
        assertFalse(clientQuery.getParamNameValuePairs().containsValue(decrease));
        String adminSql = adminQuery.getSqlSegment();
        assertFalse(adminSql.contains("direction"));
        assertFalse(adminQuery.getParamNameValuePairs().containsValue(increase));
        assertFalse(adminQuery.getParamNameValuePairs().containsValue(decrease));
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void adminPageFillsCidAndNicknameFromMemberProfile() {
        FinanceRechargeOrder order = new FinanceRechargeOrder();
        order.setId(9001L);
        order.setUserId(2104383329456533505L);
        when(rechargeMapper.selectPage(any(Page.class), any(Wrapper.class))).thenAnswer(invocation -> {
            Page<FinanceRechargeOrder> page = invocation.getArgument(0);
            page.setRecords(List.of(order));
            page.setTotal(1);
            return page;
        });
        MemberProfileSnapshot snapshot = new MemberProfileSnapshot();
        snapshot.setUserId(order.getUserId());
        snapshot.setCid(900000052);
        snapshot.setName("qltest20");
        MemberProfileApi memberProfileApi = mock(MemberProfileApi.class);
        when(memberProfileApi.listSnapshots(any())).thenReturn(List.of(snapshot));
        ReflectionTestUtils.setField(service, "memberProfileApi", memberProfileApi);

        Page<FinanceRechargeOrder> page = service.page(new FinanceRechargeOrderPageParam());

        FinanceRechargeOrder row = page.getRecords().get(0);
        assertEquals(900000052, row.getCid());
        assertEquals("qltest20", row.getUserName());
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void adminPageFiltersRechargeByNicknameAndPhone() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberClientUser.class);
        MemberClientUserMapper memberClientUserMapper = mock(MemberClientUserMapper.class);
        MemberClientUser user = new MemberClientUser();
        user.setId(2104383329456533505L);
        when(memberClientUserMapper.selectList(any())).thenReturn(List.of(user));
        ReflectionTestUtils.setField(service, "memberClientUserMapper", memberClientUserMapper);
        when(rechargeMapper.selectPage(any(Page.class), any(Wrapper.class))).thenAnswer(invocation -> {
            Page<FinanceRechargeOrder> page = invocation.getArgument(0);
            page.setRecords(List.of());
            page.setTotal(0);
            return page;
        });
        FinanceRechargeOrderPageParam param = new FinanceRechargeOrderPageParam();
        param.setUserName("qltest");
        param.setPhone("13800138000");

        service.page(param);

        ArgumentCaptor<QueryWrapper<FinanceRechargeOrder>> captor = ArgumentCaptor.forClass(QueryWrapper.class);
        verify(rechargeMapper).selectPage(any(Page.class), captor.capture());
        assertTrue(captor.getValue().getSqlSegment().contains("IN"));
        assertTrue(captor.getValue().getParamNameValuePairs().containsValue(user.getId()));
        verify(memberClientUserMapper).selectList(any());
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void adminPageReturnsEmptyWhenNicknameMisses() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberClientUser.class);
        MemberClientUserMapper memberClientUserMapper = mock(MemberClientUserMapper.class);
        when(memberClientUserMapper.selectList(any())).thenReturn(List.of());
        ReflectionTestUtils.setField(service, "memberClientUserMapper", memberClientUserMapper);
        when(rechargeMapper.selectPage(any(Page.class), any(Wrapper.class))).thenAnswer(invocation -> {
            Page<FinanceRechargeOrder> page = invocation.getArgument(0);
            page.setRecords(List.of());
            page.setTotal(0);
            return page;
        });
        FinanceRechargeOrderPageParam param = new FinanceRechargeOrderPageParam();
        param.setUserName("不存在的昵称");

        service.page(param);

        ArgumentCaptor<QueryWrapper<FinanceRechargeOrder>> captor = ArgumentCaptor.forClass(QueryWrapper.class);
        verify(rechargeMapper).selectPage(any(Page.class), captor.capture());
        QueryWrapper<FinanceRechargeOrder> query = captor.getValue();
        assertTrue(query.getSqlSegment().contains("user_id"), query.getSqlSegment());
        assertTrue(query.getParamNameValuePairs().values().stream().anyMatch(value -> "-1".equals(String.valueOf(value))),
                query.getParamNameValuePairs().toString());
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void clientPageIgnoresNicknameAndPhone() {
        MemberClientUserMapper memberClientUserMapper = mock(MemberClientUserMapper.class);
        ReflectionTestUtils.setField(service, "memberClientUserMapper", memberClientUserMapper);
        when(rechargeMapper.selectPage(any(Page.class), any(Wrapper.class))).thenAnswer(invocation -> {
            Page<FinanceRechargeOrder> page = invocation.getArgument(0);
            page.setRecords(List.of());
            page.setTotal(0);
            return page;
        });
        FinanceRechargeOrderPageParam param = new FinanceRechargeOrderPageParam();
        param.setUserName("qltest");
        param.setPhone("13800138000");

        service.clientPage(2001L, param);

        verify(memberClientUserMapper, never()).selectList(any());
    }

    @Test
    void createAlwaysBindsAuthenticatedUser() {
        when(memberUserExtMapper.selectById(2001L)).thenReturn(new MemberUserExt());
        when(rechargeMapper.selectOne(any())).thenReturn(null);
        when(rechargeMapper.insert(any())).thenReturn(1);
        FinanceRechargeClientCreateParam param = new FinanceRechargeClientCreateParam();
        param.setAmount(new BigDecimal("50.00"));

        FinanceRechargeClientResult result = service.clientCreate(2001L, param);

        ArgumentCaptor<FinanceRechargeOrder> captor = ArgumentCaptor.forClass(FinanceRechargeOrder.class);
        verify(rechargeMapper).insert(captor.capture());
        assertEquals(2001L, captor.getValue().getUserId());
        assertEquals("10", captor.getValue().getPayStatus());
        assertEquals(new BigDecimal("50.00"), result.getAmount());
    }

    @Test
    void incompleteClientRechargeWritePathIsClosed() {
        FinanceRechargeOrderService rechargeService = mock(FinanceRechargeOrderService.class);
        FinanceRechargeClientController controller = new FinanceRechargeClientController();
        ReflectionTestUtils.setField(controller, "financeRechargeOrderService", rechargeService);
        FinanceRechargeClientCreateParam param = new FinanceRechargeClientCreateParam();
        param.setAmount(BigDecimal.TEN);

        assertThrows(CommonException.class, () -> controller.create(param));

        verify(rechargeService, never()).clientCreate(any(), any());
    }

    @Test
    void markPaidClaimsOrderOnceAndCreditsLockedBalanceAtomically() {
        FinanceRechargeOrder order = unpaidOrder();
        when(rechargeMapper.selectById(9001L)).thenReturn(order);
        when(rechargeMapper.update(isNull(), any(Wrapper.class))).thenReturn(1);

        service.markPaid(idParam());

        verify(memberWalletApi).creditBalancePlain(any(MemberWalletChangeParam.class));
    }

    @Test
    void markPaidCasLoserDoesNotCreditAgain() {
        FinanceRechargeOrder unpaid = unpaidOrder();
        FinanceRechargeOrder paid = unpaidOrder();
        paid.setPayStatus("20");
        when(rechargeMapper.selectById(9001L)).thenReturn(unpaid, paid);
        when(rechargeMapper.update(isNull(), any(Wrapper.class))).thenReturn(0);

        service.markPaid(idParam());

        verify(memberWalletApi, never()).creditBalancePlain(any());
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void adminPageFillsRemarkAndBalanceAfterFromLedger() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberRechargeFundLog.class);
        Date createTime = Date.from(LocalDate.of(2026, 10, 5).atStartOfDay(ZoneId.systemDefault()).toInstant());
        FinanceRechargeOrder balance = new FinanceRechargeOrder();
        balance.setId(11L);
        balance.setUserId(1L);
        balance.setAssetType("BALANCE");
        balance.setCreateTime(createTime);
        FinanceRechargeOrder credit = new FinanceRechargeOrder();
        credit.setId(22L);
        credit.setUserId(1L);
        credit.setAssetType("RECHARGE_CREDIT");
        credit.setCreateTime(createTime);
        when(rechargeMapper.selectPage(any(Page.class), any(Wrapper.class))).thenAnswer(invocation -> {
            Page<FinanceRechargeOrder> page = invocation.getArgument(0);
            page.setRecords(List.of(balance, credit));
            page.setTotal(2);
            return page;
        });
        MemberProfileApi memberProfileApi = mock(MemberProfileApi.class);
        when(memberProfileApi.listSnapshots(any())).thenReturn(List.of());
        ReflectionTestUtils.setField(service, "memberProfileApi", memberProfileApi);

        MemberBalanceLog older = new MemberBalanceLog();
        older.setId(50L);
        older.setOrderId(11L);
        older.setAfterBalance(new BigDecimal("1.00"));
        older.setRemark("旧备注");
        MemberBalanceLog newer = new MemberBalanceLog();
        newer.setId(100L);
        newer.setOrderId(11L);
        newer.setAfterBalance(new BigDecimal("88.50"));
        newer.setRemark("线下补录");
        MemberBalanceLogMapper balanceMapper = mock(MemberBalanceLogMapper.class);
        when(balanceMapper.selectByOrderIds(eq("member_balance_log_202610"), any())).thenReturn(List.of(older, newer));
        ReflectionTestUtils.setField(service, "memberBalanceLogMapper", balanceMapper);

        MemberRechargeFundLog creditLog = new MemberRechargeFundLog();
        creditLog.setId(200L);
        creditLog.setOrderId(22L);
        creditLog.setAfterRechargeCredit(new BigDecimal("30.00"));
        creditLog.setRemark("充值金");
        MemberRechargeFundLogMapper creditMapper = mock(MemberRechargeFundLogMapper.class);
        when(creditMapper.selectList(any())).thenReturn(List.of(creditLog));
        ReflectionTestUtils.setField(service, "memberRechargeFundLogMapper", creditMapper);

        Page<FinanceRechargeOrder> page = service.page(new FinanceRechargeOrderPageParam());

        FinanceRechargeOrder balanceRow = page.getRecords().get(0);
        assertEquals(new BigDecimal("88.50"), balanceRow.getBalanceAfter());
        assertEquals("线下补录", balanceRow.getRemark());
        FinanceRechargeOrder creditRow = page.getRecords().get(1);
        assertEquals(new BigDecimal("30.00"), creditRow.getBalanceAfter());
        assertEquals("充值金", creditRow.getRemark());
        verify(balanceMapper).selectByOrderIds(eq("member_balance_log_202610"), any());
    }

    private static FinanceRechargeOrder unpaidOrder() {
        FinanceRechargeOrder order = new FinanceRechargeOrder();
        order.setId(9001L);
        order.setUserId(1001L);
        order.setOrderNo("RC-1");
        order.setAmount(new BigDecimal("20.00"));
        order.setPayStatus("10");
        return order;
    }

    private static FinanceRechargeOrderIdParam idParam() {
        FinanceRechargeOrderIdParam param = new FinanceRechargeOrderIdParam();
        param.setId(9001L);
        return param;
    }

    private static boolean hasField(Class<?> type, String fieldName) {
        try {
            type.getDeclaredField(fieldName);
            return true;
        } catch (NoSuchFieldException ignored) {
            return false;
        }
    }
}
