/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.mallmessage.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.biz.modular.mallmessage.entity.BizMallMessage;
import vip.ql.biz.modular.mallmessage.entity.BizMallMessageRead;
import vip.ql.biz.modular.mallmessage.entity.BizMallMessageTarget;
import vip.ql.biz.modular.mallmessage.mapper.BizMallMessageMapper;
import vip.ql.biz.modular.mallmessage.mapper.BizMallMessageReadMapper;
import vip.ql.biz.modular.mallmessage.mapper.BizMallMessageTargetMapper;
import vip.ql.biz.modular.mallmessage.param.BizMallMessageClientPageParam;
import vip.ql.biz.modular.mallmessage.param.BizMallMessageIdParam;
import vip.ql.biz.modular.mallmessage.service.BizMallMessageClientService;
import vip.ql.biz.modular.mallmessage.support.MallMessageRules;
import vip.ql.biz.modular.mallmessage.support.MallMessageSnapshot;
import vip.ql.biz.modular.mallmessage.support.MallMessageViewer;
import vip.ql.common.exception.CommonException;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.api.result.MemberProfileSnapshot;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * C端商城消息
 */
@Service
public class BizMallMessageClientServiceImpl implements BizMallMessageClientService {

    static final int STATUS_PUBLISHED = 30;

    @Resource
    private BizMallMessageMapper bizMallMessageMapper;
    @Resource
    private BizMallMessageTargetMapper bizMallMessageTargetMapper;
    @Resource
    private BizMallMessageReadMapper bizMallMessageReadMapper;
    @Resource
    private MemberProfileApi memberProfileApi;

