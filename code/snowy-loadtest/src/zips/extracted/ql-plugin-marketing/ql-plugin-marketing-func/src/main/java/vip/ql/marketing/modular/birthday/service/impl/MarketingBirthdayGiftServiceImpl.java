/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.birthday.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.enums.CommonSortOrderEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.marketing.core.util.MarketingSerialIdUtil;
import vip.ql.marketing.modular.birthday.entity.MarketingBirthdayGift;
import vip.ql.marketing.modular.birthday.mapper.MarketingBirthdayGiftMapper;
import vip.ql.marketing.modular.birthday.param.*;
import vip.ql.marketing.modular.birthday.service.MarketingBirthdayGiftService;

import java.util.ArrayList;
import java.util.Objects;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 生日有礼Service实现
 *
 * @author lyq
 **/
@Service
public class MarketingBirthdayGiftServiceImpl extends ServiceImpl<MarketingBirthdayGiftMapper, MarketingBirthdayGift>
        implements MarketingBirthdayGiftService {

    private static final String VALIDITY_CUSTOM = "CUSTOM";
    private static final String PUSH_SPECIFIED = "SPECIFIED";
    private static final String AUDIENCE_SPECIFIED = "SPECIFIED";
    private static final String YES = "YES";
    private static final String STATUS_ENABLED = "ENABLED";

    @Override
    public Page<MarketingBirthdayGift> page(MarketingBirthdayGiftPageParam param) {
        QueryWrapper<MarketingBirthdayGift> queryWrapper = new QueryWrapper<MarketingBirthdayGift>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(param.getStatus())) {
            queryWrapper.lambda().eq(MarketingBirthdayGift::getStatus, param.getStatus());
        }
        if (ObjectUtil.isNotEmpty(param.getSearchKey())) {
            queryWrapper.lambda().like(MarketingBirthdayGift::getTaskName, param.getSearchKey());
        }
        if (ObjectUtil.isNotEmpty(param.getTaskTimeStart())) {
            queryWrapper.lambda().ge(MarketingBirthdayGift::getCreateTime, param.getTaskTimeStart());
        }
        if (ObjectUtil.isNotEmpty(param.getTaskTimeEnd())) {
            queryWrapper.lambda().le(MarketingBirthdayGift::getCreateTime, param.getTaskTimeEnd());
        }
        if (ObjectUtil.isAllNotEmpty(param.getSortField(), param.getSortOrder())) {
            CommonSortOrderEnum.validate(param.getSortOrder());
            queryWrapper.orderBy(true, param.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(param.getSortField()));
        } else {
            queryWrapper.lambda().orderByDesc(MarketingBirthdayGift::getCreateTime);
        }
        Page<MarketingBirthdayGift> page = this.page(CommonPageRequest.defaultPage(), queryWrapper);
        page.getRecords().forEach(this::fillDisplayFields);
        return page;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(MarketingBirthdayGiftAddParam param) {
        MarketingBirthdayGift entity = buildEntity(param);
        this.save(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(MarketingBirthdayGiftEditParam param) {
        MarketingBirthdayGift entity = this.queryEntity(param.getId());
        MarketingBirthdayGift updated = buildEntity(param);
        updated.setId(entity.getId());
        this.updateById(updated);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<MarketingBirthdayGiftIdParam> paramList) {
        this.removeByIds(CollStreamUtil.toList(paramList, MarketingBirthdayGiftIdParam::getId));
    }

    @Override
    public MarketingBirthdayGift detail(MarketingBirthdayGiftIdParam param) {
        MarketingBirthdayGift entity = this.queryEntity(param.getId());
        fillDisplayFields(entity);
        entity.setCouponIdList(splitIds(entity.getCouponIds()));
        entity.setAudienceScopeIdList(splitIds(entity.getAudienceScopeIds()));
        return entity;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void changeStatus(MarketingBirthdayGiftChangeStatusParam param) {
        MarketingBirthdayGift entity = this.queryEntity(param.getId());
        entity.setStatus(param.getStatus());
        this.updateById(entity);
    }

    @Override
    public MarketingBirthdayGift queryEntity(Long id) {
        MarketingBirthdayGift entity = this.getById(id);
        if (ObjectUtil.isEmpty(entity)) {
            throw new CommonException("生日有礼任务不存在，id值为：{}", id);
        }
        return entity;
    }

    private MarketingBirthdayGift buildEntity(MarketingBirthdayGiftAddParam param) {
        validateParam(param);
        MarketingBirthdayGift entity = BeanUtil.toBean(param, MarketingBirthdayGift.class);
        entity.setCouponIds(joinIds(param.getCouponIdList()));
        entity.setAudienceScopeIds(joinIds(param.getAudienceScopeIdList()));
        if (ObjectUtil.isEmpty(entity.getTaskType())) {
            entity.setTaskType("BIRTHDAY");
        }
        if (ObjectUtil.isEmpty(entity.getValidityType())) {
            entity.setValidityType("PERMANENT");
        }
        if (ObjectUtil.isEmpty(entity.getBirthdayRange())) {
            entity.setBirthdayRange("ON_DAY");
        }
        if (ObjectUtil.isEmpty(entity.getPushTimeType())) {
            entity.setPushTimeType("ALL");
        }
        if (ObjectUtil.isEmpty(entity.getAudienceType())) {
            entity.setAudienceType("ALL");
        }
        if (entity.getPushAdvanceDays() == null) {
            entity.setPushAdvanceDays(0);
        }
        if (ObjectUtil.isEmpty(entity.getGiftCouponEnabled())) {
            entity.setGiftCouponEnabled("NO");
        }
        if (ObjectUtil.isEmpty(entity.getGiftPointsEnabled())) {
            entity.setGiftPointsEnabled("NO");
        }
        if (ObjectUtil.isEmpty(entity.getMultiPointsEnabled())) {
            entity.setMultiPointsEnabled("NO");
        }
        if (ObjectUtil.isEmpty(entity.getGiftBalanceEnabled())) {
            entity.setGiftBalanceEnabled("NO");
        }
        if (ObjectUtil.isEmpty(entity.getFreeShippingEnabled())) {
            entity.setFreeShippingEnabled("NO");
        }
        if (ObjectUtil.isEmpty(entity.getPushChannelMessage())) {
            entity.setPushChannelMessage("NO");
        }
        if (ObjectUtil.isEmpty(entity.getPushChannelPopup())) {
            entity.setPushChannelPopup("NO");
        }
        if (ObjectUtil.isEmpty(entity.getStatus())) {
            entity.setStatus(STATUS_ENABLED);
        }
        if (entity.getSortCode() == null) {
            entity.setSortCode(0);
        }
        if (entity.getGiftPoints() == null) {
            entity.setGiftPoints(0);
        }
        return entity;
    }

    private void validateParam(MarketingBirthdayGiftAddParam param) {
        if (VALIDITY_CUSTOM.equals(param.getValidityType())
                && (param.getValidStartTime() == null || param.getValidEndTime() == null)) {
            throw new CommonException("请填写任务有效期");
        }
        if (PUSH_SPECIFIED.equals(param.getPushTimeType())
                && (StrUtil.isBlank(param.getPushTimeStart()) || StrUtil.isBlank(param.getPushTimeEnd()))) {
            throw new CommonException("请填写推送时段");
        }
        if (AUDIENCE_SPECIFIED.equals(param.getAudienceType()) && ObjectUtil.isEmpty(param.getAudienceScopeIdList())) {
            throw new CommonException("请选择推送人群");
        }
        if (YES.equals(param.getGiftCouponEnabled()) && ObjectUtil.isEmpty(param.getCouponIdList())) {
            throw new CommonException("请选择赠送优惠券");
        }
        if (YES.equals(param.getGiftPointsEnabled()) && (param.getGiftPoints() == null || param.getGiftPoints() <= 0)) {
            throw new CommonException("请填写赠送积分数");
        }
        if (YES.equals(param.getMultiPointsEnabled())
                && (param.getMultiPointsRate() == null || param.getMultiPointsRate().doubleValue() <= 1)) {
            throw new CommonException("多倍积分需大于1");
        }
        if (YES.equals(param.getGiftBalanceEnabled())
                && (param.getGiftBalance() == null || param.getGiftBalance().doubleValue() <= 0)) {
            throw new CommonException("请填写赠送余额");
        }
        if (!YES.equals(param.getGiftCouponEnabled())
                && !YES.equals(param.getGiftPointsEnabled())
                && !YES.equals(param.getMultiPointsEnabled())
                && !YES.equals(param.getGiftBalanceEnabled())
                && !YES.equals(param.getFreeShippingEnabled())) {
            throw new CommonException("请至少选择一种赠送内容");
        }
        if (!YES.equals(param.getPushChannelMessage()) && !YES.equals(param.getPushChannelPopup())) {
            throw new CommonException("请至少选择一种推送渠道");
        }
    }

    private void fillDisplayFields(MarketingBirthdayGift record) {
        record.setGiftContentSummary(buildGiftContentSummary(record));
        record.setPushChannelSummary(buildPushChannelSummary(record));
        record.setValiditySummary(buildValiditySummary(record));
    }

    private String buildGiftContentSummary(MarketingBirthdayGift record) {
        List<String> parts = new ArrayList<>();
        if (YES.equals(record.getGiftCouponEnabled())) {
            parts.add("优惠券");
        }
        if (YES.equals(record.getGiftPointsEnabled())) {
            parts.add("积分" + ObjectUtil.defaultIfNull(record.getGiftPoints(), 0));
        }
        if (YES.equals(record.getMultiPointsEnabled())) {
            parts.add(record.getMultiPointsRate() + "倍积分");
        }
        if (YES.equals(record.getGiftBalanceEnabled())) {
            parts.add("余额" + record.getGiftBalance());
        }
        if (YES.equals(record.getFreeShippingEnabled())) {
            parts.add("全场包邮");
        }
        return String.join("、", parts);
    }

    private String buildPushChannelSummary(MarketingBirthdayGift record) {
        List<String> parts = new ArrayList<>();
        if (YES.equals(record.getPushChannelMessage())) {
            parts.add("消息提醒");
        }
        if (YES.equals(record.getPushChannelPopup())) {
            parts.add("弹框广告");
        }
        return String.join("、", parts);
    }

    private String buildValiditySummary(MarketingBirthdayGift record) {
        if ("PERMANENT".equals(record.getValidityType())) {
            return "永久有效";
        }
        if (record.getValidStartTime() != null && record.getValidEndTime() != null) {
            return DateUtil.formatDateTime(record.getValidStartTime()) + " ~ "
                    + DateUtil.formatDateTime(record.getValidEndTime());
        }
        return "自定义";
    }

    private String joinIds(List<Long> ids) {
        if (ObjectUtil.isEmpty(ids)) {
            return null;
        }
        return ids.stream().filter(Objects::nonNull).map(String::valueOf).distinct().collect(Collectors.joining(","));
    }

    private List<Long> splitIds(String ids) {
        if (StrUtil.isBlank(ids)) {
            return Collections.emptyList();
        }
        return Arrays.stream(ids.split(",")).map(String::trim).filter(StrUtil::isNotBlank).map(Long::valueOf).collect(Collectors.toList());
    }
}
