package vip.ql.finance.modular.dashboard.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.finance.modular.dashboard.param.FinanceRedPacketOrderPageParam;
import vip.ql.finance.modular.dashboard.result.FinanceRedPacketOrderView;
import vip.ql.member.api.MemberWalletApi;
import vip.ql.member.modular.balance.entity.MemberBalanceLog;
import vip.ql.member.modular.subsidy.entity.MemberSubsidyLog;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;
import vip.ql.order.api.OrderApi;
import vip.ql.order.modular.manage.entity.ShopOrder;
import vip.ql.signin.api.SignInApi;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FinanceDashboardRedPacketOrderPageTest {

    private final SignInApi signInApi = mock(SignInApi.class);
    private final OrderApi orderApi = mock(OrderApi.class);
    private final MemberUserExtMapper memberUserExtMapper = mock(MemberUserExtMapper.class);
    private final MemberClientUserMapper memberClientUserMapper = mock(MemberClientUserMapper.class);
    private final MemberWalletApi memberWalletApi = mock(MemberWalletApi.class);
    private FinanceDashboardServiceImpl service;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberBalanceLog.class);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberSubsidyLog.class);
        service = new FinanceDashboardServiceImpl();
        ReflectionTestUtils.setField(service, "signInApi", signInApi);
        ReflectionTestUtils.setField(service, "orderApi", orderApi);
        ReflectionTestUtils.setField(service, "memberUserExtMapper", memberUserExtMapper);
        ReflectionTestUtils.setField(service, "memberClientUserMapper", memberClientUserMapper);
        ReflectionTestUtils.setField(service, "memberWalletApi", memberWalletApi);
        when(memberWalletApi.lastBalanceLogTime(any())).thenReturn(null);
        when(memberWalletApi.lastSubsidyLogTime(any())).thenReturn(null);
        when(orderApi.listFirstOrderLotteryAllocs(any(), any(), any(), any())).thenReturn(List.of());
        when(memberUserExtMapper.selectBatchIds(any())).thenReturn(List.of());
        when(memberClientUserMapper.selectBatchIds(any())).thenReturn(List.of());
    }

    @Test
    void redPacketOrderPageLoadsOrdersByIdsOnce() {
        MemberFirstOrderSign s1 = sign(2001L, 1001L, 101L);
        MemberFirstOrderSign s2 = sign(2002L, 1002L, 102L);
        Page<MemberFirstOrderSign> signPage = new Page<>(1, 10, 2);
        signPage.setRecords(List.of(s1, s2));
        when(signInApi.pagePackages(any())).thenReturn(signPage);

        ShopOrder order1 = order(101L, "NO-1", "99.00");
        ShopOrder order2 = order(102L, "NO-2", "88.00");
        when(orderApi.listByIds(any())).thenReturn(List.of(order1, order2));

        Page<FinanceRedPacketOrderView> result;
        try (MockedStatic<CommonPageRequest> mocked = mockStatic(CommonPageRequest.class)) {
            mocked.when(CommonPageRequest::defaultPage).thenReturn(new Page<>(1, 10));
            result = service.redPacketOrderPage(new FinanceRedPacketOrderPageParam());
        }

        assertEquals(2, result.getRecords().size());
        assertEquals("NO-1", result.getRecords().get(0).getOrderNo());
        assertEquals(0, new BigDecimal("99.00").compareTo(result.getRecords().get(0).getOrderAmount()));
        assertEquals("NO-2", result.getRecords().get(1).getOrderNo());
        verify(orderApi, times(1)).listByIds(any());
        verify(orderApi, never()).getById(any());
    }

    private static MemberFirstOrderSign sign(Long id, Long userId, Long orderId) {
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setId(id);
        sign.setUserId(userId);
        sign.setOrderId(orderId);
        sign.setTotalSignTimes(7);
        sign.setSignedTimes(1);
        sign.setTotalBalanceAmount(new BigDecimal("70"));
        sign.setGrantedBalance(new BigDecimal("10"));
        sign.setStatus("ACTIVE");
        return sign;
    }

    private static ShopOrder order(Long id, String orderNo, String amount) {
        ShopOrder order = new ShopOrder();
        order.setId(id);
        order.setOrderNo(orderNo);
        order.setTotalAmount(new BigDecimal(amount));
        return order;
    }
}
