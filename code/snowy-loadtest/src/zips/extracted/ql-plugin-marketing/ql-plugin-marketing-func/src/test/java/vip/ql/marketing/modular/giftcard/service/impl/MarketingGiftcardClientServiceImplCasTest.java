package vip.ql.marketing.modular.giftcard.service.impl;

import org.apache.ibatis.annotations.Update;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcard;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcardCode;
import vip.ql.marketing.modular.giftcard.mapper.GiftcardCodeMapper;
import vip.ql.marketing.modular.giftcard.mapper.GiftcardMapper;
import vip.ql.marketing.modular.giftcard.param.MarketingGiftcardClientReceiveParam;
import vip.ql.marketing.modular.giftcard.service.MarketingGiftcardProductService;
import vip.ql.member.api.MemberWalletApi;
import vip.ql.member.api.param.MemberWalletChangeParam;

import java.math.BigDecimal;
import java.lang.reflect.Method;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MarketingGiftcardClientServiceImplCasTest {

    private GiftcardCodeMapper codeMapper;
    private GiftcardMapper giftcardMapper;
    private MarketingGiftcardProductService productService;
    private MemberWalletApi memberWalletApi;
    private MarketingGiftcardClientServiceImpl service;

    @BeforeEach
    void setUp() {
        codeMapper = mock(GiftcardCodeMapper.class);
        giftcardMapper = mock(GiftcardMapper.class);
        productService = mock(MarketingGiftcardProductService.class);
        memberWalletApi = mock(MemberWalletApi.class);
        service = new MarketingGiftcardClientServiceImpl();
        ReflectionTestUtils.setField(service, "giftcardCodeMapper", codeMapper);
        ReflectionTestUtils.setField(service, "giftcardMapper", giftcardMapper);
        ReflectionTestUtils.setField(service, "marketingGiftcardProductService", productService);
        ReflectionTestUtils.setField(service, "memberWalletApi", memberWalletApi);
        stubBalanceGiftcard();
    }

    @Test
    void casLoserCannotCreditBalanceOrIncrementCount() {
        when(codeMapper.claimAllocatedCode(eq(6001L), eq(1001L), any(Date.class))).thenReturn(0);

        assertThrows(CommonException.class,
                () -> service.receive(1001L, "用户1", receiveParam()));

        verify(memberWalletApi, never()).creditBalancePlain(any());
        verify(giftcardMapper, never()).incrementUsedCount(any());
    }

    @Test
    void twoConcurrentClaimsProduceExactlyOneCredit() throws Exception {
        AtomicBoolean claimed = new AtomicBoolean();
        when(codeMapper.claimAllocatedCode(eq(6001L), eq(1001L), any(Date.class)))
                .thenAnswer(invocation -> claimed.compareAndSet(false, true) ? 1 : 0);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Future<Boolean> first = executor.submit(() -> receiveAfter(start));
            Future<Boolean> second = executor.submit(() -> receiveAfter(start));
            start.countDown();

            int successCount = (first.get(5, TimeUnit.SECONDS) ? 1 : 0)
                    + (second.get(5, TimeUnit.SECONDS) ? 1 : 0);

            assertEquals(1, successCount);
            verify(memberWalletApi, times(1)).creditBalancePlain(any(MemberWalletChangeParam.class));
            verify(giftcardMapper, times(1)).incrementUsedCount(801L);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void mapperSqlContainsStatusCasAndAtomicCounter() throws Exception {
        Method claim = GiftcardCodeMapper.class.getMethod(
                "claimAllocatedCode", Long.class, Long.class, Date.class);
        String claimSql = String.join(" ", claim.getAnnotation(Update.class).value());
        Method increment = GiftcardMapper.class.getMethod("incrementUsedCount", Long.class);
        String incrementSql = String.join(" ", increment.getAnnotation(Update.class).value());

        assertTrue(claimSql.contains("code_status = 'ALLOCATED'"));
        assertTrue(claimSql.contains("delete_flag = 'NOT_DELETE'"));
        assertTrue(incrementSql.contains("COALESCE(used_count, 0) + 1"));
    }

    private boolean receiveAfter(CountDownLatch start) throws InterruptedException {
        start.await();
        try {
            service.receive(1001L, "用户1", receiveParam());
            return true;
        } catch (CommonException ex) {
            return false;
        }
    }

    private void stubBalanceGiftcard() {
        MarketingGiftcardCode code = new MarketingGiftcardCode();
        code.setId(6001L);
        code.setGiftcardId(801L);
        code.setCardNumber("card-1");
        code.setCardPassword("password-1");
        code.setCodeStatus("ALLOCATED");
        when(codeMapper.selectOne(any())).thenReturn(code);

        MarketingGiftcard giftcard = new MarketingGiftcard();
        giftcard.setId(801L);
        giftcard.setGiftcardType("BALANCE");
        giftcard.setStatus("ENABLED");
        giftcard.setValidType("PERMANENT");
        giftcard.setBalanceAmount(new BigDecimal("20.00"));
        when(giftcardMapper.selectById(801L)).thenReturn(giftcard);
        when(giftcardMapper.incrementUsedCount(801L)).thenReturn(1);
        when(productService.listByGiftcardId(801L)).thenReturn(List.of());
    }

    private static MarketingGiftcardClientReceiveParam receiveParam() {
        MarketingGiftcardClientReceiveParam param = new MarketingGiftcardClientReceiveParam();
        param.setCardNumber("card-1");
        param.setCardPassword("password-1");
        return param;
    }
}
