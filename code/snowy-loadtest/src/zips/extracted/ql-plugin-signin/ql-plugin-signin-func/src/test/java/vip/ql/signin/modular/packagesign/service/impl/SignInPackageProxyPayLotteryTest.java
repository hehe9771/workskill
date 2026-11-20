package vip.ql.signin.modular.packagesign.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.signin.api.SignInSupport;
import vip.ql.signin.api.param.GrantSignPackageParam;
import vip.ql.signin.api.result.SignInRules;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;
import vip.ql.signin.modular.packagesign.service.MemberFirstOrderSignService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 代付代抽：grantPackage 归属 Y vs N。
 */
class SignInPackageProxyPayLotteryTest {

    private SignInPackageServiceImpl service;
    private MemberFirstOrderSignService firstOrderSignService;
    private SignInSupport signInSupport;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberFirstOrderSign.class);
        service = new SignInPackageServiceImpl();
        firstOrderSignService = mock(MemberFirstOrderSignService.class);
        signInSupport = mock(SignInSupport.class);
        ReflectionTestUtils.setField(service, "firstOrderSignService", firstOrderSignService);
        ReflectionTestUtils.setField(service, "signInSupport", signInSupport);

        SignInRules rules = new SignInRules();
        rules.setDefaultBalanceRatio(93);
        rules.setDefaultVoucherRatio(7);
        rules.setDefaultSignTimes(24);
        when(signInSupport.getRules()).thenReturn(rules);
        when(firstOrderSignService.count(any())).thenReturn(0L);
        when(firstOrderSignService.save(any(MemberFirstOrderSign.class))).thenReturn(true);
    }

    @Test
    void grantPackage_proxyPayLotteryY_assignsProxyPayer() {
        service.grantPackage(param("Y", 570469295324262L));
        MemberFirstOrderSign saved = captureSavedSign();
        assertEquals(570469295324262L, saved.getUserId());
        assertEquals("COMMISSION", saved.getActualAccount());
        assertEquals("PROVIDER", saved.getMatchedRole());
    }

    @Test
    void grantPackage_proxyPayLotteryN_assignsBuyer() {
        service.grantPackage(param("N", 570469295324262L));
        assertEquals(245524119L, captureSavedSign().getUserId());
    }

    @Test
    void grantPackage_proxyPayLotteryY_withoutProxyPayer_assignsBuyer() {
        service.grantPackage(param("Y", null));
        assertEquals(245524119L, captureSavedSign().getUserId());
    }

    private MemberFirstOrderSign captureSavedSign() {
        ArgumentCaptor<MemberFirstOrderSign> captor = ArgumentCaptor.forClass(MemberFirstOrderSign.class);
        verify(firstOrderSignService).save(captor.capture());
        return captor.getValue();
    }

    private static GrantSignPackageParam param(String proxyPayLottery, Long proxyPayerId) {
        GrantSignPackageParam p = new GrantSignPackageParam();
        p.setTenantId("-1");
        p.setBuyerUserId(245524119L);
        p.setProxyPayerId(proxyPayerId);
        p.setProxyPayLottery(proxyPayLottery);
        p.setOrderId(1207111310L);
        p.setProductId(1051831597L);
        p.setPayAmount(new BigDecimal("100.00"));
        p.setBalanceRatio(93);
        p.setVoucherRatio(7);
        p.setSignTimes(24);
        p.setLotteryAccount("COMMISSION");
        p.setMatchedRole("PROVIDER");
        return p;
    }
}
