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
import vip.ql.member.modular.address.mapper.MemberUserAddressMapper;
import vip.ql.member.modular.address.param.MemberUserAddressAddParam;
import vip.ql.member.modular.address.param.MemberUserAddressEditParam;
import vip.ql.member.modular.address.result.MemberUserAddressClientResult;
import vip.ql.member.modular.address.service.MemberUserAddressLogService;
import vip.ql.member.modular.address.support.MemberAddressLocator;
import vip.ql.shopconfig.modular.region.service.ShopConfigRegionService;
import vip.ql.shopconfig.modular.region.support.RegionChain;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberUserAddressCoordinateTest {

    @Mock
    private MemberUserAddressMapper mapper;
    @Mock
    private ShopConfigRegionService shopConfigRegionService;
    @Mock
    private MemberUserAddressLogService memberUserAddressLogService;
    @Mock
    private MemberAddressLocator memberAddressLocator;

    private MemberUserAddressServiceImpl service;

    @BeforeEach
    void setUp() {
        com.baomidou.mybatisplus.core.metadata.TableInfoHelper.initTableInfo(
                new org.apache.ibatis.builder.MapperBuilderAssistant(new com.baomidou.mybatisplus.core.MybatisConfiguration(), "addressAccessTest"),
                MemberUserAddress.class);
        service = new MemberUserAddressServiceImpl();
        ReflectionTestUtils.setField(service, "memberClientUserMapper", org.mockito.Mockito.mock(vip.ql.member.modular.user.mapper.MemberClientUserMapper.class));
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "shopConfigRegionService", shopConfigRegionService);
        ReflectionTestUtils.setField(service, "memberUserAddressLogService", memberUserAddressLogService);
        ReflectionTestUtils.setField(service, "memberAddressLocator", memberAddressLocator);
        lenient().when(shopConfigRegionService.requireValid(any(RegionChain.class), eq(3)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void addGeocodesAddressWhenCoordinatesAreMissing() {
        when(memberAddressLocator.locate("湖南省长沙市开福区湘江中路1号")).thenReturn(new double[] {28.228209, 112.938814});
        when(mapper.insert(any(MemberUserAddress.class))).thenReturn(1);

        service.add(addParam(null, null));

        MemberUserAddress saved = captureInsert();
        assertEquals(new BigDecimal("28.228209"), saved.getLatitude());
        assertEquals(new BigDecimal("112.938814"), saved.getLongitude());
    }

    @Test
    void addKeepsCoordinatesSubmittedWithTheAddress() {
        when(mapper.insert(any(MemberUserAddress.class))).thenReturn(1);

        service.add(addParam(new BigDecimal("112.938814"), new BigDecimal("28.228209")));

        MemberUserAddress saved = captureInsert();
        assertEquals(new BigDecimal("28.228209"), saved.getLatitude());
        assertEquals(new BigDecimal("112.938814"), saved.getLongitude());
        verify(memberAddressLocator, never()).locate(anyString());
    }

    @Test
    void editKeepsStoredCoordinatesWhenTheAddressTextIsUnchanged() {
        MemberUserAddress existing = existingAddress();
        existing.setLatitude(new BigDecimal("28.228209"));
        existing.setLongitude(new BigDecimal("112.938814"));
        when(mapper.selectById(1L)).thenReturn(existing);
        when(mapper.updateById(any(MemberUserAddress.class))).thenReturn(1);

        service.edit(editParam("湘江中路1号", null, null));

        MemberUserAddress saved = captureUpdate();
        assertEquals(new BigDecimal("28.228209"), saved.getLatitude());
        assertEquals(new BigDecimal("112.938814"), saved.getLongitude());
        verify(memberAddressLocator, never()).locate(anyString());
    }

    @Test
    void editReplacesCoordinatesWhenTheDetailAddressChanges() {
        when(mapper.selectById(1L)).thenReturn(existingAddress());
        when(mapper.updateById(any(MemberUserAddress.class))).thenReturn(1);
        when(memberAddressLocator.locate("湖南省长沙市开福区新门牌8号")).thenReturn(new double[] {28.230000, 112.940000});

        service.edit(editParam("新门牌8号", null, null));

        MemberUserAddress saved = captureUpdate();
        assertEquals(new BigDecimal("28.230000"), saved.getLatitude());
        assertEquals(new BigDecimal("112.940000"), saved.getLongitude());
    }

    @Test
    void clientResultCopiesStoredCoordinates() {
        MemberUserAddress source = new MemberUserAddress();
        source.setLatitude(new BigDecimal("28.228209"));
        source.setLongitude(new BigDecimal("112.938814"));

        MemberUserAddressClientResult result = MemberUserAddressClientResult.from(source);

        assertEquals(new BigDecimal("28.228209"), result.getLatitude());
        assertEquals(new BigDecimal("112.938814"), result.getLongitude());
    }

    @Test
    void parseLocationReadsTencentGeocoderPoint() {
        double[] point = MemberAddressLocator.parseLocation(
                "{\"status\":0,\"result\":{\"location\":{\"lat\":28.228209,\"lng\":112.938814}}}");

        assertEquals(28.228209, point[0]);
        assertEquals(112.938814, point[1]);
        assertNull(MemberAddressLocator.parseLocation("{\"status\":310}"));
    }

    private MemberUserAddress captureInsert() {
        ArgumentCaptor<MemberUserAddress> captor = ArgumentCaptor.forClass(MemberUserAddress.class);
        verify(mapper).insert(captor.capture());
        return captor.getValue();
    }

    private MemberUserAddress captureUpdate() {
        ArgumentCaptor<MemberUserAddress> captor = ArgumentCaptor.forClass(MemberUserAddress.class);
        verify(mapper).updateById(captor.capture());
        return captor.getValue();
    }

    @Test
    void clientEditPreservesAccessWhenOldClientOmitsFields() {
        MemberUserAddress existing = existingAddress();
        existing.setAccessType("STAIRS");
        existing.setFloorNo(6);
        when(mapper.selectById(1L)).thenReturn(existing);
        when(mapper.updateById(any(MemberUserAddress.class))).thenReturn(1);
        service.clientEdit(1001L, editParam("湘江中路1号", null, null));
        MemberUserAddress saved = captureUpdate();
        assertEquals("STAIRS", saved.getAccessType());
        assertEquals(6, saved.getFloorNo());
    }

    @Test
    void switchToElevatorClearsFloorWithoutChangingCoordinates() {
        MemberUserAddress existing = existingAddress();
        existing.setAccessType("STAIRS");
        existing.setFloorNo(6);
        when(mapper.selectById(1L)).thenReturn(existing);
        when(mapper.updateById(any(MemberUserAddress.class))).thenReturn(1);
        MemberUserAddressEditParam param = editParam("湘江中路1号", null, null);
        param.setAccessType("ELEVATOR");
        service.edit(param);
        MemberUserAddress saved = captureUpdate();
        assertEquals("ELEVATOR", saved.getAccessType());
        assertNull(saved.getFloorNo());
        assertEquals(new BigDecimal("28.100000"), saved.getLatitude());
        assertEquals(new BigDecimal("112.900000"), saved.getLongitude());
        verify(memberAddressLocator, never()).locate(anyString());
    }

    @Test
    void persistsStairsAndCopiesAccessToClientResult() {
        when(mapper.insert(any(MemberUserAddress.class))).thenReturn(1);
        MemberUserAddressAddParam param = addParam(new BigDecimal("112.9"), new BigDecimal("28.1"));
        param.setAccessType("STAIRS");
        param.setFloorNo(6);
        service.clientAdd(1001L, param);
        MemberUserAddressClientResult result = MemberUserAddressClientResult.from(captureInsert());
        assertEquals("STAIRS", result.getAccessType());
        assertEquals(6, result.getFloorNo());
    }

    @Test
    void rejectsMissingOrInvalidStairFloorBeforePersisting() {
        for (Integer floor : new Integer[] {null, 0, -1, 1000}) {
            MemberUserAddressAddParam param = addParam(null, null);
            param.setAccessType("STAIRS");
            param.setFloorNo(floor);
            org.junit.jupiter.api.Assertions.assertThrows(vip.ql.common.exception.CommonException.class,
                    () -> service.add(param));
        }
        verify(mapper, never()).insert(any(MemberUserAddress.class));
    }

    @Test
    void rejectsUnknownAccessTypesAndOrphanFloor() {
        for (String type : new String[] {"LIFT", "", null}) {
            MemberUserAddressAddParam param = addParam(null, null);
            param.setAccessType(type);
            param.setFloorNo(6);
            org.junit.jupiter.api.Assertions.assertThrows(vip.ql.common.exception.CommonException.class,
                    () -> service.add(param));
        }
        verify(mapper, never()).insert(any(MemberUserAddress.class));
    }

    private MemberUserAddressAddParam addParam(BigDecimal longitude, BigDecimal latitude) {
        MemberUserAddressAddParam param = new MemberUserAddressAddParam();
        param.setUserId(1001L);
        param.setReceiverName("收货人");
        param.setReceiverPhone("13800138000");
        param.setProvinceId(1382534646L);
        param.setCityId(1695152042L);
        param.setDistrictId(686416522L);
        param.setProvince("湖南省");
        param.setCity("长沙市");
        param.setDistrict("开福区");
        param.setDetailAddress("湘江中路1号");
        param.setIsDefault("N");
        param.setLongitude(longitude);
        param.setLatitude(latitude);
        return param;
    }

    private MemberUserAddress existingAddress() {
        MemberUserAddress existing = new MemberUserAddress();
        existing.setId(1L);
        existing.setUserId(1001L);
        existing.setProvinceId(1382534646L);
        existing.setCityId(1695152042L);
        existing.setDistrictId(686416522L);
        existing.setDetailAddress("湘江中路1号");
        existing.setLatitude(new BigDecimal("28.100000"));
        existing.setLongitude(new BigDecimal("112.900000"));
        return existing;
    }

    private MemberUserAddressEditParam editParam(String detail, BigDecimal longitude, BigDecimal latitude) {
        MemberUserAddressEditParam param = new MemberUserAddressEditParam();
        param.setId(1L);
        param.setReceiverName("收货人");
        param.setReceiverPhone("13800138000");
        param.setProvinceId(1382534646L);
        param.setCityId(1695152042L);
        param.setDistrictId(686416522L);
        param.setProvince("湖南省");
        param.setCity("长沙市");
        param.setDistrict("开福区");
        param.setDetailAddress(detail);
        param.setIsDefault("N");
        param.setLongitude(longitude);
        param.setLatitude(latitude);
        return param;
    }
}
