/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.roleaccount.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.biz.modular.investment.enums.BizRoleCategoryEnum;
import vip.ql.biz.modular.investment.mapper.BizRoleMapper;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleResolveService;
import vip.ql.order.modular.business.enums.ProductAllocRoleEnum;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 财务角色Resolve服务实现
 *
 * @author lyq
 */
@Service
public class FinanceRoleResolveServiceImpl implements FinanceRoleResolveService {

    private static final List<String> ACTIVE_STATUSES = List.of("active", "pending_payment");

    @Resource
    private BizRoleMapper bizRoleMapper;

    /**
     * 按分佣角色码找用户当前可入账的业务角色（启用或待缴尾款）。
     */
    @Override
    public Long resolveRoleId(Long userId, String allocRoleCode) {
        if (userId == null || StrUtil.isBlank(allocRoleCode)) {
            return null;
        }
        List<String> beneficiaryCodes = beneficiaryCodesForAllocRole(allocRoleCode);
        if (beneficiaryCodes.isEmpty()) {
            return null;
        }
        List<BizRole> roles = bizRoleMapper.selectList(new LambdaQueryWrapper<BizRole>()
                .eq(BizRole::getUserId, userId)
                .in(BizRole::getStatus, ACTIVE_STATUSES)
                .and(w -> {
                    w.in(BizRole::getBeneficiaryCode, beneficiaryCodes);
                    for (String code : beneficiaryCodes) {
                        for (Long[] pair : BizRoleCategoryEnum.typeLevelPairsForBeneficiary(code)) {
                            w.or(i -> i.and(j -> j.isNull(BizRole::getBeneficiaryCode)
                                            .or()
                                            .eq(BizRole::getBeneficiaryCode, StrUtil.EMPTY))
                                    .eq(BizRole::getTypeId, pair[0])
                                    .eq(BizRole::getLevelId, pair[1]));
                        }
                    }
                })
                .orderByDesc(BizRole::getCreateTime));
        if (roles.isEmpty()) {
            // 编码对不上但用户只有一个可用角色时，入到这个角色，避免失败记录一直增加
            List<BizRole> owned = bizRoleMapper.selectList(new LambdaQueryWrapper<BizRole>()
                    .eq(BizRole::getUserId, userId)
                    .in(BizRole::getStatus, ACTIVE_STATUSES)
                    .orderByDesc(BizRole::getCreateTime));
            if (owned.size() == 1 && owned.get(0).getId() != null) {
                return owned.get(0).getId();
            }
            return null;
        }
        if (roles.get(0).getId() == null) {
            return null;
        }
        return roles.get(0).getId();
    }

    @Override
    public List<String> beneficiaryCodesForAllocRole(String allocRoleCode) {
        if (StrUtil.isBlank(allocRoleCode)) {
            return List.of();
        }
        ProductAllocRoleEnum roleEnum = null;
        for (ProductAllocRoleEnum item : ProductAllocRoleEnum.values()) {
            if (item.getCode().equalsIgnoreCase(allocRoleCode)) {
                roleEnum = item;
                break;
            }
        }
        if (roleEnum == null) {
            // 签到抽奖写入的是会员角色编码（providerB、custom_stationmaster），不是分佣枚举码
            return aliasesOfBeneficiaryCode(allocRoleCode);
        }
        return switch (roleEnum) {
            case PROVINCE_AGENT -> List.of("agentProvince");
            case CITY_AGENT -> List.of("agentCity", "citycompany");
            case DISTRICT_AGENT -> List.of("agentDistrict");
            case INVESTMENT_CENTER -> List.of("investment");
            case WAREHOUSE -> List.of("deliveryWarehouse");
            case DELIVERY_STATION -> List.of("deliveryStation");
            case BRANCH -> List.of("branch");
            // 盟主/推广商直推佣金：历史 providerA + 现行 custom_stationmaster + 兼容别名 custom_meng
            case DIRECT_REFERRER, DIRECT_ALLIANCE, REFERRER_FIXED -> List.of("providerA", "custom_stationmaster", "custom_meng");
            case PARENT_SERVICE_PROVIDER, BIND_SERVICE_PROVIDER, DIRECT_SERVICE_PROVIDER -> List.of("providerB");
            case SHAREHOLDER -> List.of("shareholder");
            case COFOUNDER -> List.of("cofounder");
        };
    }

