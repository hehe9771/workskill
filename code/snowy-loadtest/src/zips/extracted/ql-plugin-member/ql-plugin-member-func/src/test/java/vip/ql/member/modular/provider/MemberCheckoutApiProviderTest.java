/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.provider;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.member.api.param.MemberDepositHoldItem;
import vip.ql.member.modular.address.entity.MemberUserAddress;
import vip.ql.member.modular.address.service.MemberUserAddressService;
import vip.ql.member.modular.blacklist.service.MemberUserBlacklistService;
import vip.ql.member.modular.cart.service.MemberUserCartService;
import vip.ql.member.modular.deposit.entity.MemberDepositBucket;
import vip.ql.member.modular.deposit.service.MemberDepositReturnService;
import vip.ql.member.modular.deposit.service.impl.MemberDepositBucketServiceImpl;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MemberCheckoutApiProviderTest {

    private MemberUserAddressService addressService;
    private MemberUserCartService cartService;
    private MemberUserBlacklistService blacklistService;
    private MemberDepositBucketServiceImpl bucketService;
    private MemberDepositReturnService depositReturnService;
    private MemberCheckoutApiProvider provider;

    @BeforeEach
    void setUp() {
        addressService = mock(MemberUserAddressService.class);
        cartService = mock(MemberUserCartService.class);
        blacklistService = mock(MemberUserBlacklistService.class);
        bucketService = mock(MemberDepositBucketServiceImpl.class);
        depositReturnService = mock(MemberDepositReturnService.class);
        doCallRealMethod().when(bucketService).holdOnOrder(any(), any());
        provider = new MemberCheckoutApiProvider();
        ReflectionTestUtils.setField(provider, "memberUserAddressService", addressService);
        ReflectionTestUtils.setField(provider, "memberUserCartService", cartService);
        ReflectionTestUtils.setField(provider, "memberUserBlacklistService", blacklistService);
        ReflectionTestUtils.setField(provider, "memberDepositBucketService", bucketService);
        ReflectionTestUtils.setField(provider, "memberDepositReturnService", depositReturnService);
    }

    @Test
    void getAddressCopiesReceiver() {
        MemberUserAddress a = new MemberUserAddress();
        a.setId(8L);
        a.setReceiverName("张三");
        a.setReceiverPhone("13800000000");
        a.setDetailAddress("路1号");
        when(addressService.queryEntity(8L)).thenReturn(a);
        assertEquals("张三", provider.getAddress(8L).getReceiverName());
    }

    @Test
    void listAddressesCopiesCoordinate() {
        MemberUserAddress a = new MemberUserAddress();
        a.setId(8L);
        a.setDetailAddress("文三路1号");
        a.setLatitude(new BigDecimal("30.010000"));
        a.setLongitude(new BigDecimal("120.000000"));
        when(addressService.clientList(9L)).thenReturn(List.of(a));
        assertEquals(new BigDecimal("30.010000"), provider.listAddresses(9L).get(0).getLatitude());
        assertEquals(0, provider.listAddresses(null).size());
        verify(addressService, never()).clientList(null);
    }

    @Test
    void deleteCartRemoves() {
        provider.deleteCart(3L);
        verify(cartService).removeById(3L);
    }

    @Test
    void assertCanPayDelegates() {
        provider.assertCanPay(1L);
        verify(blacklistService).assertCanPay(1L);
    }

    @Test
    void holdDepositOnOrderCreatesBucketWhenFlagY() {
        MemberDepositHoldItem item = holdItem(10L, 2, "Y", "桶装水");
        when(bucketService.getOne(any(), anyBoolean())).thenReturn(null);

        provider.holdDepositOnOrder(1L, List.of(item));

        ArgumentCaptor<MemberDepositBucket> captor = ArgumentCaptor.forClass(MemberDepositBucket.class);
        verify(bucketService).save(captor.capture());
        MemberDepositBucket saved = captor.getValue();
        assertEquals(1L, saved.getUserId());
        assertEquals(10L, saved.getProductId());
        assertEquals(2, saved.getBucketCount());
        assertEquals("桶装水", saved.getProductName());
        assertEquals("NORMAL", saved.getStatus());
        verify(bucketService, never()).updateById(any());
    }

    @Test
    void holdDepositOnOrderIncrementsBucketWhenFlagY() {
        MemberDepositBucket existing = new MemberDepositBucket();
        existing.setId(99L);
        existing.setUserId(1L);
        existing.setProductId(10L);
        existing.setBucketCount(3);
        existing.setProductName("旧名");
        when(bucketService.getOne(any(), anyBoolean())).thenReturn(existing);
        MemberDepositHoldItem item = holdItem(10L, 2, "y", "新名");

        provider.holdDepositOnOrder(1L, List.of(item));

        verify(bucketService).updateById(existing);
        assertEquals(5, existing.getBucketCount());
        assertEquals("新名", existing.getProductName());
        verify(bucketService, never()).save(any());
    }

    @Test
    void holdDepositOnOrderSkipsWhenFlagNotY() {
        MemberDepositHoldItem item = holdItem(10L, 2, "N", "非押金");

        provider.holdDepositOnOrder(1L, List.of(item));

        verify(bucketService, never()).getOne(any(), anyBoolean());
        verify(bucketService, never()).save(any());
        verify(bucketService, never()).updateById(any());
    }

    @Test
    void releaseDepositOnAuditDelegates() {
        provider.releaseDepositOnAudit(1L, 10L, 2);
        verify(bucketService).releaseOnAudit(1L, 10L, 2);
    }

    @Test
    void countPendingDepositReturnsDelegates() {
        when(depositReturnService.count(any())).thenReturn(4L);
        assertEquals(4L, provider.countPendingDepositReturns());
        verify(depositReturnService).count(any());
    }

    private static MemberDepositHoldItem holdItem(Long productId, Integer quantity, String depositFlag, String productName) {
        MemberDepositHoldItem item = new MemberDepositHoldItem();
        item.setProductId(productId);
        item.setQuantity(quantity);
        item.setDepositFlag(depositFlag);
        item.setProductName(productName);
        return item;
    }
}
