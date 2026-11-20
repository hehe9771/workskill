/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.producttag.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.auth.core.util.StpLoginUserUtil;
import vip.ql.common.enums.CommonSortOrderEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.shop.modular.product.util.ShopProductAudienceRules;
import vip.ql.shop.modular.product.util.ShopProductAudienceRules.MemberRule;
import vip.ql.shop.modular.product.util.ShopProductAudienceRules.TagConfig;
import vip.ql.shop.modular.producttag.entity.ShopProductTag;
import vip.ql.shop.modular.producttag.entity.ShopProductTagIdentity;
import vip.ql.shop.modular.producttag.entity.ShopProductTagMember;
import vip.ql.shop.modular.producttag.entity.ShopProductTagRel;
import vip.ql.shop.modular.producttag.mapper.ShopProductTagIdentityMapper;
import vip.ql.shop.modular.producttag.mapper.ShopProductTagMapper;
import vip.ql.shop.modular.producttag.mapper.ShopProductTagMemberMapper;
import vip.ql.shop.modular.producttag.mapper.ShopProductTagRelMapper;
import vip.ql.shop.modular.producttag.param.ShopProductTagAddParam;
import vip.ql.shop.modular.producttag.param.ShopProductTagEditParam;
import vip.ql.shop.modular.producttag.param.ShopProductTagIdParam;
import vip.ql.shop.modular.producttag.param.ShopProductTagMemberParam;
import vip.ql.shop.modular.producttag.param.ShopProductTagPageParam;
import vip.ql.shop.modular.producttag.service.ShopProductTagService;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 商品功能标签 Service 实现
 **/
