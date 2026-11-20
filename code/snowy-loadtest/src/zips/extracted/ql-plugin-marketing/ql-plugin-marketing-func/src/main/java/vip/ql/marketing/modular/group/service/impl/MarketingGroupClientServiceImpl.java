/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.group.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.marketing.modular.group.entity.MarketingGroupActivity;
import vip.ql.marketing.modular.group.entity.MarketingGroupParticipant;
import vip.ql.marketing.modular.group.entity.MarketingGroupRecord;
import vip.ql.marketing.modular.group.mapper.MarketingGroupParticipantMapper;
import vip.ql.marketing.modular.group.mapper.MarketingGroupRecordMapper;
import vip.ql.marketing.modular.group.param.MarketingGroupActivityIdParam;
import vip.ql.marketing.modular.group.result.MarketingGroupActivityClientResult;
import vip.ql.marketing.modular.group.service.MarketingGroupActivityService;
import vip.ql.marketing.modular.group.service.MarketingGroupClientService;
import vip.ql.marketing.modular.group.result.MarketingGroupParticipantClientResult;
import vip.ql.marketing.modular.group.result.MarketingGroupRecordClientResult;

import java.util.Date;
import java.util.List;

/**
 * 营销拼团C 端服务实现
 *
 * @author lyq
 */
@Service
public class MarketingGroupClientServiceImpl implements MarketingGroupClientService {

    private static final String LISTING_ON = "ON";
    private static final String STATUS_GROUPING = "GROUPING";

    @Resource
    private MarketingGroupActivityService marketingGroupActivityService;

    @Resource
    private MarketingGroupRecordMapper marketingGroupRecordMapper;

    @Resource
    private MarketingGroupParticipantMapper marketingGroupParticipantMapper;

    /**
     * C 端进行中的拼团活动：起止时间包住现在，状态统一标 IN_PROGRESS。
     */
    @Override
    public Page<MarketingGroupActivityClientResult> activityPage() {
        Date now = new Date();
        List<MarketingGroupActivity> list = marketingGroupActivityService.list(new LambdaQueryWrapper<MarketingGroupActivity>()
                .eq(MarketingGroupActivity::getListingStatus, LISTING_ON)
                .le(MarketingGroupActivity::getActivityStartTime, now)
                .ge(MarketingGroupActivity::getActivityEndTime, now)
                .orderByAsc(MarketingGroupActivity::getSortCode)
                .orderByDesc(MarketingGroupActivity::getCreateTime));
        list.forEach(a -> a.setActivityStatus("IN_PROGRESS"));
        Page<MarketingGroupActivityClientResult> page = new Page<>(1, list.size(), list.size());
        page.setRecords(list.stream().map(MarketingGroupActivityClientResult::from).toList());
        return page;
    }

    @Override
    public MarketingGroupActivityClientResult activityDetail(Long activityId) {
        MarketingGroupActivityIdParam idParam = new MarketingGroupActivityIdParam();
        idParam.setId(activityId);
        MarketingGroupActivity activity = marketingGroupActivityService.detail(idParam);
        validatePublishedActivity(activity);
        activity.setActivityStatus("IN_PROGRESS");
        return MarketingGroupActivityClientResult.from(activity);
    }

    @Override
    public Page<MarketingGroupRecordClientResult> openRecordPage(Long activityId) {
        validatePublishedActivity(marketingGroupActivityService.queryEntity(activityId));
        Date now = new Date();
        Page<MarketingGroupRecord> page = marketingGroupRecordMapper.selectPage(CommonPageRequest.defaultPage(),
                new LambdaQueryWrapper<MarketingGroupRecord>()
                        .eq(MarketingGroupRecord::getActivityId, activityId)
                        .eq(MarketingGroupRecord::getStatus, STATUS_GROUPING)
                        .le(MarketingGroupRecord::getStartTime, now)
                        .gt(MarketingGroupRecord::getEndTime, now)
                        .orderByDesc(MarketingGroupRecord::getStartTime));
        Page<MarketingGroupRecordClientResult> resultPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        resultPage.setRecords(page.getRecords().stream().map(record -> toClientResult(record, false)).toList());
        return resultPage;
    }

    @Override
    public MarketingGroupRecordClientResult recordDetail(Long recordId) {
        MarketingGroupRecord record = marketingGroupRecordMapper.selectById(recordId);
        Date now = new Date();
        if (ObjectUtil.isEmpty(record)
                || !STATUS_GROUPING.equals(record.getStatus())
                || record.getStartTime() == null
                || record.getStartTime().after(now)
                || record.getEndTime() == null
                || !record.getEndTime().after(now)) {
            throw new CommonException("拼团记录不存在，id值为：{}", recordId);
        }
        validatePublishedActivity(marketingGroupActivityService.queryEntity(record.getActivityId()));
        List<MarketingGroupParticipant> participants = marketingGroupParticipantMapper.selectList(
                new LambdaQueryWrapper<MarketingGroupParticipant>()
                .eq(MarketingGroupParticipant::getRecordId, recordId)
                .orderByAsc(MarketingGroupParticipant::getCreateTime));
        MarketingGroupRecordClientResult result = toClientResult(record, true);
        result.setParticipantList(participants.stream().map(this::toClientResult).toList());
        return result;
    }

    private void validatePublishedActivity(MarketingGroupActivity activity) {
        if (ObjectUtil.isEmpty(activity)) {
            throw new CommonException("拼团活动不存在");
        }
        if (!LISTING_ON.equals(activity.getListingStatus())) {
            throw new CommonException("拼团活动未上架");
        }
        Date now = new Date();
        if (activity.getActivityStartTime() == null || now.before(activity.getActivityStartTime())) {
            throw new CommonException("拼团活动未开始");
        }
        if (activity.getActivityEndTime() == null || !now.before(activity.getActivityEndTime())) {
            throw new CommonException("拼团活动已结束");
        }
    }

    private MarketingGroupRecordClientResult toClientResult(MarketingGroupRecord record, boolean includeParticipants) {
        MarketingGroupRecordClientResult result = new MarketingGroupRecordClientResult();
        result.setId(record.getId());
        result.setActivityId(record.getActivityId());
        result.setLeaderUserName(maskDisplayName(record.getLeaderUserName()));
        result.setLeaderUserAvatar(record.getLeaderUserAvatar());
        result.setGroupSize(record.getGroupSize());
        result.setCurrentSize(record.getCurrentSize());
        result.setStartTime(record.getStartTime());
        result.setEndTime(record.getEndTime());
        result.setStatus(record.getStatus());
        if (includeParticipants && record.getParticipantList() != null) {
            result.setParticipantList(record.getParticipantList().stream().map(this::toClientResult).toList());
        }
        return result;
    }

    private MarketingGroupParticipantClientResult toClientResult(MarketingGroupParticipant participant) {
        MarketingGroupParticipantClientResult result = new MarketingGroupParticipantClientResult();
        result.setUserName(maskDisplayName(participant.getUserName()));
        result.setUserAvatar(participant.getUserAvatar());
        result.setIsLeader(participant.getIsLeader());
        return result;
    }

    private String maskDisplayName(String value) {
        if (StrUtil.isBlank(value)) {
            return "团友";
        }
        String normalized = value.trim();
        int firstCodePoint = normalized.codePointAt(0);
        return new String(Character.toChars(firstCodePoint)) + "**";
    }

}
