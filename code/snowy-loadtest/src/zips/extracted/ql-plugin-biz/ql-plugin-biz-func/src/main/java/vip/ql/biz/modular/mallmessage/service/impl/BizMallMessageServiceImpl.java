/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.mallmessage.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.biz.modular.mallmessage.entity.BizMallMessage;
import vip.ql.biz.modular.mallmessage.entity.BizMallMessageRead;
import vip.ql.biz.modular.mallmessage.entity.BizMallMessageTarget;
import vip.ql.biz.modular.mallmessage.mapper.BizMallMessageMapper;
import vip.ql.biz.modular.mallmessage.mapper.BizMallMessageReadMapper;
import vip.ql.biz.modular.mallmessage.mapper.BizMallMessageTargetMapper;
import vip.ql.biz.modular.mallmessage.param.BizMallMessageIdParam;
import vip.ql.biz.modular.mallmessage.param.BizMallMessagePageParam;
import vip.ql.biz.modular.mallmessage.param.BizMallMessageSaveParam;
import vip.ql.biz.modular.mallmessage.result.BizMallMessageStatsResult;
import vip.ql.biz.modular.mallmessage.service.BizMallMessageService;
import vip.ql.biz.modular.mallmessage.support.MallMessageDraft;
import vip.ql.biz.modular.mallmessage.support.MallMessageRules;
import vip.ql.common.enums.CommonSortOrderEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.api.result.MemberProfileSnapshot;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 商城消息Service实现
 */
