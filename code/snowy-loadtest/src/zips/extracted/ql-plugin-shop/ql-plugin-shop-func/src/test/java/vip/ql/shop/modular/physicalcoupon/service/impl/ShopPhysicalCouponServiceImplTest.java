package vip.ql.shop.modular.physicalcoupon.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.biz.modular.investment.api.BenefitIssueApi;
import vip.ql.common.benefit.QlBenefitProperties;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.biz.modular.investment.enums.BizBenefitTriggerEventEnum;
import vip.ql.biz.modular.investment.mapper.BizRoleMapper;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleAccountService;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.api.result.MemberProfileSnapshot;
import vip.ql.member.modular.user.enums.MemberIdentityTagEnum;
import vip.ql.signin.api.SignInApi;
import vip.ql.order.modular.manage.entity.ShopOrder;
import vip.ql.shop.modular.physicalcoupon.entity.ShopPhysicalCouponHolding;
import vip.ql.shop.modular.physicalcoupon.entity.ShopPhysicalCouponRedeem;
import vip.ql.shop.modular.physicalcoupon.entity.ShopPhysicalCouponTemplate;
import vip.ql.shop.modular.physicalcoupon.entity.ShopPhysicalCouponTransfer;
import vip.ql.shop.modular.physicalcoupon.entity.ShopPhysicalCouponTransferShare;
import vip.ql.shop.modular.physicalcoupon.mapper.ShopPhysicalCouponHoldingMapper;
import vip.ql.shop.modular.physicalcoupon.mapper.ShopPhysicalCouponRedeemMapper;
import vip.ql.shop.modular.physicalcoupon.mapper.ShopPhysicalCouponTemplateMapper;
import vip.ql.shop.modular.physicalcoupon.mapper.ShopPhysicalCouponTransferMapper;
import vip.ql.shop.modular.physicalcoupon.mapper.ShopPhysicalCouponTransferShareMapper;
import vip.ql.shop.modular.physicalcoupon.param.ShopPhysicalCouponRedeemParam;
import vip.ql.shop.modular.physicalcoupon.param.ShopPhysicalCouponTransferParam;
import vip.ql.shop.modular.physicalcoupon.param.ShopPhysicalCouponTransferShareCreateParam;
import vip.ql.shop.modular.physicalcoupon.result.ShopPhysicalCouponTransferShareCreateResult;
import vip.ql.shop.modular.physicalcoupon.result.ShopPhysicalCouponTransferSharePreviewResult;
import vip.ql.shop.modular.physicalcoupon.result.ShopPhysicalCouponTransferShareQrcodeResult;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Batch G Task G3: 实物券发放 / 转赠 / 核销 / 非下线待抽红包划转。
 */
class ShopPhysicalCouponServiceImplTest {

