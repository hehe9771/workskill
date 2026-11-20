package vip.ql.signin.modular.packagesign.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.signin.api.result.SignInReassignResult;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;
import vip.ql.signin.modular.packagesign.service.MemberFirstOrderSignService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 签到包改归属：ACTIVE/COMPLETED 改 userId，跳过 CANCELLED。
 */
class SignInPackageReassignTest {

    private SignInPackageServiceImpl service;
    private MemberFirstOrderSignService firstOrderSignService;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberFirstOrderSign.class);
        service = new SignInPackageServiceImpl();
        firstOrderSignService = mock(MemberFirstOrderSignService.class);
        ReflectionTestUtils.setField(service, "firstOrderSignService", firstOrderSignService);
    }

    @Test
    void reassignMovesActiveAndCompleted_skipsCancelled() {
        MemberFirstOrderSign active = pkg(1L, "ACTIVE", 10, 3, "10.00", "4.00");
        MemberFirstOrderSign done = pkg(2L, "COMPLETED", 10, 10, "10.00", "10.00");
        MemberFirstOrderSign cancelled = pkg(3L, "CANCELLED", 10, 0, "10.00", "0.00");
        when(firstOrderSignService.list(any(Wrapper.class))).thenReturn(List.of(active, done, cancelled));
        when(firstOrderSignService.updateById(any())).thenReturn(true);

        SignInReassignResult result = service.reassignByOrder(9L, 100L, 200L);

        ArgumentCaptor<MemberFirstOrderSign> cap = ArgumentCaptor.forClass(MemberFirstOrderSign.class);
        verify(firstOrderSignService, times(2)).updateById(cap.capture());
        assertTrue(cap.getAllValues().stream().allMatch(s -> Long.valueOf(200L).equals(s.getUserId())));
        assertEquals(7, result.getRemainSignTimes()); // 10-3 + 0
        assertEquals(new BigDecimal("6.00"), result.getRemainPoolAmount());
    }

    @Test
    void reassignNoPackageReturnsZeros() {
        when(firstOrderSignService.list(any(Wrapper.class))).thenReturn(List.of());
        SignInReassignResult result = service.reassignByOrder(9L, 100L, 200L);
        assertEquals(0, result.getRemainSignTimes());
        assertEquals(0, result.getRemainPoolAmount().compareTo(BigDecimal.ZERO));
    }

    private static MemberFirstOrderSign pkg(Long id, String status, int totalSignTimes, int signedTimes,
                                            String totalBalanceAmount, String grantedBalance) {
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setId(id);
        sign.setStatus(status);
        sign.setTotalSignTimes(totalSignTimes);
        sign.setSignedTimes(signedTimes);
        sign.setTotalBalanceAmount(new BigDecimal(totalBalanceAmount));
        sign.setGrantedBalance(new BigDecimal(grantedBalance));
        sign.setUserId(100L);
        sign.setOrderId(9L);
        return sign;
    }
}