@Service
public class BizMallMessageServiceImpl extends ServiceImpl<BizMallMessageMapper, BizMallMessage>
        implements BizMallMessageService {

    private static final int STATUS_DRAFT = 10;
    private static final int STATUS_PUBLISHED = 30;
    private static final int STATUS_WITHDRAWN = 50;
    private static final int STATUS_EXPIRED = 60;
    private static final String NOT_DELETE = "NOT_DELETE";
    private static final List<String> AGENT_TAGS = List.of("DISTRICT_AGENT", "CITY_AGENT", "PROVINCE_AGENT");
    private static final Safelist CONTENT_SAFELIST = Safelist.none()
            .addTags("p", "br", "div", "span", "img", "a",
                    "table", "thead", "tbody", "tr", "th", "td",
                    "ul", "ol", "li",
                    "h1", "h2", "h3", "h4", "h5", "h6",
                    "strong", "em", "b", "i", "u",
                    "video", "audio", "iframe", "source")
            .addAttributes("img", "src", "alt", "style")
            .preserveRelativeLinks(true)
            .addAttributes("a", "href", "target")
            .addAttributes("video", "src", "poster", "controls", "width", "height",
                    "preload", "playsinline", "muted")
            .addAttributes("audio", "src", "controls", "preload", "loop")
            .addAttributes("iframe", "src", "width", "height", "frameborder", "allow", "allowfullscreen")
            .addAttributes("source", "src", "type")
            .addProtocols("img", "src", "http", "https")
            .addProtocols("a", "href", "http", "https")
            .addProtocols("video", "src", "http", "https")
            .addProtocols("video", "poster", "http", "https")
            .addProtocols("audio", "src", "http", "https")
            .addProtocols("iframe", "src", "http", "https")
            .addProtocols("source", "src", "http", "https");
    private static final Document.OutputSettings CONTENT_OUTPUT =
            new Document.OutputSettings().prettyPrint(false);

    @Resource
    private BizMallMessageTargetMapper bizMallMessageTargetMapper;
    @Resource
    private BizMallMessageReadMapper bizMallMessageReadMapper;
    @Resource
    private MemberProfileApi memberProfileApi;
    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Override
    public Page<BizMallMessage> page(BizMallMessagePageParam param) {
        QueryWrapper<BizMallMessage> queryWrapper = new QueryWrapper<BizMallMessage>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(param.getStatus())) {
            queryWrapper.lambda().eq(BizMallMessage::getStatus, param.getStatus());
        }
        if (ObjectUtil.isNotEmpty(param.getMessageType())) {
            queryWrapper.lambda().eq(BizMallMessage::getMessageType, param.getMessageType());
        }
        if (ObjectUtil.isNotEmpty(param.getPriority())) {
            queryWrapper.lambda().eq(BizMallMessage::getPriority, param.getPriority());
        }
        if (ObjectUtil.isNotEmpty(param.getTargetType())) {
            queryWrapper.lambda().eq(BizMallMessage::getTargetType, param.getTargetType());
        }
        if (ObjectUtil.isNotEmpty(param.getTitle())) {
            queryWrapper.lambda().like(BizMallMessage::getTitle, param.getTitle());
        }
        if (ObjectUtil.isNotEmpty(param.getStartCreateTime()) && ObjectUtil.isNotEmpty(param.getEndCreateTime())) {
            queryWrapper.lambda().between(BizMallMessage::getCreateTime, param.getStartCreateTime(), param.getEndCreateTime());
        }
        if (ObjectUtil.isAllNotEmpty(param.getSortField(), param.getSortOrder())) {
            CommonSortOrderEnum.validate(param.getSortOrder());
            queryWrapper.orderBy(true, param.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(param.getSortField()));
        } else {
            queryWrapper.lambda().orderByDesc(BizMallMessage::getCreateTime);
        }
        Page<BizMallMessage> page = this.page(CommonPageRequest.defaultPage(), queryWrapper);
        fillReadCount(page.getRecords());
        return page;
    }

    @Override
    public BizMallMessageStatsResult stats() {
        BizMallMessageStatsResult result = new BizMallMessageStatsResult();
        result.setAll(this.count());
        result.setDraft(countByStatus(STATUS_DRAFT));
        result.setPublished(countByStatus(STATUS_PUBLISHED));
        result.setWithdrawn(countByStatus(STATUS_WITHDRAWN));
        return result;
    }

    @Override
    public BizMallMessage detail(BizMallMessageIdParam param) {
        BizMallMessage message = queryEntity(param.getId());
        message.setContent(sanitizeContent(message.getContent()));
        message.setTargetIds(listTargetValues(message.getId()));
        return message;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void draft(BizMallMessageSaveParam param) {
        BizMallMessage existing = loadEditable(param.getId());
        MallMessageDraft draft = normalizeAndValidate(param);
        BizMallMessage message = existing == null ? new BizMallMessage() : existing;
        applyDraft(message, draft, param);
        message.setStatus(STATUS_DRAFT);
        if (!"SCHEDULED".equals(draft.getSendMode())) {
            message.setSendTime(null);
        }
        saveMessage(message);
        replaceTargets(message, draft.getTargetIds());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void publish(BizMallMessageSaveParam param) {
        BizMallMessage existing = param.getId() == null ? null : queryEntity(param.getId());
        if (existing != null && !MallMessageRules.canPublish(existing.getStatus() == null ? 0 : existing.getStatus())) {
            throw new CommonException("当前状态不能发布");
        }
        MallMessageDraft draft = normalizeAndValidate(param);
        BizMallMessage message = existing == null ? new BizMallMessage() : existing;
        applyDraft(message, draft, param);
        message.setStatus(STATUS_PUBLISHED);
        if ("SCHEDULED".equals(draft.getSendMode())) {
            message.setSendTime(draft.getSendTime());
        } else {
            message.setSendTime(new Date());
        }
        message.setReceiverCount(countReceivers(message.getTargetType(), draft.getTargetIds()));
        saveMessage(message);
        replaceTargets(message, draft.getTargetIds());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public int expireDue(Date now) {
        Date at = ObjectUtil.defaultIfNull(now, new Date());
        List<BizMallMessage> due = this.list(new LambdaQueryWrapper<BizMallMessage>()
                .eq(BizMallMessage::getStatus, STATUS_PUBLISHED)
                .isNotNull(BizMallMessage::getExpireTime)
                .le(BizMallMessage::getExpireTime, at));
        if (due.isEmpty()) {
            return 0;
        }
        int updated = 0;
        for (BizMallMessage message : due) {
            message.setStatus(STATUS_EXPIRED);
            if (this.updateById(message)) {
                updated++;
            }
        }
        return updated;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void withdraw(BizMallMessageIdParam param) {
        BizMallMessage message = queryEntity(param.getId());
        int status = message.getStatus() == null ? 0 : message.getStatus();
        if (!MallMessageRules.canWithdraw(status)) {
            throw new CommonException("当前状态不能撤回");
        }
        message.setStatus(STATUS_WITHDRAWN);
        this.updateById(message);
    }

    private BizMallMessage loadEditable(Long id) {
        if (id == null) {
            return null;
        }
        BizMallMessage existing = queryEntity(id);
        int status = existing.getStatus() == null ? 0 : existing.getStatus();
        if (status == STATUS_PUBLISHED) {
            throw new CommonException("已发布的消息不能编辑");
        }
        if (!MallMessageRules.canEdit(status)) {
            throw new CommonException("当前状态不能编辑");
        }
        return existing;
    }

    private MallMessageDraft normalizeAndValidate(BizMallMessageSaveParam param) {
        MallMessageDraft draft = new MallMessageDraft();
        draft.setTitle(param.getTitle());
        draft.setSummary(param.getSummary());
        draft.setContent(param.getContent());
        draft.setMessageType(param.getMessageType());
        draft.setPriority(param.getPriority());
        draft.setJumpType(param.getJumpType());
        draft.setJumpUrl(param.getJumpUrl());
        draft.setSendMode(param.getSendMode());
        draft.setSendTime(param.getSendTime());
        draft.setExpireTime(param.getExpireTime());
        draft.setPopupExpireTime(param.getPopupExpireTime());
        draft.setTargetType(param.getTargetType());
        draft.setTargetIds(param.getTargetIds());
        MallMessageRules.normalize(draft);
        draft.setContent(sanitizeContent(draft.getContent()));
        MallMessageRules.validate(draft);
        return draft;
    }

    private void applyDraft(BizMallMessage message, MallMessageDraft draft, BizMallMessageSaveParam param) {
        BeanUtil.copyProperties(draft, message, "targetIds");
        int priority = draft.getPriority() == null ? 1 : draft.getPriority();
        int displayType = param.getHomePushDisplayType() == null ? 0 : param.getHomePushDisplayType();
        int mode = param.getHomePushMode() == null ? 0 : param.getHomePushMode();
        message.setDocParam(MallMessageRules.homePushJson(priority, displayType, mode));
    }

    private void saveMessage(BizMallMessage message) {
        if (message.getId() == null) {
            message.setId(IdWorker.getId());
            this.save(message);
        } else {
            this.updateById(message);
            this.update(new LambdaUpdateWrapper<BizMallMessage>()
                    .eq(BizMallMessage::getId, message.getId())
                    .set(BizMallMessage::getSendTime, message.getSendTime())
                    .set(BizMallMessage::getExpireTime, message.getExpireTime())
                    .set(BizMallMessage::getPopupExpireTime, message.getPopupExpireTime())
                    .set(BizMallMessage::getDocParam, message.getDocParam()));
        }
    }

    private static String sanitizeContent(String html) {
        if (html == null || StrUtil.isBlank(html)) {
            return html;
        }
        return Jsoup.clean(html, "", CONTENT_SAFELIST, CONTENT_OUTPUT);
    }

    private void replaceTargets(BizMallMessage message, List<String> targetIds) {
        bizMallMessageTargetMapper.physicalDeleteByMessageId(message.getId());
        int targetType = message.getTargetType() == null ? 0 : message.getTargetType();
        if (targetType != 10 && targetType != 60) {
            return;
        }
        if (targetIds == null || targetIds.isEmpty()) {
            return;
        }
        Set<String> values = new LinkedHashSet<>();
        for (String value : targetIds) {
            if (StrUtil.isNotBlank(value)) {
                values.add(value.trim());
            }
        }
        for (String value : values) {
            BizMallMessageTarget row = new BizMallMessageTarget();
            row.setId(IdWorker.getId());
            row.setTenantId(message.getTenantId());
            row.setMessageId(message.getId());
            row.setTargetValue(value);
            bizMallMessageTargetMapper.insert(row);
        }
    }

    private int countReceivers(Integer targetType, List<String> targetIds) {
        int type = targetType == null ? 0 : targetType;
        if (type == 0) {
            Long total = memberClientUserMapper.selectCount(new LambdaQueryWrapper<MemberClientUser>()
                    .eq(MemberClientUser::getDeleteFlag, NOT_DELETE));
            return total == null ? 0 : total.intValue();
        }
        if (type == 10) {
            Set<Long> userIds = new LinkedHashSet<>();
            if (targetIds != null) {
                for (String role : targetIds) {
                    List<Long> part = memberProfileApi.listUserIdsByBeneficiaryCode(role);
                    if (part != null) {
                        userIds.addAll(part);
                    }
                }
            }
            return userIds.size();
        }
        if (type == 20) {
            Set<Long> userIds = new LinkedHashSet<>();
            for (String tag : AGENT_TAGS) {
                List<MemberProfileSnapshot> snapshots = memberProfileApi.listSnapshotsByIdentityTag(tag);
                if (snapshots == null) {
                    continue;
                }
                for (MemberProfileSnapshot snapshot : snapshots) {
                    if (snapshot.getUserId() != null) {
                        userIds.add(snapshot.getUserId());
                    }
                }
            }
            return userIds.size();
        }
        if (type == 60) {
            if (targetIds == null) {
                return 0;
            }
            return (int) targetIds.stream().filter(StrUtil::isNotBlank).map(String::trim).distinct().count();
        }
        return 0;
    }

    private void fillReadCount(List<BizMallMessage> records) {
        if (records == null || records.isEmpty()) {
            return;
        }
        List<Long> ids = new ArrayList<>();
        for (BizMallMessage record : records) {
            ids.add(record.getId());
            record.setReadCount(0);
        }
        List<BizMallMessageRead> reads = bizMallMessageReadMapper.selectList(new LambdaQueryWrapper<BizMallMessageRead>()
                .in(BizMallMessageRead::getMessageId, ids));
        Map<Long, Long> counted = reads.stream()
                .collect(Collectors.groupingBy(BizMallMessageRead::getMessageId, Collectors.counting()));
        for (BizMallMessage record : records) {
            Long count = counted.get(record.getId());
            record.setReadCount(count == null ? 0 : count.intValue());
        }
    }

    private List<String> listTargetValues(Long messageId) {
        List<BizMallMessageTarget> rows = bizMallMessageTargetMapper.selectList(new LambdaQueryWrapper<BizMallMessageTarget>()
                .eq(BizMallMessageTarget::getMessageId, messageId)
                .orderByAsc(BizMallMessageTarget::getId));
        List<String> values = new ArrayList<>();
        for (BizMallMessageTarget row : rows) {
            values.add(row.getTargetValue());
        }
        return values;
    }

    private long countByStatus(int status) {
        return this.count(new LambdaQueryWrapper<BizMallMessage>().eq(BizMallMessage::getStatus, status));
    }

    private BizMallMessage queryEntity(Long id) {
        BizMallMessage message = this.getById(id);
        if (ObjectUtil.isEmpty(message)) {
            throw new CommonException("商城消息不存在，id值为：{}", id);
        }
        return message;
    }
}