    @Override
    public List<String> allocRoleCodesForBeneficiary(String beneficiaryCode) {
        String code = StrUtil.blankToDefault(beneficiaryCode, "").trim();
        List<String> allocCodes = switch (code) {
            case "agentProvince" -> List.of(ProductAllocRoleEnum.PROVINCE_AGENT.getCode());
            case "agentCity", "citycompany" -> List.of(ProductAllocRoleEnum.CITY_AGENT.getCode());
            case "agentDistrict" -> List.of(ProductAllocRoleEnum.DISTRICT_AGENT.getCode());
            case "investment" -> List.of(ProductAllocRoleEnum.INVESTMENT_CENTER.getCode());
            case "deliveryWarehouse" -> List.of(ProductAllocRoleEnum.WAREHOUSE.getCode());
            case "deliveryStation" -> List.of(ProductAllocRoleEnum.DELIVERY_STATION.getCode());
            case "branch", "branchNation" -> List.of(ProductAllocRoleEnum.BRANCH.getCode());
            case "providerA", "custom_stationmaster", "custom_meng" -> List.of(
                    ProductAllocRoleEnum.DIRECT_ALLIANCE.getCode(),
                    ProductAllocRoleEnum.DIRECT_REFERRER.getCode(),
                    ProductAllocRoleEnum.REFERRER_FIXED.getCode());
            case "providerB" -> List.of(
                    ProductAllocRoleEnum.PARENT_SERVICE_PROVIDER.getCode(),
                    ProductAllocRoleEnum.BIND_SERVICE_PROVIDER.getCode(),
                    ProductAllocRoleEnum.DIRECT_SERVICE_PROVIDER.getCode());
            case "shareholder" -> List.of(ProductAllocRoleEnum.SHAREHOLDER.getCode());
            case "cofounder" -> List.of(ProductAllocRoleEnum.COFOUNDER.getCode());
            default -> List.of();
        };
        // 红包签到佣金写入的是会员角色编码，收益列表要同时命中分佣枚举码和这个编码
        List<String> aliases = aliasesOfBeneficiaryCode(code);
        if (allocCodes.isEmpty() && aliases.isEmpty()) {
            return List.of();
        }
        List<String> merged = new ArrayList<>(allocCodes.size() + aliases.size());
        merged.addAll(allocCodes);
        for (String alias : aliases) {
            if (!merged.contains(alias)) {
                merged.add(alias);
            }
        }
        return List.copyOf(merged);
    }

    /** 会员角色编码及其历史别名。分佣枚举码以外的未知值不参与匹配。比较忽略大小写，返回库存里的规范编码。 */
    private static List<String> aliasesOfBeneficiaryCode(String code) {
        if (StrUtil.isBlank(code)) {
            return List.of();
        }
        return switch (code.trim().toLowerCase(Locale.ROOT)) {
            case "providera", "custom_stationmaster", "custom_meng" ->
                    List.of("providerA", "custom_stationmaster", "custom_meng");
            case "custom_waterfactory", "curstom_waterfactory" ->
                    List.of("custom_waterfactory", "curstom_waterfactory");
            case "custom_car", "curtom_carrier" -> List.of("custom_car", "curtom_carrier");
            case "providerb" -> List.of("providerB");
            case "deliverystation" -> List.of("deliveryStation");
            case "deliverywarehouse" -> List.of("deliveryWarehouse");
            case "agentdistrict" -> List.of("agentDistrict");
            case "agentcity" -> List.of("agentCity");
            case "agentprovince" -> List.of("agentProvince");
            case "branch" -> List.of("branch");
            case "citycompany" -> List.of("citycompany");
            case "investment" -> List.of("investment");
            case "shareholder" -> List.of("shareholder");
            case "cofounder" -> List.of("cofounder");
            default -> List.of();
        };
    }

    @Override
    public BizRole requireOwnedActiveRole(Long userId, Long roleId) {
        if (roleId == null) {
            throw new CommonException("角色ID不能为空");
        }
        BizRole role = bizRoleMapper.selectById(roleId);
        if (ObjectUtil.isEmpty(role)) {
            throw new CommonException("角色不存在，id值为：{}", roleId);
        }
        if (userId == null || !userId.equals(role.getUserId())) {
            throw new CommonException("无权操作该角色");
        }
        if (!ACTIVE_STATUSES.contains(role.getStatus())) {
            throw new CommonException("角色状态不可用：{}", role.getStatus());
        }
        return role;
    }
}
