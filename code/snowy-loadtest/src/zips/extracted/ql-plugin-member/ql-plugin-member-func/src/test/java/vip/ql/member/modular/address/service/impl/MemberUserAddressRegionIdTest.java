/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.address.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.member.modular.address.entity.MemberUserAddress;
import vip.ql.member.modular.address.entity.MemberUserAddressLog;
import vip.ql.member.modular.address.mapper.MemberUserAddressMapper;
import vip.ql.member.modular.address.service.MemberUserAddressLogService;
import vip.ql.member.modular.address.param.MemberUserAddressAddParam;
import vip.ql.member.modular.address.param.MemberUserAddressEditParam;
import vip.ql.member.modular.address.param.MemberUserAddressIdParam;
import vip.ql.member.modular.address.result.MemberUserAddressClientResult;
import vip.ql.member.modular.address.service.impl.MemberUserAddressServiceImpl;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.shopconfig.modular.region.service.ShopConfigRegionService;
import vip.ql.shopconfig.modular.region.support.RegionChain;
import vip.ql.shopconfig.modular.region.support.RegionNames;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberUserAddressRegionIdTest {

    @Mock
    private MemberUserAddressMapper mapper;
    @Mock
    private ShopConfigRegionService shopConfigRegionService;
    @Mock
    private MemberClientUserMapper memberClientUserMapper;
    @Mock
    private MemberUserAddressLogService memberUserAddressLogService;

    private MemberUserAddressServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new MemberUserAddressServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "shopConfigRegionService", shopConfigRegionService);
        ReflectionTestUtils.setField(service, "memberClientUserMapper", memberClientUserMapper);
        ReflectionTestUtils.setField(service, "memberUserAddressLogService", memberUserAddressLogService);
    }

    @Test
    void editPersistsRegionIdsAndClearsLegacyNames() {
        MemberUserAddress existing = new MemberUserAddress();
        existing.setId(1L);
        existing.setUserId(1001L);
        when(mapper.selectById(1L)).thenReturn(existing);
        when(shopConfigRegionService.requireValid(any(RegionChain.class), eq(3)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        MemberUserAddressEditParam param = editParam();
        ArgumentCaptor<MemberUserAddress> captor = ArgumentCaptor.forClass(MemberUserAddress.class);
        when(mapper.updateById(any(MemberUserAddress.class))).thenReturn(1);

        service.edit(param);

        verify(shopConfigRegionService).requireValid(
                new RegionChain(1382534646L, 1695152042L, 686416522L), 3);
        verify(mapper).updateById(captor.capture());
        MemberUserAddress saved = captor.getValue();
        assertEquals(1382534646L, saved.getProvinceId());
        assertEquals(1695152042L, saved.getCityId());
        assertEquals(686416522L, saved.getDistrictId());
        assertNull(saved.getProvince());
        assertNull(saved.getCity());
        assertNull(saved.getDistrict());
        ArgumentCaptor<MemberUserAddressLog> logCaptor = ArgumentCaptor.forClass(MemberUserAddressLog.class);
        verify(memberUserAddressLogService).saveLog(logCaptor.capture());
        assertEquals("EDIT", logCaptor.getValue().getActionType());
        assertEquals(1001L, logCaptor.getValue().getUserId());
    }

    @Test
    void detailFillsDisplayNamesAndClientResultCopiesIds() {
        MemberUserAddress entity = new MemberUserAddress();
        entity.setId(1L);
        entity.setProvinceId(1382534646L);
        entity.setCityId(1695152042L);
        entity.setDistrict("南山");
        when(mapper.selectById(1L)).thenReturn(entity);
        when(shopConfigRegionService.namesOf(
                new RegionChain(1382534646L, 1695152042L, null)))
                .thenReturn(new RegionNames("广东", "深圳", null));

        MemberUserAddress result = service.detail(idParam(1L));
        MemberUserAddressClientResult clientResult = MemberUserAddressClientResult.from(result);

        assertEquals("广东", result.getProvince());
        assertEquals("深圳", result.getCity());
        assertEquals("南山", result.getDistrict());
        assertEquals(1382534646L, clientResult.getProvinceId());
        assertEquals(1695152042L, clientResult.getCityId());
        assertNull(clientResult.getDistrictId());
        assertEquals("广东", clientResult.getProvince());
        assertEquals("深圳", clientResult.getCity());
        assertEquals("南山", clientResult.getDistrict());
    }

    @Test
    void addPersistsRegionIdsAndClearsNames() {
        MemberUserAddressAddParam param = new MemberUserAddressAddParam();
        param.setUserId(1001L);
        param.setReceiverName("收货人");
        param.setReceiverPhone("13800138000");
        param.setProvinceId(1382534646L);
        param.setCityId(1695152042L);
        param.setDistrictId(686416522L);
        param.setProvince("旧省名");
        param.setCity("旧市名");
        param.setDistrict("旧区名");
        param.setDetailAddress("详细地址");
        param.setIsDefault("N");
        when(shopConfigRegionService.requireValid(any(RegionChain.class), eq(3)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        ArgumentCaptor<MemberUserAddress> captor = ArgumentCaptor.forClass(MemberUserAddress.class);
        when(mapper.insert(any(MemberUserAddress.class))).thenReturn(1);

        service.add(param);

        verify(shopConfigRegionService).requireValid(
                new RegionChain(1382534646L, 1695152042L, 686416522L), 3);
        verify(mapper).insert(captor.capture());
        MemberUserAddress saved = captor.getValue();
        assertEquals(1382534646L, saved.getProvinceId());
        assertEquals(1695152042L, saved.getCityId());
        assertEquals(686416522L, saved.getDistrictId());
        assertNull(saved.getProvince());
        assertNull(saved.getCity());
        assertNull(saved.getDistrict());
        ArgumentCaptor<MemberUserAddressLog> logCaptor = ArgumentCaptor.forClass(MemberUserAddressLog.class);
        verify(memberUserAddressLogService).saveLog(logCaptor.capture());
        assertEquals("ADD", logCaptor.getValue().getActionType());
        assertEquals("ADMIN", logCaptor.getValue().getOpSource());
        assertEquals(1001L, logCaptor.getValue().getUserId());
    }

    private MemberUserAddressEditParam editParam() {
        MemberUserAddressEditParam param = new MemberUserAddressEditParam();
        param.setId(1L);
        param.setReceiverName("收货人");
        param.setReceiverPhone("13800138000");
        param.setProvinceId(1382534646L);
        param.setCityId(1695152042L);
        param.setDistrictId(686416522L);
        param.setProvince("旧省名");
        param.setCity("旧市名");
        param.setDistrict("旧区名");
        param.setDetailAddress("详细地址");
        param.setIsDefault("N");
        return param;
    }

    private MemberUserAddressIdParam idParam(Long id) {
        MemberUserAddressIdParam param = new MemberUserAddressIdParam();
        param.setId(id);
        return param;
    }
}