@Service
public class ShopProductTagServiceImpl extends ServiceImpl<ShopProductTagMapper, ShopProductTag>
        implements ShopProductTagService {

    @Resource
    private ShopProductTagIdentityMapper shopProductTagIdentityMapper;

    @Resource
    private ShopProductTagMemberMapper shopProductTagMemberMapper;

    @Resource
    private ShopProductTagRelMapper shopProductTagRelMapper;

    @Override
    public Page<ShopProductTag> page(ShopProductTagPageParam pageParam) {
        QueryWrapper<ShopProductTag> queryWrapper = new QueryWrapper<ShopProductTag>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(pageParam.getTagName())) {
            queryWrapper.lambda().like(ShopProductTag::getTagName, pageParam.getTagName());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getStatus())) {
            queryWrapper.lambda().eq(ShopProductTag::getStatus, pageParam.getStatus());
        }
        if (ObjectUtil.isAllNotEmpty(pageParam.getSortField(), pageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(pageParam.getSortOrder());
            queryWrapper.orderBy(true, pageParam.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(pageParam.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(ShopProductTag::getSortCode);
        }
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if (loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            return new Page<>();
        }
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ShopProductTagAddParam addParam) {
        assertUniqueTagName(addParam.getTenantId(), addParam.getTagName(), null);
        validateMembers(addParam.getMembers());
        ShopProductTag tag = BeanUtil.toBean(addParam, ShopProductTag.class);
        if (ObjectUtil.isEmpty(tag.getStatus())) {
            tag.setStatus("ENABLE");
        }
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if (loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            throw new CommonException("您没有权限增加商品功能标签");
        }
        this.save(tag);
        replaceIdentityAndMembers(tag.getId(), tag.getTenantId(), addParam.getIdentityCodes(), addParam.getMembers());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ShopProductTagEditParam editParam) {
        ShopProductTag tag = this.queryEntity(editParam.getId());
        assertUniqueTagName(editParam.getTenantId(), editParam.getTagName(), editParam.getId());
        validateMembers(editParam.getMembers());
        BeanUtil.copyProperties(editParam, tag);
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if (loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            throw new CommonException("您没有权限编辑商品功能标签");
        }
        this.updateById(tag);
        replaceIdentityAndMembers(tag.getId(), tag.getTenantId(), editParam.getIdentityCodes(), editParam.getMembers());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ShopProductTagIdParam> idParamList) {
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if (loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            throw new CommonException("您没有权限删除商品功能标签");
        }
        List<Long> ids = CollStreamUtil.toList(idParamList, ShopProductTagIdParam::getId);
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        for (Long tagId : ids) {
            shopProductTagRelMapper.physicalDeleteByTagId(tagId);
            shopProductTagIdentityMapper.physicalDeleteByTagId(tagId);
            shopProductTagMemberMapper.physicalDeleteByTagId(tagId);
        }
        this.removeByIds(ids);
    }

    @Override
    public ShopProductTag detail(ShopProductTagIdParam idParam) {
        ShopProductTag tag = this.queryEntity(idParam.getId());
        fillDetailExtras(tag);
        return tag;
    }

    @Override
    public ShopProductTag queryEntity(Serializable id) {
        ShopProductTag tag = this.getById(id);
        if (ObjectUtil.isEmpty(tag)) {
            throw new CommonException("商品功能标签不存在，id值为：{}", id);
        }
        return tag;
    }

    @Override
    public List<ShopProductTag> listEnabled() {
        return this.lambdaQuery()
                .eq(ShopProductTag::getStatus, "ENABLE")
                .orderByAsc(ShopProductTag::getSortCode)
                .list();
    }

    @Override
    public Map<Long, List<TagConfig>> loadEnabledTagConfigs(Collection<Long> productIds) {
        if (CollUtil.isEmpty(productIds)) {
            return Map.of();
        }
        List<ShopProductTagRel> rels = shopProductTagRelMapper.selectList(new LambdaQueryWrapper<ShopProductTagRel>()
                .in(ShopProductTagRel::getProductId, productIds));
        if (CollUtil.isEmpty(rels)) {
            return Map.of();
        }
        Set<Long> tagIds = rels.stream().map(ShopProductTagRel::getTagId).collect(Collectors.toCollection(LinkedHashSet::new));
        List<ShopProductTag> enabledTags = this.lambdaQuery()
                .in(ShopProductTag::getId, tagIds)
                .eq(ShopProductTag::getStatus, "ENABLE")
                .list();
        if (CollUtil.isEmpty(enabledTags)) {
            return Map.of();
        }
        Set<Long> enabledTagIds = enabledTags.stream().map(ShopProductTag::getId).collect(Collectors.toSet());
        Map<Long, TagConfig> configByTagId = buildTagConfigMap(enabledTagIds, enabledTags);

        Map<Long, List<TagConfig>> result = new HashMap<>();
        for (ShopProductTagRel rel : rels) {
            TagConfig config = configByTagId.get(rel.getTagId());
            if (config == null) {
                continue;
            }
            result.computeIfAbsent(rel.getProductId(), key -> new ArrayList<>()).add(config);
        }
        return result;
    }

    private Map<Long, TagConfig> buildTagConfigMap(Set<Long> enabledTagIds, List<ShopProductTag> enabledTags) {
        List<ShopProductTagIdentity> identities = shopProductTagIdentityMapper.selectList(
                new LambdaQueryWrapper<ShopProductTagIdentity>().in(ShopProductTagIdentity::getTagId, enabledTagIds));
        List<ShopProductTagMember> members = shopProductTagMemberMapper.selectList(
                new LambdaQueryWrapper<ShopProductTagMember>().in(ShopProductTagMember::getTagId, enabledTagIds));

        Map<Long, List<String>> tagLevelCodes = new HashMap<>();
        Map<String, List<String>> memberCodes = new HashMap<>();
        for (ShopProductTagIdentity identity : identities) {
            if (identity == null || StrUtil.isBlank(identity.getIdentityCode()) || identity.getTagId() == null) {
                continue;
            }
            String code = identity.getIdentityCode().trim();
            if (identity.getUserId() == null) {
                tagLevelCodes.computeIfAbsent(identity.getTagId(), key -> new ArrayList<>()).add(code);
                continue;
            }
            memberCodes.computeIfAbsent(memberKey(identity.getTagId(), identity.getUserId()), key -> new ArrayList<>()).add(code);
        }
        Map<Long, List<MemberRule>> memberRulesByTag = new HashMap<>();
        for (ShopProductTagMember member : members) {
            if (member == null || member.getTagId() == null || member.getUserId() == null) {
                continue;
            }
            List<String> codes = memberCodes.getOrDefault(memberKey(member.getTagId(), member.getUserId()), List.of());
            memberRulesByTag.computeIfAbsent(member.getTagId(), key -> new ArrayList<>()).add(toMemberRule(member, codes));
        }

        Map<Long, TagConfig> configByTagId = new LinkedHashMap<>();
        for (ShopProductTag tag : enabledTags) {
            List<String> codes = tagLevelCodes.getOrDefault(tag.getId(), List.of());
            List<MemberRule> rules = memberRulesByTag.getOrDefault(tag.getId(), List.of());
            configByTagId.put(tag.getId(), new TagConfig(tag.getId(), tag.getTagName(), codes, rules));
        }
        return configByTagId;
    }

    private MemberRule toMemberRule(ShopProductTagMember row, List<String> identityCodes) {
        return new MemberRule(row.getUserId(), isYes(row.getSeeSelf()), isYes(row.getSeeDirect()), isYes(row.getSeeTeam()),
                identityCodes);
    }

    private void fillDetailExtras(ShopProductTag tag) {
        List<ShopProductTagIdentity> identities = shopProductTagIdentityMapper.selectList(
                new LambdaQueryWrapper<ShopProductTagIdentity>().eq(ShopProductTagIdentity::getTagId, tag.getId()));
        List<String> tagLevelCodes = new ArrayList<>();
        Map<Long, List<String>> codesByUser = new HashMap<>();
        for (ShopProductTagIdentity identity : identities) {
            if (identity == null || StrUtil.isBlank(identity.getIdentityCode())) {
                continue;
            }
            String code = identity.getIdentityCode().trim();
            if (identity.getUserId() == null) {
                tagLevelCodes.add(code);
            } else {
                codesByUser.computeIfAbsent(identity.getUserId(), key -> new ArrayList<>()).add(code);
            }
        }
        tag.setIdentityCodes(tagLevelCodes);

        List<ShopProductTagMember> memberRows = shopProductTagMemberMapper.selectList(
                new LambdaQueryWrapper<ShopProductTagMember>().eq(ShopProductTagMember::getTagId, tag.getId()));
        tag.setMembers(memberRows.stream()
                .map(row -> toMemberParam(row, codesByUser.getOrDefault(row.getUserId(), List.of())))
                .collect(Collectors.toList()));
    }

    private ShopProductTagMemberParam toMemberParam(ShopProductTagMember row, List<String> identityCodes) {
        ShopProductTagMemberParam param = new ShopProductTagMemberParam();
        param.setUserId(row.getUserId());
        param.setSeeSelf(normalizeYn(row.getSeeSelf()));
        param.setSeeDirect(normalizeYn(row.getSeeDirect()));
        param.setSeeTeam(normalizeYn(row.getSeeTeam()));
        param.setIdentityCodes(identityCodes == null ? List.of() : identityCodes);
        return param;
    }

    private void replaceIdentityAndMembers(Long tagId, String tenantId, List<String> identityCodes,
                                           List<ShopProductTagMemberParam> members) {
        shopProductTagIdentityMapper.physicalDeleteByTagId(tagId);
        shopProductTagMemberMapper.physicalDeleteByTagId(tagId);

        if (CollUtil.isEmpty(members)) {
            insertIdentityRows(tagId, tenantId, null, identityCodes);
            return;
        }
        for (ShopProductTagMemberParam memberParam : members) {
            if (memberParam == null || memberParam.getUserId() == null) {
                continue;
            }
            ShopProductTagMember row = new ShopProductTagMember();
            row.setId(IdWorker.getId());
            row.setTenantId(tenantId);
            row.setTagId(tagId);
            row.setUserId(memberParam.getUserId());
            row.setSeeSelf(normalizeYn(memberParam.getSeeSelf()));
            row.setSeeDirect(normalizeYn(memberParam.getSeeDirect()));
            row.setSeeTeam(normalizeYn(memberParam.getSeeTeam()));
            shopProductTagMemberMapper.insert(row);
            List<String> rowCodes = memberParam.getIdentityCodes() != null ? memberParam.getIdentityCodes() : identityCodes;
            insertIdentityRows(tagId, tenantId, memberParam.getUserId(), rowCodes);
        }
    }

    private void insertIdentityRows(Long tagId, String tenantId, Long userId, List<String> identityCodes) {
        if (CollUtil.isEmpty(identityCodes)) {
            return;
        }
        Set<String> deduped = new LinkedHashSet<>();
        for (String code : identityCodes) {
            if (StrUtil.isNotBlank(code)) {
                deduped.add(code.trim());
            }
        }
        for (String code : deduped) {
            ShopProductTagIdentity row = new ShopProductTagIdentity();
            row.setId(IdWorker.getId());
            row.setTenantId(tenantId);
            row.setTagId(tagId);
            row.setUserId(userId);
            row.setIdentityCode(code);
            shopProductTagIdentityMapper.insert(row);
        }
    }

    private void validateMembers(List<ShopProductTagMemberParam> members) {
        if (CollUtil.isEmpty(members)) {
            return;
        }
        for (ShopProductTagMemberParam member : members) {
            if (member == null || member.getUserId() == null) {
                continue;
            }
            ShopProductAudienceRules.assertMemberScope(
                    isYes(member.getSeeSelf()), isYes(member.getSeeDirect()), isYes(member.getSeeTeam()));
        }
    }

    private void assertUniqueTagName(String tenantId, String tagName, Long excludeId) {
        if (StrUtil.isBlank(tagName)) {
            return;
        }
        var query = this.lambdaQuery().eq(ShopProductTag::getTagName, tagName.trim());
        if (StrUtil.isNotBlank(tenantId)) {
            query.eq(ShopProductTag::getTenantId, tenantId);
        } else {
            query.isNull(ShopProductTag::getTenantId);
        }
        if (excludeId != null) {
            query.ne(ShopProductTag::getId, excludeId);
        }
        if (query.count() > 0) {
            throw new CommonException("标签名称已存在");
        }
    }

    private static String memberKey(Long tagId, Long userId) {
        return tagId + ":" + userId;
    }

    private static boolean isYes(String value) {
        return "Y".equalsIgnoreCase(StrUtil.trim(value));
    }

    private static String normalizeYn(String value) {
        return isYes(value) ? "Y" : "N";
    }
}
