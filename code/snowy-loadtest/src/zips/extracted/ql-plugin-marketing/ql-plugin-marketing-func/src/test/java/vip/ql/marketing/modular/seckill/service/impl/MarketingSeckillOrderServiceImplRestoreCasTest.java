package vip.ql.marketing.modular.seckill.service.impl;

import org.apache.ibatis.annotations.Update;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillOrder;
import vip.ql.marketing.modular.seckill.mapper.MarketingSeckillOrderMapper;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillSkuService;

import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MarketingSeckillOrderServiceImplRestoreCasTest {

    private MarketingSeckillOrderMapper orderMapper;
    private MarketingSeckillSkuService skuService;
    private MarketingSeckillOrderServiceImpl service;

    @BeforeEach
    void setUp() {
        orderMapper = mock(MarketingSeckillOrderMapper.class);
        skuService = mock(MarketingSeckillSkuService.class);
        service = new MarketingSeckillOrderServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", orderMapper);
        ReflectionTestUtils.setField(service, "marketingSeckillSkuService", skuService);
        when(orderMapper.selectOne(any(), anyBoolean())).thenReturn(orderRecord());
    }

    @Test
    void concurrentRestoreHasExactlyOneCasWinner() throws Exception {
        AtomicBoolean restoreClaimed = new AtomicBoolean();
        when(orderMapper.claimStockRestore(501L))
                .thenAnswer(invocation -> restoreClaimed.compareAndSet(false, true) ? 1 : 0);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Future<?> first = executor.submit(() -> restoreAfter(start));
            Future<?> second = executor.submit(() -> restoreAfter(start));
            start.countDown();
            first.get(5, TimeUnit.SECONDS);
            second.get(5, TimeUnit.SECONDS);

            verify(orderMapper, times(2)).claimStockRestore(501L);
            verify(skuService, times(1)).restoreStock(201L, 2);
            verify(orderMapper, never()).updateById(any());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void repeatedCallThatLosesClaimDoesNotRestoreAgain() {
        when(orderMapper.claimStockRestore(501L)).thenReturn(1, 0);

        service.restoreOnCancel(7001L);
        service.restoreOnCancel(7001L);

        verify(orderMapper, times(2)).claimStockRestore(501L);
        verify(skuService, times(1)).restoreStock(201L, 2);
    }

    @Test
    void mapperSqlClaimsOnlyUnrestoredRecord() throws Exception {
        Method claim = MarketingSeckillOrderMapper.class.getMethod("claimStockRestore", Long.class);
        String sql = String.join(" ", claim.getAnnotation(Update.class).value());

        assertTrue(sql.contains("stock_restored = 'YES'"));
        assertTrue(sql.contains("stock_restored = 'NO'"));
        assertTrue(sql.contains("delete_flag = 'NOT_DELETE'"));
        assertTrue(sql.contains("WHERE id = #{id}"));
    }

    private void restoreAfter(CountDownLatch start) {
        try {
            start.await();
            service.restoreOnCancel(7001L);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(ex);
        }
    }

    private static MarketingSeckillOrder orderRecord() {
        MarketingSeckillOrder record = new MarketingSeckillOrder();
        record.setId(501L);
        record.setOrderId(7001L);
        record.setSeckillSkuId(201L);
        record.setQuantity(2);
        record.setStockRestored("NO");
        return record;
    }
}