    private ShopPhysicalCouponServiceImpl service;
    private ShopPhysicalCouponHoldingMapper holdingMapper;
    private ShopPhysicalCouponTransferMapper transferMapper;
    private ShopPhysicalCouponTransferShareMapper transferShareMapper;
    private ShopPhysicalCouponRedeemMapper redeemMapper;
    private MemberProfileApi memberProfileApi;
    private FinanceRoleAccountService financeRoleAccountService;
    private BizRoleMapper bizRoleMapper;
    private SignInApi signInApi;
    private BenefitIssueApi benefitIssueApi;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                ShopPhysicalCouponTemplate.class);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                ShopPhysicalCouponHolding.class);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                ShopPhysicalCouponTransferShare.class);

        service = spy(new ShopPhysicalCouponServiceImpl());
        holdingMapper = mock(ShopPhysicalCouponHoldingMapper.class);
        transferMapper = mock(ShopPhysicalCouponTransferMapper.class);
        transferShareMapper = mock(ShopPhysicalCouponTransferShareMapper.class);
        redeemMapper = mock(ShopPhysicalCouponRedeemMapper.class);
        memberProfileApi = mock(MemberProfileApi.class);
        financeRoleAccountService = mock(FinanceRoleAccountService.class);
        bizRoleMapper = mock(BizRoleMapper.class);
        signInApi = mock(SignInApi.class);
        benefitIssueApi = mock(BenefitIssueApi.class);
        ShopPhysicalCouponTemplateMapper templateMapper = mock(ShopPhysicalCouponTemplateMapper.class);

        ReflectionTestUtils.setField(service, "baseMapper", templateMapper);
        ReflectionTestUtils.setField(service, "holdingMapper", holdingMapper);
        ReflectionTestUtils.setField(service, "transferMapper", transferMapper);
        ReflectionTestUtils.setField(service, "transferShareMapper", transferShareMapper);
        ReflectionTestUtils.setField(service, "redeemMapper", redeemMapper);
        ReflectionTestUtils.setField(service, "memberProfileApi", memberProfileApi);
        ReflectionTestUtils.setField(service, "signInApi", signInApi);
        ReflectionTestUtils.setField(service, "financeRoleAccountService", financeRoleAccountService);
        ReflectionTestUtils.setField(service, "bizRoleMapper", bizRoleMapper);
        ReflectionTestUtils.setField(service, "benefitIssueApi", benefitIssueApi);
        when(memberProfileApi.bindIfAbsent(anyLong(), anyLong())).thenReturn(true);
        when(memberProfileApi.resolveToInternalIdLong(anyString()))
                .thenAnswer(inv -> Long.valueOf(inv.getArgument(0)));
        when(transferShareMapper.claimUsed(anyLong(), anyLong())).thenReturn(1);
        when(transferShareMapper.claimCancelled(anyLong())).thenReturn(1);
        when(transferShareMapper.claimExpired(anyLong())).thenReturn(1);
        ReflectionTestUtils.setField(service, "h5Origin", "https://h5.example.com");
        ReflectionTestUtils.setField(service, "transferShareExpireDays", 7);
        QlBenefitProperties benefitProperties = new QlBenefitProperties();
        benefitProperties.setLegacyFallback(true);
        ReflectionTestUtils.setField(service, "qlBenefitProperties", benefitProperties);
        when(benefitIssueApi.hasProductBindings(any(), anyString())).thenReturn(false);
    }

    @Test
    void issueOnPaySuccess_proxyPay_issuesToProxyPayer_multipliedByLineQty() {
        ShopPhysicalCouponTemplate tpl = template(3001L, 4001L, 400);
        doReturn(List.of(tpl)).when(service).list(any(LambdaQueryWrapper.class));
        when(holdingMapper.selectCount(any())).thenReturn(0L);
        when(holdingMapper.selectOne(any())).thenReturn(null);

        ShopOrder order = new ShopOrder();
        order.setId(5002L);
        order.setUserId(2001L);
        order.setProxyPayerId(20001L);
        order.setTenantId("-1");

        service.issueOnPaySuccess(order, 4001L, 2);

        ArgumentCaptor<ShopPhysicalCouponHolding> cap = ArgumentCaptor.forClass(ShopPhysicalCouponHolding.class);
        verify(holdingMapper).insert(cap.capture());
        assertEquals(20001L, cap.getValue().getUserId());
        assertEquals(20001L, cap.getValue().getIssuerUserId());
        assertEquals(800, cap.getValue().getQuantity());
        assertEquals(3001L, cap.getValue().getTemplateId());
    }

    @Test
    void issueOnPaySuccess_noProxy_issuesToBuyer() {
        ShopPhysicalCouponTemplate tpl = template(3001L, 4001L, 10);
        doReturn(List.of(tpl)).when(service).list(any(LambdaQueryWrapper.class));
        when(holdingMapper.selectCount(any())).thenReturn(0L);
        when(holdingMapper.selectOne(any())).thenReturn(null);

        ShopOrder order = new ShopOrder();
        order.setId(5003L);
        order.setUserId(2001L);
        order.setTenantId("-1");

        service.issueOnPaySuccess(order, 4001L, 1);

        ArgumentCaptor<ShopPhysicalCouponHolding> cap = ArgumentCaptor.forClass(ShopPhysicalCouponHolding.class);
        verify(holdingMapper).insert(cap.capture());
        assertEquals(2001L, cap.getValue().getUserId());
        assertEquals(2001L, cap.getValue().getIssuerUserId());
        assertEquals(10, cap.getValue().getQuantity());
    }

    @Test
    void transfer_debitsFromAndCreditsTo_anyUser() {
        ShopPhysicalCouponTemplate tpl = template(3001L, 4001L, 10);
        doReturn(tpl).when(service).getById(3001L);

        ShopPhysicalCouponHolding from = holding(7003L, 1003L, 3001L, 50, 8001L);
        when(holdingMapper.selectList(any())).thenReturn(List.of(from));
        when(holdingMapper.debitQty(7003L, 5)).thenReturn(1);
        when(holdingMapper.selectOne(any())).thenReturn(null);

        ShopPhysicalCouponTransferParam param = new ShopPhysicalCouponTransferParam();
        param.setToUserId(1004L);
        param.setTemplateId(3001L);
        param.setQuantity(5);

        service.transfer(1003L, param);

        verify(holdingMapper).debitQty(7003L, 5);
        ArgumentCaptor<ShopPhysicalCouponHolding> creditCap = ArgumentCaptor.forClass(ShopPhysicalCouponHolding.class);
        verify(holdingMapper).insert(creditCap.capture());
        assertEquals(1004L, creditCap.getValue().getUserId());
        assertEquals(8001L, creditCap.getValue().getIssuerUserId());
        assertEquals(5, creditCap.getValue().getQuantity());

        ArgumentCaptor<ShopPhysicalCouponTransfer> logCap = ArgumentCaptor.forClass(ShopPhysicalCouponTransfer.class);
        verify(transferMapper).insert(logCap.capture());
        assertEquals(1003L, logCap.getValue().getFromUserId());
        assertEquals(1004L, logCap.getValue().getToUserId());
        verify(memberProfileApi).bindIfAbsent(1004L, 1003L);
    }

    @Test
    void transfer_resolvesUserCodeToInternalId() {
        ShopPhysicalCouponTemplate tpl = template(3001L, 4001L, 10);
        doReturn(tpl).when(service).getById(3001L);

        ShopPhysicalCouponHolding from = holding(7003L, 1003L, 3001L, 50, 8001L);
        when(holdingMapper.selectList(any())).thenReturn(List.of(from));
        when(holdingMapper.debitQty(7003L, 5)).thenReturn(1);
        when(holdingMapper.selectOne(any())).thenReturn(null);
        when(memberProfileApi.resolveToInternalIdLong("2139818")).thenReturn(1004L);

        ShopPhysicalCouponTransferParam param = new ShopPhysicalCouponTransferParam();
        param.setToUserId(2139818L);
        param.setTemplateId(3001L);
        param.setQuantity(5);

        service.transfer(1003L, param);

        ArgumentCaptor<ShopPhysicalCouponHolding> creditCap = ArgumentCaptor.forClass(ShopPhysicalCouponHolding.class);
        verify(holdingMapper).insert(creditCap.capture());
        assertEquals(1004L, creditCap.getValue().getUserId());
        verify(memberProfileApi).bindIfAbsent(1004L, 1003L);
    }

    @Test
    void transfer_referrerFailure_doesNotRollbackHolding() {
        ShopPhysicalCouponTemplate tpl = template(3001L, 4001L, 10);
        doReturn(tpl).when(service).getById(3001L);

        ShopPhysicalCouponHolding from = holding(7003L, 1003L, 3001L, 50, 8001L);
        when(holdingMapper.selectList(any())).thenReturn(List.of(from));
        when(holdingMapper.debitQty(7003L, 5)).thenReturn(1);
        when(holdingMapper.selectOne(any())).thenReturn(null);
        // bindIfAbsent 吞异常后返回 false；持仓与流水仍提交
        when(memberProfileApi.bindIfAbsent(1004L, 1003L)).thenReturn(false);

        ShopPhysicalCouponTransferParam param = new ShopPhysicalCouponTransferParam();
        param.setToUserId(1004L);
        param.setTemplateId(3001L);
        param.setQuantity(5);

        assertDoesNotThrow(() -> service.transfer(1003L, param));
        verify(holdingMapper).debitQty(7003L, 5);
        verify(holdingMapper).insert(argThat(h -> java.util.Objects.equals(1004L, h.getUserId()) && h.getQuantity() == 5));
        verify(transferMapper).insert(any(ShopPhysicalCouponTransfer.class));
        verify(memberProfileApi).bindIfAbsent(1004L, 1003L);
    }

    @Test
    void transfer_aggregatesAcrossSplitHoldings() {
        ShopPhysicalCouponTemplate tpl = template(3001L, 4001L, 10);
        doReturn(tpl).when(service).getById(3001L);

        ShopPhysicalCouponHolding h1 = holding(7001L, 1003L, 3001L, 3, 8001L);
        ShopPhysicalCouponHolding h2 = holding(7002L, 1003L, 3001L, 4, 8001L);
        when(holdingMapper.selectList(any())).thenReturn(List.of(h1, h2));
        when(holdingMapper.debitQty(7001L, 3)).thenReturn(1);
        when(holdingMapper.debitQty(7002L, 2)).thenReturn(1);
        when(holdingMapper.selectOne(any())).thenReturn(null);

        ShopPhysicalCouponTransferParam param = new ShopPhysicalCouponTransferParam();
        param.setToUserId(1004L);
        param.setTemplateId(3001L);
        param.setQuantity(5);

        service.transfer(1003L, param);

        verify(holdingMapper).debitQty(7001L, 3);
        verify(holdingMapper).debitQty(7002L, 2);
        verify(holdingMapper, times(2)).insert(any(ShopPhysicalCouponHolding.class));
    }

    @Test
    void transfer_insufficientAcrossHoldings_throws() {
        ShopPhysicalCouponTemplate tpl = template(3001L, 4001L, 10);
        doReturn(tpl).when(service).getById(3001L);

        ShopPhysicalCouponHolding h1 = holding(7001L, 1003L, 3001L, 2, 8001L);
        when(holdingMapper.selectList(any())).thenReturn(List.of(h1));

        ShopPhysicalCouponTransferParam param = new ShopPhysicalCouponTransferParam();
        param.setToUserId(1004L);
        param.setTemplateId(3001L);
        param.setQuantity(5);

        assertThrows(CommonException.class, () -> service.transfer(1003L, param));
        verify(holdingMapper, never()).debitQty(anyLong(), anyInt());
    }

    @Test
    void redeem_downline_noRedPacketTransfer() {
        stubRedeemerOk(20002L, 10001L);
        ShopPhysicalCouponTemplate tpl = template(3001L, 4001L, 10);
        doReturn(tpl).when(service).getById(3001L);

        ShopPhysicalCouponHolding holding = holding(7001L, 9001L, 3001L, 20, 8001L);
        when(holdingMapper.selectList(any())).thenReturn(List.of(holding));
        when(holdingMapper.debitQty(7001L, 2)).thenReturn(1);
        when(memberProfileApi.isDownlineOf(8001L, 9001L)).thenReturn(true);

        ShopPhysicalCouponRedeemParam param = redeemParam(9001L, 3001L, 2, 10001L);
        ShopPhysicalCouponRedeem result = service.redeem(20002L, param);

        assertEquals("Y", result.getOfflineDelivered());
        assertEquals("Y", result.getDownlineOfIssuer());
        assertEquals("N", result.getRedPacketTransferred());
        verify(financeRoleAccountService, never()).creditIfAbsent(any(), any(), anyString(), anyString(), anyString(), anyString());
        verify(redeemMapper).insert(any(ShopPhysicalCouponRedeem.class));
    }

    @Test
    void redeem_resolvesHolderUserCodeToInternalId() {
        stubRedeemerOk(20002L, 10001L);
        ShopPhysicalCouponTemplate tpl = template(3001L, 4001L, 10);
        doReturn(tpl).when(service).getById(3001L);

        ShopPhysicalCouponHolding holding = holding(7001L, 9001L, 3001L, 20, 8001L);
        when(holdingMapper.selectList(any())).thenReturn(List.of(holding));
        when(holdingMapper.debitQty(7001L, 2)).thenReturn(1);
        when(memberProfileApi.isDownlineOf(8001L, 9001L)).thenReturn(true);
        when(memberProfileApi.resolveToInternalIdLong("2139818")).thenReturn(9001L);

        ShopPhysicalCouponRedeemParam param = redeemParam(2139818L, 3001L, 2, 10001L);
        service.redeem(20002L, param);

        verify(redeemMapper).insert(argThat(r -> java.util.Objects.equals(9001L, r.getHolderUserId())));
    }

    @Test
    void redeem_aggregatesAcrossSplitHoldings() {
        stubRedeemerOk(20002L, 10001L);
        ShopPhysicalCouponTemplate tpl = template(3001L, 4001L, 10);
        doReturn(tpl).when(service).getById(3001L);

        ShopPhysicalCouponHolding h1 = holding(7001L, 9001L, 3001L, 1, 8001L);
        ShopPhysicalCouponHolding h2 = holding(7002L, 9001L, 3001L, 2, 8001L);
        when(holdingMapper.selectList(any())).thenReturn(List.of(h1, h2));
        when(holdingMapper.debitQty(7001L, 1)).thenReturn(1);
        when(holdingMapper.debitQty(7002L, 1)).thenReturn(1);
        when(memberProfileApi.isDownlineOf(8001L, 9001L)).thenReturn(true);

        ShopPhysicalCouponRedeemParam param = redeemParam(9001L, 3001L, 2, 10001L);
        service.redeem(20002L, param);

        verify(holdingMapper).debitQty(7001L, 1);
        verify(holdingMapper).debitQty(7002L, 1);
        verify(redeemMapper).insert(argThat(r -> r.getQuantity() == 2));
    }

    @Test
    void redeem_nonDownline_transfersPendingRedPacketToRole() {
        stubRedeemerOk(20002L, 10001L);
        ShopPhysicalCouponTemplate tpl = template(3001L, 4001L, 10);
        doReturn(tpl).when(service).getById(3001L);

        ShopPhysicalCouponHolding holding = holding(7001L, 9001L, 3001L, 20, 8001L);
        when(holdingMapper.selectList(any())).thenReturn(List.of(holding));
        when(holdingMapper.debitQty(7001L, 1)).thenReturn(1);
        when(memberProfileApi.isDownlineOf(8001L, 9001L)).thenReturn(false);
        when(signInApi.transferPendingRedPacketQuota(9001L)).thenReturn(new BigDecimal("83.00"));
        when(financeRoleAccountService.creditIfAbsent(eq(10001L), eq(new BigDecimal("83.00")),
                eq("PHYSICAL_COUPON_REDEEM_RP"), eq("PHYSICAL_COUPON_REDEEM"), anyString(), anyString()))
                .thenReturn(true);

        ShopPhysicalCouponRedeemParam param = redeemParam(9001L, 3001L, 1, 10001L);
        ShopPhysicalCouponRedeem result = service.redeem(20002L, param);

        assertEquals("N", result.getDownlineOfIssuer());
        assertEquals("Y", result.getRedPacketTransferred());
        assertEquals(new BigDecimal("83.00"), result.getRedPacketAmount());
        verify(signInApi).transferPendingRedPacketQuota(9001L);
        verify(financeRoleAccountService).creditIfAbsent(eq(10001L), eq(new BigDecimal("83.00")),
                eq("PHYSICAL_COUPON_REDEEM_RP"), eq("PHYSICAL_COUPON_REDEEM"), anyString(), anyString());
    }

    @Test
    void issueOnPaySuccess_idempotent_skipsWhenAlreadyIssued() {
        ShopPhysicalCouponTemplate tpl = template(3001L, 4001L, 10);
        doReturn(List.of(tpl)).when(service).list(any(LambdaQueryWrapper.class));
        when(holdingMapper.selectCount(any())).thenReturn(1L);

        ShopOrder order = new ShopOrder();
        order.setId(5004L);
        order.setUserId(2001L);

        service.issueOnPaySuccess(order, 4001L, 3);

        verify(holdingMapper, never()).insert(any());
        verify(holdingMapper, never()).creditQty(any(), anyInt());
    }

    @Test
    void issueOnPaySuccess_noopWhenLegacyFallbackDisabled() {
        QlBenefitProperties off = new QlBenefitProperties();
        off.setLegacyFallback(false);
        ReflectionTestUtils.setField(service, "qlBenefitProperties", off);

        ShopOrder order = new ShopOrder();
        order.setId(5007L);
        order.setUserId(2001L);

        service.issueOnPaySuccess(order, 4001L, 2);

        verify(service, never()).list(any(LambdaQueryWrapper.class));
        verify(holdingMapper, never()).insert(any());
    }

    @Test
    void issueOnPaySuccess_noopWhenProductHasBenefitBindings() {
        when(benefitIssueApi.hasProductBindings(4001L, BizBenefitTriggerEventEnum.PAY_SUCCESS.getValue()))
                .thenReturn(true);

        ShopOrder order = new ShopOrder();
        order.setId(5005L);
        order.setUserId(2001L);

        service.issueOnPaySuccess(order, 4001L, 2);

        verify(service, never()).list(any(LambdaQueryWrapper.class));
        verify(holdingMapper, never()).insert(any());
        verify(holdingMapper, never()).creditQty(any(), anyInt());
    }

    @Test
    void issueByTemplate_proxyPay_issuesToProxyPayer() {
        when(holdingMapper.selectCount(any())).thenReturn(0L);
        when(holdingMapper.selectOne(any())).thenReturn(null);

        ShopOrder order = new ShopOrder();
        order.setId(5006L);
        order.setUserId(2001L);
        order.setProxyPayerId(20001L);
        order.setTenantId("-1");

        service.issueByTemplate(order, 3009L, 800, "20003");

        ArgumentCaptor<ShopPhysicalCouponHolding> cap = ArgumentCaptor.forClass(ShopPhysicalCouponHolding.class);
        verify(holdingMapper).insert(cap.capture());
        assertEquals(20001L, cap.getValue().getUserId());
        assertEquals(20001L, cap.getValue().getIssuerUserId());
        assertEquals(800, cap.getValue().getQuantity());
        assertEquals(3009L, cap.getValue().getTemplateId());
        assertEquals(5006L, cap.getValue().getSourceOrderId());
    }

    @Test
    void createTransferShare_debitsHoldingNow_andReturnsShareUrl() {
        ShopPhysicalCouponTemplate tpl = template(3001L, 4001L, 10);
        doReturn(tpl).when(service).getById(3001L);

        ShopPhysicalCouponHolding from = holding(7003L, 1003L, 3001L, 50, 8001L);
        when(holdingMapper.selectList(any())).thenReturn(List.of(from));
        when(holdingMapper.debitQty(7003L, 3)).thenReturn(1);

        ShopPhysicalCouponTransferShareCreateParam param = new ShopPhysicalCouponTransferShareCreateParam();
        param.setTemplateId(3001L);
        param.setQuantity(3);

        ShopPhysicalCouponTransferShareCreateResult result = service.createTransferShare(1003L, param);

        verify(holdingMapper).debitQty(7003L, 3);
        ArgumentCaptor<ShopPhysicalCouponTransferShare> shareCap =
                ArgumentCaptor.forClass(ShopPhysicalCouponTransferShare.class);
        verify(transferShareMapper).insert(shareCap.capture());
        ShopPhysicalCouponTransferShare share = shareCap.getValue();
        assertEquals("ENABLE", share.getStatus());
        assertEquals(1003L, share.getFromUserId());
        assertEquals(3001L, share.getTemplateId());
        assertEquals(3, share.getQuantity());
        assertEquals(8001L, share.getIssuerUserId());
        assertNotNull(share.getShareCode());
        assertNotNull(share.getExpireTime());
        assertEquals(share.getShareCode(), result.getShareCode());
        assertEquals("https://h5.example.com/physical-coupon/transfer?code=" + share.getShareCode(),
                result.getShareUrl());
        verify(transferMapper, never()).insert(any());
    }

    @Test
    void acceptTransferShare_creditsAccepter_writesTransferLog_marksUsed() {
        ShopPhysicalCouponTemplate tpl = template(3001L, 4001L, 10);
        doReturn(tpl).when(service).getById(3001L);

        ShopPhysicalCouponTransferShare share = enableShare("SC-1", 1003L, 3001L, 3, 8001L);
        when(transferShareMapper.selectOne(any())).thenReturn(share);
        when(holdingMapper.selectOne(any())).thenReturn(null);

        service.acceptTransferShare(1004L, "SC-1");

        ArgumentCaptor<ShopPhysicalCouponHolding> creditCap =
                ArgumentCaptor.forClass(ShopPhysicalCouponHolding.class);
        verify(holdingMapper).insert(creditCap.capture());
        assertEquals(1004L, creditCap.getValue().getUserId());
        assertEquals(3, creditCap.getValue().getQuantity());
        assertEquals(8001L, creditCap.getValue().getIssuerUserId());

        ArgumentCaptor<ShopPhysicalCouponTransfer> logCap =
                ArgumentCaptor.forClass(ShopPhysicalCouponTransfer.class);
        verify(transferMapper).insert(logCap.capture());
        assertEquals(1003L, logCap.getValue().getFromUserId());
        assertEquals(1004L, logCap.getValue().getToUserId());
        assertEquals(3, logCap.getValue().getQuantity());

        verify(transferShareMapper).claimUsed(anyLong(), eq(1004L));
        ArgumentCaptor<ShopPhysicalCouponTransferShare> usedCap =
                ArgumentCaptor.forClass(ShopPhysicalCouponTransferShare.class);
        verify(transferShareMapper).updateById(usedCap.capture());
        assertEquals("USED", usedCap.getValue().getStatus());
        assertEquals(1004L, usedCap.getValue().getAcceptedUserId());
        assertEquals(logCap.getValue().getId(), usedCap.getValue().getTransferLogId());
        verify(memberProfileApi).bindIfAbsent(1004L, 1003L);
    }

    @Test
    void acceptTransferShare_casFailure_secondAcceptThrows() {
        ShopPhysicalCouponTemplate tpl = template(3001L, 4001L, 10);
        doReturn(tpl).when(service).getById(3001L);

        ShopPhysicalCouponTransferShare share = enableShare("SC-1", 1003L, 3001L, 3, 8001L);
        when(transferShareMapper.selectOne(any())).thenReturn(share);
        when(transferShareMapper.claimUsed(anyLong(), eq(1005L))).thenReturn(0);

        CommonException ex = assertThrows(CommonException.class,
                () -> service.acceptTransferShare(1005L, "SC-1"));
        assertTrue(ex.getMessage().contains("转赠码无效或已使用"));
        verify(holdingMapper, never()).insert(any());
        verify(transferMapper, never()).insert(any());
        verify(memberProfileApi, never()).bindIfAbsent(any(), any());
    }

    @Test
    void acceptTransferShare_referrerFailure_doesNotRollbackHolding() {
        ShopPhysicalCouponTemplate tpl = template(3001L, 4001L, 10);
        doReturn(tpl).when(service).getById(3001L);

        ShopPhysicalCouponTransferShare share = enableShare("SC-1", 1003L, 3001L, 3, 8001L);
        when(transferShareMapper.selectOne(any())).thenReturn(share);
        when(holdingMapper.selectOne(any())).thenReturn(null);
        when(memberProfileApi.bindIfAbsent(1004L, 1003L)).thenReturn(false);

        assertDoesNotThrow(() -> service.acceptTransferShare(1004L, "SC-1"));
        verify(holdingMapper).insert(argThat(h -> java.util.Objects.equals(1004L, h.getUserId()) && h.getQuantity() == 3));
        verify(transferMapper).insert(any(ShopPhysicalCouponTransfer.class));
        verify(transferShareMapper).claimUsed(anyLong(), eq(1004L));
        verify(memberProfileApi).bindIfAbsent(1004L, 1003L);
    }

    @Test
    void acceptTransferShare_rejectsSelfAndUsedAndExpired() {
        ShopPhysicalCouponTransferShare selfShare = enableShare("SC-self", 1003L, 3001L, 1, 8001L);
        when(transferShareMapper.selectOne(any())).thenReturn(selfShare);
        assertThrows(CommonException.class, () -> service.acceptTransferShare(1003L, "SC-self"));

        ShopPhysicalCouponTransferShare used = enableShare("SC-used", 1003L, 3001L, 1, 8001L);
        used.setStatus("USED");
        when(transferShareMapper.selectOne(any())).thenReturn(used);
        assertThrows(CommonException.class, () -> service.acceptTransferShare(1004L, "SC-used"));

        ShopPhysicalCouponTransferShare expired = enableShare("SC-exp", 1003L, 3001L, 2, 8001L);
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -1);
        expired.setExpireTime(cal.getTime());
        when(transferShareMapper.selectOne(any())).thenReturn(expired);
        when(holdingMapper.selectOne(any())).thenReturn(null);

        assertThrows(CommonException.class, () -> service.acceptTransferShare(1004L, "SC-exp"));
        verify(transferShareMapper).claimExpired(anyLong());
        verify(holdingMapper).insert(argThat(h ->
                java.util.Objects.equals(1003L, h.getUserId()) && h.getQuantity() == 2));
    }

    @Test
    void previewTransferShare_returnsCouponNameAndQty() {
        ShopPhysicalCouponTemplate tpl = template(3001L, 4001L, 10);
        doReturn(tpl).when(service).getById(3001L);
        when(transferShareMapper.selectOne(any()))
                .thenReturn(enableShare("SC-1", 1122334455L, 3001L, 5, 8001L));

        ShopPhysicalCouponTransferSharePreviewResult preview = service.previewTransferShare("SC-1");

        assertEquals("SC-1", preview.getShareCode());
        assertEquals("鸡蛋券", preview.getCouponName());
        assertEquals(5, preview.getQuantity());
        assertEquals("****4455", preview.getFromDisplay());
        assertNull(preview.getFromUserId());
        assertEquals("ENABLE", preview.getStatus());
    }

    @Test
    void qrcodeTransferShare_returnsUrlAndNullImage() {
        when(transferShareMapper.selectOne(any()))
                .thenReturn(enableShare("SC-1", 1003L, 3001L, 1, 8001L));

        ShopPhysicalCouponTransferShareQrcodeResult qr = service.qrcodeTransferShare(1003L, "SC-1");

        assertEquals("SC-1", qr.getShareCode());
        assertEquals("https://h5.example.com/physical-coupon/transfer?code=SC-1", qr.getShareUrl());
        assertNull(qr.getQrImageUrl());
    }

    @Test
    void cancelTransferShare_creditsBackAndMarksCancelled() {
        when(transferShareMapper.selectOne(any()))
                .thenReturn(enableShare("SC-1", 1003L, 3001L, 4, 8001L));
        when(holdingMapper.selectOne(any())).thenReturn(null);

        service.cancelTransferShare(1003L, "SC-1");

        verify(transferShareMapper).claimCancelled(anyLong());
        verify(holdingMapper).insert(argThat(h ->
                java.util.Objects.equals(1003L, h.getUserId())
                        && h.getQuantity() == 4
                        && java.util.Objects.equals(8001L, h.getIssuerUserId())));
    }

    private static long shareIdSeq = 90000L;
    private static ShopPhysicalCouponTransferShare enableShare(String code, Long from, Long tpl,
                                                              int qty, Long issuer) {
        ShopPhysicalCouponTransferShare share = new ShopPhysicalCouponTransferShare();
        share.setId(shareIdSeq++);
        share.setShareCode(code);
        share.setFromUserId(from);
        share.setTemplateId(tpl);
        share.setQuantity(qty);
        share.setIssuerUserId(issuer);
        share.setStatus("ENABLE");
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 7);
        share.setExpireTime(cal.getTime());
        return share;
    }

    private void stubRedeemerOk(Long userId, Long roleId) {
        BizRole role = new BizRole();
        role.setId(roleId);
        role.setUserId(userId);
        role.setStatus("active");
        when(bizRoleMapper.selectById(any())).thenReturn(role);
        MemberProfileSnapshot ext = new MemberProfileSnapshot();
        ext.setUserId(userId);
        ext.setIdentityTag(MemberIdentityTagEnum.ALLIANCE_LEADER.getValue());
        when(memberProfileApi.getSnapshot(userId)).thenReturn(ext);
    }

    private static ShopPhysicalCouponTemplate template(Long id, Long productId, int qty) {
        ShopPhysicalCouponTemplate tpl = new ShopPhysicalCouponTemplate();
        tpl.setId(id);
        tpl.setProductId(productId);
        tpl.setIssueQty(qty);
        tpl.setStatus("ENABLE");
        tpl.setCouponName("鸡蛋券");
        tpl.setUnit("盒");
        return tpl;
    }

    private static ShopPhysicalCouponHolding holding(Long id, Long userId, Long templateId, int qty, Long issuer) {
        ShopPhysicalCouponHolding h = new ShopPhysicalCouponHolding();
        h.setId(id);
        h.setUserId(userId);
        h.setTemplateId(templateId);
        h.setQuantity(qty);
        h.setIssuerUserId(issuer);
        h.setTenantId("-1");
        return h;
    }

    private static ShopPhysicalCouponRedeemParam redeemParam(Long holder, Long tpl, int qty, Long roleId) {
        ShopPhysicalCouponRedeemParam p = new ShopPhysicalCouponRedeemParam();
        p.setHolderUserId(holder);
        p.setTemplateId(tpl);
        p.setQuantity(qty);
        p.setRedeemerRoleId(roleId);
        return p;
    }
}
