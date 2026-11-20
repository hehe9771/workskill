package vip.ql.signin.modular.packagesign.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;
import vip.ql.signin.modular.packagesign.service.MemberFirstOrderSignService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SignInPackageRefundGateTest {

    @Test
    void hasDrawnRewardIgnoresCancelledPackages() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberFirstOrderSign.class);
        MemberFirstOrderSignService firstOrderSignService = mock(MemberFirstOrderSignService.class);
        SignInPackageServiceImpl service = new SignInPackageServiceImpl();
        ReflectionTestUtils.setField(service, "firstOrderSignService", firstOrderSignService);
        MemberFirstOrderSign cancelled = new MemberFirstOrderSign();
        cancelled.setStatus("CANCELLED");
        cancelled.setSignedTimes(1);
        cancelled.setGrantedBalance(BigDecimal.ONE);
        when(firstOrderSignService.list(any(LambdaQueryWrapper.class))).thenReturn(List.of(cancelled));

        assertFalse(service.hasDrawnReward(565412099846994L));
    }
}
