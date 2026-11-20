package vip.ql.marketing.modular.seckill.service.impl;

import org.apache.ibatis.annotations.Update;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillProduct;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillSku;
import vip.ql.marketing.modular.seckill.mapper.MarketingSeckillProductMapper;
import vip.ql.marketing.modular.seckill.mapper.MarketingSeckillSkuMapper;

import java.lang.reflect.Method;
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
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MarketingSeckillSkuServiceImplAtomicTest {

    private MarketingSeckillSkuMapper skuMapper;
    private MarketingSeckillProductMapper productMapper;
    private MarketingSeckillSkuServiceImpl service;

    @BeforeEach
    void setUp() {
        skuMapper = mock(MarketingSeckillSkuMapper.class);
        productMapper = mock(MarketingSeckillProductMapper.class);
        service = new MarketingSeckillSkuServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", skuMapper);
        ReflectionTestUtils.setField(service, "marketingSeckillProductMapper", productMapper);

        MarketingSeckillSku sku = new MarketingSeckillSku();
        sku.setId(201L);
        sku.setSeckillProductId(301L);
        sku.setEnabled("YES");
        sku.setStock(1);
        sku.setSalesCount(1);
        when(skuMapper.selectById(201L)).thenReturn(sku);
        when(skuMapper.selectList(any())).thenReturn(List.of(sku));

        MarketingSeckillProduct product = new MarketingSeckillProduct();
        product.setId(301L);
        when(productMapper.selectById(301L)).thenReturn(product);
        when(productMapper.updateById(any())).thenReturn(1);
    }

    @Test
    void concurrentDeductAllowsOnlyAtomicWinnerToSyncProduct() throws Exception {
        AtomicBoolean stockAvailable = new AtomicBoolean(true);
        when(skuMapper.deductStock(201L, 1))
                .thenAnswer(invocation -> stockAvailable.compareAndSet(true, false) ? 1 : 0);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Future<Boolean> first = executor.submit(() -> deductAfter(start));
            Future<Boolean> second = executor.submit(() -> deductAfter(start));
            start.countDown();

            int successCount = (first.get(5, TimeUnit.SECONDS) ? 1 : 0)
                    + (second.get(5, TimeUnit.SECONDS) ? 1 : 0);

            assertEquals(1, successCount);
            verify(skuMapper, times(2)).deductStock(201L, 1);
            verify(productMapper, times(1)).updateById(any());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void failedDeductDoesNotReadOrSyncAggregate() {
        when(skuMapper.deductStock(201L, 2)).thenReturn(0);

        assertThrows(CommonException.class, () -> service.deductStock(201L, 2));

        verify(skuMapper, never()).selectById(201L);
        verify(productMapper, never()).updateById(any());
    }

    @Test
    void restoreUsesAtomicMapperAndThenSyncsProduct() {
        when(skuMapper.restoreStock(201L, 2)).thenReturn(1);

        service.restoreStock(201L, 2);

        verify(skuMapper).restoreStock(201L, 2);
        verify(productMapper).updateById(any());
    }

    @Test
    void invalidQuantityNeverTouchesMapper() {
        assertThrows(CommonException.class, () -> service.deductStock(201L, 0));
        assertThrows(CommonException.class, () -> service.restoreStock(201L, -1));

        verify(skuMapper, never()).deductStock(any(), anyInt());
        verify(skuMapper, never()).restoreStock(any(), anyInt());
    }

    @Test
    void mapperSqlContainsAtomicStockAndSalesGuards() throws Exception {
        Method deduct = MarketingSeckillSkuMapper.class.getMethod(
                "deductStock", Long.class, int.class);
        Method restore = MarketingSeckillSkuMapper.class.getMethod(
                "restoreStock", Long.class, int.class);
        String deductSql = String.join(" ", deduct.getAnnotation(Update.class).value());
        String restoreSql = String.join(" ", restore.getAnnotation(Update.class).value());

        assertTrue(deductSql.contains("stock = stock - #{quantity}"));
        assertTrue(deductSql.contains("sales_count = COALESCE(sales_count, 0) + #{quantity}"));
        assertTrue(deductSql.contains("enabled = 'YES'"));
        assertTrue(deductSql.contains("stock >= #{quantity}"));
        assertTrue(deductSql.contains("delete_flag = 'NOT_DELETE'"));
        assertTrue(restoreSql.contains("stock = COALESCE(stock, 0) + #{quantity}"));
        assertTrue(restoreSql.contains("GREATEST(COALESCE(sales_count, 0) - #{quantity}, 0)"));
        assertTrue(restoreSql.contains("delete_flag = 'NOT_DELETE'"));
    }

    private boolean deductAfter(CountDownLatch start) throws InterruptedException {
        start.await();
        try {
            service.deductStock(201L, 1);
            return true;
        } catch (CommonException ex) {
            return false;
        }
    }
}
