package vip.ql.signin.modular.packagesign.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.tdengine.TdengineOutboxService;
import vip.ql.common.tdengine.TdengineProperties;
import vip.ql.signin.api.SignInSupport;
import vip.ql.signin.api.result.SignInRules;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;
import vip.ql.signin.modular.packagesign.service.MemberFirstOrderSignService;
import vip.ql.signin.modular.packagesign.td.TdengineRedPacketSignMirror;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SignInPackageRedPacketEnqueueTest {

    @Test
    void signInEnqueuesRedPacketSignAndCreditsBalance() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberFirstOrderSign.class);
        SignInPackageServiceImpl service = new SignInPackageServiceImpl();
        MemberFirstOrderSignService firstOrderSignService = mock(MemberFirstOrderSignService.class);
        SignInSupport signInSupport = mock(SignInSupport.class);
        TdengineOutboxService outbox = mock(TdengineOutboxService.class);
        TdengineProperties properties = new TdengineProperties();
        properties.setAppId(10021);
        ReflectionTestUtils.setField(service, "firstOrderSignService", firstOrderSignService);
        ReflectionTestUtils.setField(service, "signInSupport", signInSupport);
        ReflectionTestUtils.setField(service, "redPacketSignMirror", new TdengineRedPacketSignMirror(outbox, properties));
        when(signInSupport.getRules()).thenReturn(rules());
        when(signInSupport.findOrderNo(1207111310L)).thenReturn("NO1");
        when(firstOrderSignService.updateById(any())).thenReturn(true);
        when(signInSupport.countRewardLogsByPackageId(eq(4547896799571L), eq(106722416L), any(), any()))
                .thenReturn(0L);
        when(firstOrderSignService.list(any(Wrapper.class))).thenReturn(List.of(activePackage()));

        service.signIn(4547896799571L, "BALANCE");

        verify(signInSupport).creditBalance(eq(4547896799571L), any(), eq(1207111310L), eq("NO1"), eq(106722416L));
        org.mockito.ArgumentCaptor<String> sql = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(outbox).enqueue(eq("red_packet_sign_log"), eq("rp_10021_4547896799571"),
                eq("red_packet_sign_event"), anyLong(), sql.capture());
        assertTrue(sql.getValue().contains("package_id"));
        assertTrue(sql.getValue().contains("106722416"));
        assertTrue(sql.getValue().contains("'BALANCE'"));
    }

    private static SignInRules rules() {
        SignInRules rules = new SignInRules();
        rules.setDailySignLimit(1);
        rules.setLastDayPayoutRemain(false);
        SignInRules.LotteryTier tier = new SignInRules.LotteryTier();
        tier.setMultiplier(1.0);
        tier.setWeight(100);
        rules.setLotteryTiers(List.of(tier));
        return rules;
    }

    private static MemberFirstOrderSign activePackage() {
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setId(106722416L);
        sign.setUserId(836031825L);
        sign.setOrderId(1207111310L);
        sign.setStatus("ACTIVE");
        sign.setTotalSignTimes(24);
        sign.setSignedTimes(0);
        sign.setTotalBalanceAmount(new BigDecimal("93.00"));
        sign.setGrantedBalance(BigDecimal.ZERO);
        sign.setActualAccount("BALANCE");
        sign.setCreateTime(new Date());
        return sign;
    }
}
