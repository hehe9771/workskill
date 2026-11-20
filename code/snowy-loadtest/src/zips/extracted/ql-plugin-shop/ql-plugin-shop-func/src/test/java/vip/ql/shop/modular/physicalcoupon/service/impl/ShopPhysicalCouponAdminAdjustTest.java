package vip.ql.shop.modular.physicalcoupon.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.physicalcoupon.entity.ShopPhysicalCouponHolding;
import vip.ql.shop.modular.physicalcoupon.entity.ShopPhysicalCouponTemplate;
import vip.ql.shop.modular.physicalcoupon.mapper.ShopPhysicalCouponHoldingMapper;
import vip.ql.shop.modular.physicalcoupon.mapper.ShopPhysicalCouponTemplateMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ShopPhysicalCouponAdminAdjustTest {

    private ShopPhysicalCouponServiceImpl service;
    private ShopPhysicalCouponHoldingMapper holdingMapper;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                ShopPhysicalCouponTemplate.class);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                ShopPhysicalCouponHolding.class);

        service = new ShopPhysicalCouponServiceImpl();
        holdingMapper = mock(ShopPhysicalCouponHoldingMapper.class);
        ShopPhysicalCouponTemplateMapper templateMapper = mock(ShopPhysicalCouponTemplateMapper.class);
        ReflectionTestUtils.setField(service, "baseMapper", templateMapper);
        ReflectionTestUtils.setField(service, "holdingMapper", holdingMapper);
    }

    @Test
    void issueToUserWithoutHoldingCreatesQty5() {
        when(holdingMapper.selectOne(any())).thenReturn(null);

        service.issueToUser(1001L, 3001L, 5);

        ArgumentCaptor<ShopPhysicalCouponHolding> cap = ArgumentCaptor.forClass(ShopPhysicalCouponHolding.class);
        verify(holdingMapper).insert(cap.capture());
        ShopPhysicalCouponHolding holding = cap.getValue();
        assertEquals(1001L, holding.getUserId());
        assertEquals(3001L, holding.getTemplateId());
        assertEquals(5, holding.getQuantity());
        assertEquals(0L, holding.getSourceOrderId());
    }

    @Test
    void revokeHoldingOverRemainThrowsMaxDeduct() {
        ShopPhysicalCouponHolding holding = new ShopPhysicalCouponHolding();
        holding.setId(7001L);
        holding.setUserId(1001L);
        holding.setTemplateId(3001L);
        holding.setQuantity(5);
        when(holdingMapper.selectList(any())).thenReturn(List.of(holding));

        CommonException ex = assertThrows(CommonException.class,
                () -> service.revokeHolding(1001L, 3001L, 6));
        assertEquals("最多可减少 5", ex.getMessage());
    }

    @Test
    void countHoldingSumsQuantity() {
        ShopPhysicalCouponHolding holding = new ShopPhysicalCouponHolding();
        holding.setQuantity(5);
        when(holdingMapper.selectList(any())).thenReturn(List.of(holding));
        assertEquals(5, service.countHolding(1001L, 3001L));
    }
}
