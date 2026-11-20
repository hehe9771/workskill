/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.address.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.auth.core.pojo.SaBaseLoginUser;
import vip.ql.auth.core.util.StpLoginUserUtil;
import vip.ql.common.enums.CommonSortOrderEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.common.util.AddressAccessUtil;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.member.modular.address.entity.MemberUserAddress;
import vip.ql.member.modular.address.entity.MemberUserAddressLog;
import vip.ql.member.modular.address.mapper.MemberUserAddressMapper;
import vip.ql.member.modular.address.param.MemberUserAddressAddParam;
import vip.ql.member.modular.address.param.MemberUserAddressEditParam;
import vip.ql.member.modular.address.param.MemberUserAddressIdParam;
import vip.ql.member.modular.address.param.MemberUserAddressPageParam;
import vip.ql.member.modular.address.service.MemberUserAddressLogService;
import vip.ql.member.modular.address.service.MemberUserAddressService;
import vip.ql.member.modular.address.support.MemberAddressLocator;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.support.MemberUserIdResolveSupport;
import vip.ql.shopconfig.modular.region.service.ShopConfigRegionService;
import vip.ql.shopconfig.modular.region.support.RegionChain;
import vip.ql.shopconfig.modular.region.support.RegionNames;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 会员收货地址Service接口实现类
 *
 * @author lyq
 */