    @Override
    public Page<BizMallMessage> page(Long userId, BizMallMessageClientPageParam param) {
        BizMallMessageClientPageParam query = param == null ? new BizMallMessageClientPageParam() : param;
        List<BizMallMessage> visible = listVisible(userId, query.getMessageType(), new Date());
        Page<BizMallMessage> result = paginate(visible, query.getCurrent(), query.getSize());
        clearTargetIds(result.getRecords());
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public BizMallMessage detail(Long userId, BizMallMessageIdParam param) {
        BizMallMessage message = bizMallMessageMapper.selectById(param.getId());
        if (message == null || !matches(message, viewer(userId), new Date())) {
            throw new CommonException("消息不存在");
        }
        markRead(message, userId);
        message.setRead(Boolean.TRUE);
        clearTargetIds(message);
        return message;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void readAll(Long userId, BizMallMessageClientPageParam param) {
        String messageType = param == null ? null : param.getMessageType();
        for (BizMallMessage message : listVisible(userId, messageType, new Date())) {
            markRead(message, userId);
        }
    }

    @Override
    public List<BizMallMessage> homePush(Long userId) {
        Date now = new Date();
        List<BizMallMessage> messages = listVisible(userId, null, now).stream()
                .filter(item -> item.getPriority() != null && item.getPriority() >= 2)
                .filter(item -> StrUtil.isNotBlank(item.getDocParam()))
                .filter(item -> item.getPopupExpireTime() == null || item.getPopupExpireTime().after(now))
                .toList();
        clearTargetIds(messages);
        return messages;
    }

    List<BizMallMessage> listVisible(Long userId, String messageType, Date now) {
        LambdaQueryWrapper<BizMallMessage> query = new LambdaQueryWrapper<BizMallMessage>()
                .eq(BizMallMessage::getStatus, STATUS_PUBLISHED);
        if (StrUtil.isNotBlank(messageType)) {
            query.eq(BizMallMessage::getMessageType, messageType);
        }
        List<BizMallMessage> candidates = bizMallMessageMapper.selectList(query);
        if (candidates == null || candidates.isEmpty()) {
            return List.of();
        }
        fillTargets(candidates);
        MallMessageViewer viewer = viewer(userId);
        List<BizMallMessage> visible = new ArrayList<>();
        for (BizMallMessage message : candidates) {
            if (matches(message, viewer, now)) {
                visible.add(message);
            }
        }
        visible.sort(Comparator.comparing(BizMallMessage::getSendTime, Comparator.nullsFirst(Date::compareTo)).reversed());
        fillReadFlags(visible, userId);
        return visible;
    }

    private boolean matches(BizMallMessage message, MallMessageViewer viewer, Date now) {
        if (needsTargets(message) && message.getTargetIds() == null) {
            fillTargets(List.of(message));
        }
        return MallMessageRules.visible(snapshot(message), viewer, now);
    }

    private void markRead(BizMallMessage message, Long userId) {
        Long existed = bizMallMessageReadMapper.selectCount(new LambdaQueryWrapper<BizMallMessageRead>()
                .eq(BizMallMessageRead::getMessageId, message.getId())
                .eq(BizMallMessageRead::getUserId, userId));
        if (existed != null && existed > 0) {
            refreshReadCount(message);
            return;
        }
        BizMallMessageRead row = new BizMallMessageRead();
        row.setId(IdWorker.getId());
        row.setTenantId(message.getTenantId());
        row.setMessageId(message.getId());
        row.setUserId(userId);
        row.setReadTime(new Date());
        bizMallMessageReadMapper.insert(row);
        refreshReadCount(message);
    }

    private void refreshReadCount(BizMallMessage message) {
        Long count = bizMallMessageReadMapper.selectCount(new LambdaQueryWrapper<BizMallMessageRead>()
                .eq(BizMallMessageRead::getMessageId, message.getId()));
        message.setReadCount(count == null ? 0 : count.intValue());
    }

    private void fillTargets(List<BizMallMessage> messages) {
        List<Long> ids = new ArrayList<>();
        for (BizMallMessage message : messages) {
            if (needsTargets(message)) {
                ids.add(message.getId());
            } else if (message.getTargetIds() == null) {
                message.setTargetIds(List.of());
            }
        }
        Map<Long, List<String>> grouped = new HashMap<>();
        if (!ids.isEmpty()) {
            List<BizMallMessageTarget> rows = bizMallMessageTargetMapper.selectList(new LambdaQueryWrapper<BizMallMessageTarget>()
                    .in(BizMallMessageTarget::getMessageId, ids)
                    .orderByAsc(BizMallMessageTarget::getId));
            if (rows != null) {
                for (BizMallMessageTarget row : rows) {
                    grouped.computeIfAbsent(row.getMessageId(), key -> new ArrayList<>()).add(row.getTargetValue());
                }
            }
        }
        for (BizMallMessage message : messages) {
            if (needsTargets(message)) {
                message.setTargetIds(grouped.getOrDefault(message.getId(), List.of()));
            }
        }
    }

    private void fillReadFlags(List<BizMallMessage> messages, Long userId) {
        if (messages.isEmpty()) {
            return;
        }
        List<Long> ids = new ArrayList<>();
        for (BizMallMessage message : messages) {
            ids.add(message.getId());
            message.setRead(Boolean.FALSE);
        }
        List<BizMallMessageRead> reads = bizMallMessageReadMapper.selectList(new LambdaQueryWrapper<BizMallMessageRead>()
                .eq(BizMallMessageRead::getUserId, userId)
                .in(BizMallMessageRead::getMessageId, ids));
        Set<Long> readIds = new HashSet<>();
        if (reads != null) {
            for (BizMallMessageRead read : reads) {
                readIds.add(read.getMessageId());
            }
        }
        for (BizMallMessage message : messages) {
            message.setRead(readIds.contains(message.getId()));
        }
    }

    private MallMessageViewer viewer(Long userId) {
        MallMessageViewer viewer = new MallMessageViewer();
        viewer.setUserId(userId);
        MemberProfileSnapshot snapshot = memberProfileApi.getSnapshot(userId);
        Set<String> roleCodes = new LinkedHashSet<>();
        if (snapshot != null) {
            viewer.setBenefitLevel(snapshot.getBenefitLevel());
            viewer.setIdentityTag(snapshot.getIdentityTag());
            roleCodes.addAll(MallMessageRules.collectRoleCodes(snapshot.getRoleCodesJson(), snapshot.getSpecialIdentity()));
        }
        if (memberProfileApi.isDeliveryStationUser(userId)) {
            roleCodes.add("deliveryStation");
        }
        viewer.setRoleCodes(roleCodes);
        return viewer;
    }

    private static boolean needsTargets(BizMallMessage message) {
        int targetType = message.getTargetType() == null ? 0 : message.getTargetType();
        return targetType == 10 || targetType == 60;
    }

    private static MallMessageSnapshot snapshot(BizMallMessage message) {
        MallMessageSnapshot snapshot = new MallMessageSnapshot();
        snapshot.setStatus(message.getStatus() == null ? 0 : message.getStatus());
        snapshot.setSendTime(message.getSendTime());
        snapshot.setExpireTime(message.getExpireTime());
        snapshot.setTargetType(message.getTargetType() == null ? 0 : message.getTargetType());
        snapshot.setTargetIds(message.getTargetIds());
        return snapshot;
    }

    private static void clearTargetIds(BizMallMessage message) {
        if (message != null) {
            message.setTargetIds(null);
        }
    }

    private static void clearTargetIds(List<BizMallMessage> messages) {
        if (messages != null) {
            for (BizMallMessage message : messages) {
                clearTargetIds(message);
            }
        }
    }

    private static Page<BizMallMessage> paginate(List<BizMallMessage> records, Integer current, Integer size) {
        int pageNo = current == null || current < 1 ? 1 : current;
        int pageSize = size == null || size < 1 ? 20 : Math.min(size, 100);
        int from = (pageNo - 1) * pageSize;
        List<BizMallMessage> slice = from >= records.size()
                ? List.of()
                : new ArrayList<>(records.subList(from, Math.min(from + pageSize, records.size())));
        Page<BizMallMessage> page = new Page<>(pageNo, pageSize, records.size());
        page.setRecords(slice);
        return page;
    }
}