@Slf4j
@Service
public class MemberUserAddressServiceImpl extends ServiceImpl<MemberUserAddressMapper, MemberUserAddress>
        implements MemberUserAddressService {

    @Resource
    private MemberUserIdResolveSupport memberUserIdResolveSupport;

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private ShopConfigRegionService shopConfigRegionService;

    @Resource
    private MemberUserAddressLogService memberUserAddressLogService;

    @Resource
    private MemberAddressLocator memberAddressLocator;

    @Override
    public Page<MemberUserAddress> page(MemberUserAddressPageParam pageParam) {
        QueryWrapper<MemberUserAddress> queryWrapper = new QueryWrapper<MemberUserAddress>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(pageParam.getUserId())) {
            queryWrapper.lambda().eq(MemberUserAddress::getUserId,
                    memberUserIdResolveSupport.resolveForFilter(pageParam.getUserId()));
        }
        if (ObjectUtil.isNotEmpty(pageParam.getReceiverName())) {
            queryWrapper.lambda().like(MemberUserAddress::getReceiverName, pageParam.getReceiverName());
        }
        if (ObjectUtil.isAllNotEmpty(pageParam.getSortField(), pageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(pageParam.getSortOrder());
            queryWrapper.orderBy(true, pageParam.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(pageParam.getSortField()));
        } else {
            queryWrapper.lambda().orderByDesc(MemberUserAddress::getCreateTime);
        }
        Page<MemberUserAddress> page = this.page(CommonPageRequest.defaultPage(), queryWrapper);
        fillCid(page.getRecords());
        fillRegionNames(page.getRecords());
        return page;
    }

    private void fillCid(List<MemberUserAddress> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        List<Long> userIds = records.stream()
                .map(MemberUserAddress::getUserId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (userIds.isEmpty()) {
            return;
        }
        Map<Long, Integer> cidMap = memberClientUserMapper.selectList(new LambdaQueryWrapper<MemberClientUser>()
                        .select(MemberClientUser::getId, MemberClientUser::getCid)
                        .in(MemberClientUser::getId, userIds))
                .stream()
                .filter(u -> u.getCid() != null)
                .collect(Collectors.toMap(MemberClientUser::getId, MemberClientUser::getCid, (a, b) -> a));
        records.forEach(row -> row.setCid(cidMap.get(row.getUserId())));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(MemberUserAddressAddParam addParam) {
        MemberUserAddress entity = BeanUtil.toBean(addParam, MemberUserAddress.class);
        var access = AddressAccessUtil.resolve(null, null, addParam.getAccessType(), addParam.getFloorNo());
        entity.setAccessType(access.accessType());
        entity.setFloorNo(access.floorNo());
        applyRegion(entity, addParam.getProvinceId(), addParam.getCityId(), addParam.getDistrictId());
        clearRegionNames(entity);
        applyCoordinates(entity, addParam.getProvince(), addParam.getCity(), addParam.getDistrict(),
                addParam.getDetailAddress(), addParam.getLongitude(), addParam.getLatitude(), true, null, null);
        entity.setIsDefault(normalizeDefault(addParam.getIsDefault()));
        clearOtherDefaultsIfNeeded(entity.getUserId(), null, entity.getIsDefault());
        this.save(entity);
        writeLog("ADMIN", entity.getUserId(), entity.getId(), "ADD", "新增地址", addressText(entity));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(MemberUserAddressEditParam editParam) {
        MemberUserAddress entity = this.queryEntity(editParam.getId());
        String beforeText = addressText(BeanUtil.copyProperties(entity, MemberUserAddress.class));
        boolean addressChanged = isAddressChanged(entity, editParam.getProvinceId(), editParam.getCityId(),
                editParam.getDistrictId(), editParam.getDetailAddress());
        BigDecimal previousLatitude = entity.getLatitude();
        BigDecimal previousLongitude = entity.getLongitude();
        var access = AddressAccessUtil.resolve(entity.getAccessType(), entity.getFloorNo(),
                editParam.getAccessType(), editParam.getFloorNo());
        BeanUtil.copyProperties(editParam, entity);
        entity.setAccessType(access.accessType());
        entity.setFloorNo(access.floorNo());
        applyRegion(entity, editParam.getProvinceId(), editParam.getCityId(), editParam.getDistrictId());
        clearRegionNames(entity);
        applyCoordinates(entity, editParam.getProvince(), editParam.getCity(), editParam.getDistrict(),
                editParam.getDetailAddress(), editParam.getLongitude(), editParam.getLatitude(), addressChanged,
                previousLongitude, previousLatitude);
        entity.setIsDefault(normalizeDefault(editParam.getIsDefault()));
        clearOtherDefaultsIfNeeded(entity.getUserId(), entity.getId(), entity.getIsDefault());
        this.updateById(entity);
        writeLog("ADMIN", entity.getUserId(), entity.getId(), "EDIT", "编辑地址",
                changeRemark(beforeText, addressText(entity)));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<MemberUserAddressIdParam> idParamList) {
        List<Long> ids = CollStreamUtil.toList(idParamList, MemberUserAddressIdParam::getId);
        List<MemberUserAddress> rows = this.listByIds(ids);
        for (MemberUserAddress row : rows) {
            writeLog("ADMIN", row.getUserId(), row.getId(), "DELETE", "删除地址", addressText(row));
        }
        this.removeByIds(ids);
    }

    @Override
    public MemberUserAddress detail(MemberUserAddressIdParam idParam) {
        MemberUserAddress entity = this.queryEntity(idParam.getId());
        fillRegionNames(List.of(entity));
        return entity;
    }

    @Override
    public MemberUserAddress queryEntity(Serializable id) {
        MemberUserAddress entity = this.getById(id);
        if (ObjectUtil.isEmpty(entity)) {
            throw new CommonException("收货地址不存在，id值为：{}", id);
        }
        return entity;
    }

    @Override
    public List<MemberUserAddress> clientList(Long userId) {
        List<MemberUserAddress> records = this.list(new LambdaQueryWrapper<MemberUserAddress>()
                .eq(MemberUserAddress::getUserId, userId)
                .orderByDesc(MemberUserAddress::getIsDefault)
                .orderByDesc(MemberUserAddress::getCreateTime));
        fillRegionNames(records);
        return records;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void clientAdd(Long userId, MemberUserAddressAddParam addParam) {
        MemberUserAddress entity = BeanUtil.toBean(addParam, MemberUserAddress.class);
        var access = AddressAccessUtil.resolve(null, null, addParam.getAccessType(), addParam.getFloorNo());
        entity.setAccessType(access.accessType());
        entity.setFloorNo(access.floorNo());
        applyRegion(entity, addParam.getProvinceId(), addParam.getCityId(), addParam.getDistrictId());
        entity.setUserId(userId);
        clearRegionNames(entity);
        applyCoordinates(entity, addParam.getProvince(), addParam.getCity(), addParam.getDistrict(),
                addParam.getDetailAddress(), addParam.getLongitude(), addParam.getLatitude(), true, null, null);
        boolean firstAddress = this.count(new LambdaQueryWrapper<MemberUserAddress>()
                .eq(MemberUserAddress::getUserId, userId)) == 0;
        entity.setIsDefault(firstAddress ? "Y" : normalizeDefault(addParam.getIsDefault()));
        clearOtherDefaultsIfNeeded(userId, null, entity.getIsDefault());
        this.save(entity);
        writeLog("CLIENT", userId, entity.getId(), "ADD", "新增地址", addressText(entity));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void clientEdit(Long userId, MemberUserAddressEditParam editParam) {
        MemberUserAddress entity = this.queryEntity(editParam.getId());
        if (!userId.equals(entity.getUserId())) {
            throw new CommonException("无权编辑该收货地址");
        }
        String beforeText = addressText(BeanUtil.copyProperties(entity, MemberUserAddress.class));
        boolean addressChanged = isAddressChanged(entity, editParam.getProvinceId(), editParam.getCityId(),
                editParam.getDistrictId(), editParam.getDetailAddress());
        BigDecimal previousLatitude = entity.getLatitude();
        BigDecimal previousLongitude = entity.getLongitude();
        var access = AddressAccessUtil.resolve(entity.getAccessType(), entity.getFloorNo(),
                editParam.getAccessType(), editParam.getFloorNo());
        BeanUtil.copyProperties(editParam, entity);
        entity.setAccessType(access.accessType());
        entity.setFloorNo(access.floorNo());
        applyRegion(entity, editParam.getProvinceId(), editParam.getCityId(), editParam.getDistrictId());
        clearRegionNames(entity);
        applyCoordinates(entity, editParam.getProvince(), editParam.getCity(), editParam.getDistrict(),
                editParam.getDetailAddress(), editParam.getLongitude(), editParam.getLatitude(), addressChanged,
                previousLongitude, previousLatitude);
        entity.setIsDefault(normalizeDefault(editParam.getIsDefault()));
        clearOtherDefaultsIfNeeded(userId, entity.getId(), entity.getIsDefault());
        this.updateById(entity);
        writeLog("CLIENT", userId, entity.getId(), "EDIT", "编辑地址",
                changeRemark(beforeText, addressText(entity)));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void clientDelete(Long userId, List<MemberUserAddressIdParam> idParamList) {
        boolean deletingDefault = false;
        List<MemberUserAddress> rows = new ArrayList<>();
        for (MemberUserAddressIdParam idParam : idParamList) {
            MemberUserAddress entity = this.queryEntity(idParam.getId());
            if (!userId.equals(entity.getUserId())) {
                throw new CommonException("无权删除该收货地址，id值为：{}", idParam.getId());
            }
            deletingDefault = deletingDefault || "Y".equalsIgnoreCase(entity.getIsDefault());
            rows.add(entity);
        }
        for (MemberUserAddress row : rows) {
            writeLog("CLIENT", userId, row.getId(), "DELETE", "删除地址", addressText(row));
        }
        this.removeByIds(CollStreamUtil.toList(idParamList, MemberUserAddressIdParam::getId));
        if (deletingDefault) {
            MemberUserAddress replacement = this.getOne(new LambdaQueryWrapper<MemberUserAddress>()
                    .eq(MemberUserAddress::getUserId, userId)
                    .orderByDesc(MemberUserAddress::getCreateTime)
                    .last("LIMIT 1"), false);
            if (replacement != null) {
                replacement.setIsDefault("Y");
                this.updateById(replacement);            }
        }
    }

    private String normalizeDefault(String value) {
        return "Y".equalsIgnoreCase(value) ? "Y" : "N";
    }

    private static boolean isAddressChanged(MemberUserAddress before, Long provinceId, Long cityId, Long districtId,
            String detail) {
        return !Objects.equals(before.getProvinceId(), provinceId)
                || !Objects.equals(before.getCityId(), cityId)
                || !Objects.equals(before.getDistrictId(), districtId)
                || !StrUtil.equals(StrUtil.nullToEmpty(before.getDetailAddress()), StrUtil.nullToEmpty(detail));
    }

    /**
     * 有提交坐标就直接存。地址没变且原来有坐标则保留。否则按省市区和详细地址向地图要坐标。
     * 地图失败时，地址变了就清掉旧坐标，避免用过期点筛选配送站。
     */
    private void applyCoordinates(MemberUserAddress entity, String province, String city, String district,
            String detail, BigDecimal longitude, BigDecimal latitude, boolean addressChanged,
            BigDecimal previousLongitude, BigDecimal previousLatitude) {
        if (longitude != null && latitude != null) {
            entity.setLongitude(coordinate(longitude));
            entity.setLatitude(coordinate(latitude));
            return;
        }
        if (!addressChanged && previousLongitude != null && previousLatitude != null) {
            entity.setLongitude(previousLongitude);
            entity.setLatitude(previousLatitude);
            return;
        }
        double[] point = locateAddress(entity, province, city, district, detail);
        if (point != null) {
            entity.setLatitude(coordinate(point[0]));
            entity.setLongitude(coordinate(point[1]));
            return;
        }
        entity.setLongitude(addressChanged ? null : previousLongitude);
        entity.setLatitude(addressChanged ? null : previousLatitude);
    }

    private double[] locateAddress(MemberUserAddress entity, String province, String city, String district,
            String detail) {
        if (memberAddressLocator == null) {
            return null;
        }
        String line = geocodeLine(entity, province, city, district, detail);
        if (StrUtil.isBlank(line)) {
            return null;
        }
        try {
            return memberAddressLocator.locate(line);
        } catch (RuntimeException ex) {
            log.warn("收货地址地理编码失败 addressId={}", entity.getId(), ex);
            return null;
        }
    }

    private String geocodeLine(MemberUserAddress entity, String province, String city, String district, String detail) {
        String provinceName = StrUtil.trim(province);
        String cityName = StrUtil.trim(city);
        String districtName = StrUtil.trim(district);
        if (StrUtil.isAllBlank(provinceName, cityName, districtName) && shopConfigRegionService != null) {
            try {
                RegionNames names = shopConfigRegionService.namesOf(
                        new RegionChain(entity.getProvinceId(), entity.getCityId(), entity.getDistrictId()));
                if (names != null) {
                    provinceName = names.province();
                    cityName = names.city();
                    districtName = names.district();
                }
            } catch (RuntimeException ex) {
                log.warn("收货地址地理编码读取地区名称失败 addressId={}", entity.getId(), ex);
            }
        }
        return StrUtil.trim(StrUtil.nullToEmpty(provinceName) + StrUtil.nullToEmpty(cityName)
                + StrUtil.nullToEmpty(districtName) + StrUtil.nullToEmpty(detail));
    }

    private static BigDecimal coordinate(BigDecimal value) {
        return value.setScale(6, RoundingMode.HALF_UP);
    }

    private static BigDecimal coordinate(double value) {
        return BigDecimal.valueOf(value).setScale(6, RoundingMode.HALF_UP);
    }

    private void applyRegion(MemberUserAddress entity, Long provinceId, Long cityId, Long districtId) {
        RegionChain chain = shopConfigRegionService.requireValid(
                new RegionChain(provinceId, cityId, districtId), 3);
        entity.setProvinceId(chain.provinceId());
        entity.setCityId(chain.cityId());
        entity.setDistrictId(chain.districtId());
    }

    private void clearRegionNames(MemberUserAddress entity) {
        entity.setProvince(null);
        entity.setCity(null);
        entity.setDistrict(null);
    }

    private void fillRegionNames(List<MemberUserAddress> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        records.forEach(entity -> {
            RegionNames names = shopConfigRegionService.namesOf(
                    new RegionChain(entity.getProvinceId(), entity.getCityId(), entity.getDistrictId()));
            if (entity.getProvinceId() != null) {
                entity.setProvince(names.province());
            }
            if (entity.getCityId() != null) {
                entity.setCity(names.city());
            }
            if (entity.getDistrictId() != null) {
                entity.setDistrict(names.district());
            }
        });
    }

    private void writeLog(String source, Long userId, Long addressId, String actionType, String actionDesc, String remark) {
        MemberUserAddressLog log = new MemberUserAddressLog();
        log.setUserId(userId);
        log.setAddressId(addressId);
        log.setActionType(actionType);
        log.setActionDesc(actionDesc);
        log.setRemark(limitRemark(remark));
        log.setOpSource(source);
        if ("CLIENT".equals(source)) {
            log.setOperatorId(userId == null ? null : String.valueOf(userId));
            log.setOperatorName(clientOperatorName(userId));
        } else {
            fillAdminOperator(log);
        }
        memberUserAddressLogService.saveLog(log);
    }

    private void fillAdminOperator(MemberUserAddressLog log) {
        try {
            SaBaseLoginUser loginUser = StpLoginUserUtil.getLoginUser();
            if (loginUser != null) {
                log.setOperatorId(loginUser.getId());
                log.setOperatorName(loginUser.getName());
            }
        } catch (Exception ignored) {
            // 无后台登录上下文时仍保留操作内容
        }
    }

    private String clientOperatorName(Long userId) {
        if (userId == null) {
            return "会员";
        }
        MemberClientUser user = memberClientUserMapper.selectById(userId);
        if (user == null) {
            return "会员";
        }
        return StrUtil.blankToDefault(StrUtil.blankToDefault(user.getNickname(), user.getPhone()), "会员");
    }

    private String changeRemark(String before, String after) {
        if (StrUtil.equals(before, after)) {
            return after;
        }
        return before + " → " + after;
    }

    private String addressText(MemberUserAddress entity) {
        if (entity == null) {
            return "";
        }
        String region = "";
        try {
            RegionNames names = shopConfigRegionService.namesOf(
                    new RegionChain(entity.getProvinceId(), entity.getCityId(), entity.getDistrictId()));
            if (names != null) {
                region = StrUtil.nullToEmpty(names.province())
                        + StrUtil.nullToEmpty(names.city())
                        + StrUtil.nullToEmpty(names.district());
            }
        } catch (Exception ignored) {
            region = "";
        }
        if (StrUtil.isBlank(region)) {
            region = StrUtil.nullToEmpty(entity.getProvince())
                    + StrUtil.nullToEmpty(entity.getCity())
                    + StrUtil.nullToEmpty(entity.getDistrict());
        }
        String defaultText = "Y".equalsIgnoreCase(entity.getIsDefault()) ? "默认" : "非默认";
        return StrUtil.format("{} {} {}{} {}",
                StrUtil.blankToDefault(entity.getReceiverName(), "-"),
                StrUtil.blankToDefault(entity.getReceiverPhone(), "-"),
                region,
                StrUtil.nullToEmpty(entity.getDetailAddress()),
                defaultText) + " " + AddressAccessUtil.text(entity.getAccessType(), entity.getFloorNo());
    }

    private String limitRemark(String remark) {
        if (remark != null && remark.length() > 1000) {
            return remark.substring(0, 1000);
        }
        return remark;
    }

    private void clearOtherDefaultsIfNeeded(Long userId, Long excludeId, String isDefault) {
        if (!"Y".equals(isDefault) || userId == null) {
            return;
        }
        this.update(new LambdaUpdateWrapper<MemberUserAddress>()
                .eq(MemberUserAddress::getUserId, userId)
                .ne(excludeId != null, MemberUserAddress::getId, excludeId)
                .eq(MemberUserAddress::getIsDefault, "Y")
                .set(MemberUserAddress::getIsDefault, "N"));
    }
}
