/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.points.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.util.CommonDownloadUtil;
import vip.ql.common.util.CommonResponseUtil;
import vip.ql.member.modular.log.param.MemberLogCursorParam;
import vip.ql.member.modular.log.result.MemberLogCursorResult;
import vip.ql.member.modular.log.support.MemberLogArchiveSupport;
import vip.ql.member.modular.log.support.MemberMonthLogStore;
import vip.ql.member.modular.log.td.TdengineAssetMirror;
import vip.ql.member.modular.log.td.TdengineAssetReader;
import vip.ql.member.modular.points.entity.MemberPointsLog;
import vip.ql.member.modular.points.mapper.MemberPointsLogMapper;
import vip.ql.member.modular.points.param.MemberPointsLogExportRow;
import vip.ql.member.modular.points.param.MemberPointsLogPageParam;
import vip.ql.member.modular.points.service.MemberPointsLogService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.support.MemberUserIdResolveSupport;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 会员积分流水服务实现
 *
 * @author lyq
 */
@Slf4j
@Service
public class MemberPointsLogServiceImpl extends ServiceImpl<MemberPointsLogMapper, MemberPointsLog>
        implements MemberPointsLogService {

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private MemberLogArchiveSupport memberLogArchiveSupport;

    @Resource
    private MemberMonthLogStore memberMonthLogStore;

    @Resource
    private TdengineAssetMirror tdengineAssetMirror;

    @Resource
    private TdengineAssetReader tdengineAssetReader;

    @Resource
    private MemberUserIdResolveSupport memberUserIdResolveSupport;

    @Override
    public Page<MemberPointsLog> page(MemberPointsLogPageParam pageParam) {
        return queryPage(pageParam, null, true);
    }

    @Override
    public void export(MemberPointsLogPageParam pageParam, HttpServletResponse response) throws IOException {
        QueryWrapper<MemberPointsLog> queryWrapper = new QueryWrapper<MemberPointsLog>().checkSqlInjection();
        Long userId = ObjectUtil.isEmpty(pageParam.getUserId()) ? null
                : memberUserIdResolveSupport.resolveForFilter(pageParam.getUserId());
        if (ObjectUtil.isNotEmpty(userId)) {
            queryWrapper.lambda().eq(MemberPointsLog::getUserId, userId);
        }
        if (ObjectUtil.isNotEmpty(pageParam.getScene())) {
            queryWrapper.lambda().eq(MemberPointsLog::getScene, pageParam.getScene());
        }
        // 管理端未指定用户且未传时间时默认近 30 天，与列表口径一致；导出仅走热表
        if (ObjectUtil.isEmpty(userId)
                && ObjectUtil.isAllEmpty(pageParam.getStartTime(), pageParam.getEndTime())) {
            Date now = new Date();
            pageParam.setStartTime(DateUtil.formatDateTime(DateUtil.offsetDay(now, -30)));
            pageParam.setEndTime(DateUtil.formatDateTime(now));
        }
        if (ObjectUtil.isNotEmpty(pageParam.getStartTime())) {
            queryWrapper.lambda().ge(MemberPointsLog::getCreateTime, DateUtil.parse(pageParam.getStartTime()));
        }
        if (ObjectUtil.isNotEmpty(pageParam.getEndTime())) {
            queryWrapper.lambda().le(MemberPointsLog::getCreateTime, DateUtil.parse(pageParam.getEndTime()));
        }
        queryWrapper.lambda().orderByDesc(MemberPointsLog::getCreateTime).orderByDesc(MemberPointsLog::getId);
        queryWrapper.last("LIMIT 5000");
        List<MemberPointsLog> list = this.list(queryWrapper);
        if (ObjectUtil.isEmpty(list)) {
            throw new CommonException("没有可导出的数据");
        }
        fillUserInfo(list);
        List<MemberPointsLogExportRow> rows = list.stream().map(pointsLog -> {
            MemberPointsLogExportRow row = new MemberPointsLogExportRow();
            row.setId(pointsLog.getId());
            row.setCreateTime(pointsLog.getCreateTime());
            row.setCid(pointsLog.getCid());
            row.setUserId(pointsLog.getUserId());
            row.setAccount(pointsLog.getAccount());
            row.setUserName(pointsLog.getUserName());
            row.setSceneLabel(pointsSceneLabel(pointsLog));
            row.setDescription(pointsLog.getDescription());
            row.setPointsChange(pointsLog.getPointsChange());
            row.setAfterPoints(pointsLog.getAfterPoints());
            row.setOrderId(pointsLog.getOrderId());
            row.setOrderNo(pointsLog.getOrderNo());
            row.setBizId(pointsLog.getBizId());
            row.setPayMethod(pointsLog.getPayMethod());
            row.setRemark(pointsLog.getRemark());
            return row;
        }).collect(Collectors.toList());
        File tempFile = null;
        try {
            String fileName = "积分流水_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
            tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
            EasyExcel.write(tempFile.getPath(), MemberPointsLogExportRow.class).sheet("积分流水").doWrite(rows);
            CommonDownloadUtil.download(tempFile, response);
        } catch (Exception e) {
            log.error(">>> 积分流水导出失败：", e);
            CommonResponseUtil.renderError(response, "积分流水导出失败");
        } finally {
            FileUtil.del(tempFile);
        }
    }

    @Override
    public Page<MemberPointsLog> clientPage(Long userId, MemberPointsLogPageParam pageParam) {
        return queryPage(pageParam, userId, false);
    }

    /**
     * 跨热表+归档表游标读：去重 id，多取一条判断是否还有下一页。
     */
    @Override
    public MemberLogCursorResult<MemberPointsLog> clientCursor(Long userId, MemberLogCursorParam cursorParam) {
        int size = cursorParam.getSize() == null ? 20 : Math.max(1, Math.min(cursorParam.getSize(), 50));
        MemberLogArchiveSupport.Cursor cursor = memberLogArchiveSupport.decodeCursor(cursorParam.getCursor());
        List<String> tables = memberLogArchiveSupport.readableTables("member_points_log", cursor.createTime());
        List<MemberPointsLog> records = new ArrayList<>(size);
        Set<Long> seenIds = new HashSet<>();
        boolean hasMore = false;
        for (int tableIndex = 0; tableIndex < tables.size() && records.size() < size; tableIndex++) {
            int remaining = size - records.size();
            List<MemberPointsLog> rows = getBaseMapper().selectCursorFromTable(
                    tables.get(tableIndex), userId, cursorParam.getScene(),
                    cursor.createTime(), cursor.id(), remaining + 1);
            for (MemberPointsLog row : rows) {
                if (!seenIds.add(row.getId())) {
                    continue;
                }
                if (records.size() == size) {
                    hasMore = true;
                    break;
                }
                records.add(row);
            }
            if (rows.size() > remaining || (records.size() == size && tableIndex < tables.size() - 1)) {
                hasMore = true;
            }
        }
        MemberPointsLog last = records.isEmpty() ? null : records.get(records.size() - 1);
        String nextCursor = last == null ? null
                : memberLogArchiveSupport.encodeCursor(last.getCreateTime(), last.getId() == null ? null : String.valueOf(last.getId()));
        return new MemberLogCursorResult<>(records, nextCursor, hasMore);
    }

    @Override
    public void appendLog(Long userId, String tenantId, String scene, Integer pointsChange, Integer afterPoints,
                          String description, String remark, Long orderId, String orderNo) {
        appendLog(userId, tenantId, scene, pointsChange, afterPoints, description, remark, orderId, orderNo, null);
    }

    @Override
    public void appendLog(Long userId, String tenantId, String scene, Integer pointsChange, Integer afterPoints,
                          String description, String remark, Long orderId, String orderNo, String bizId) {
        appendLog(userId, tenantId, scene, pointsChange, afterPoints, description, remark, orderId, orderNo, bizId,
                null);
    }

    @Override
    public void appendLog(Long userId, String tenantId, String scene, Integer pointsChange, Integer afterPoints,
                          String description, String remark, Long orderId, String orderNo, String bizId,
                          String payMethod) {
        MemberPointsLog log = new MemberPointsLog();
        log.setUserId(userId);
        log.setTenantId(tenantId);
        log.setScene(scene);
        log.setPointsChange(pointsChange);
        log.setAfterPoints(afterPoints);
        log.setDescription(description);
        log.setRemark(remark);
        log.setOrderId(orderId);
        log.setOrderNo(orderNo);
        log.setBizId(bizId);
        log.setPayMethod(payMethod);
        memberMonthLogStore.insertPoints(log);
        tdengineAssetMirror.mirrorPoints(log);
    }

    /** scene+bizId 已有流水则视为已处理，调用方应幂等跳过。 */
    @Override
    public boolean existsBySceneAndBizId(String scene, String bizId) {
        if (StrUtil.hasBlank(scene, bizId)) {
            return false;
        }
        return memberMonthLogStore.exists("member_points_log", new Date(),
                "scene = ? AND biz_id = ? AND delete_flag = 'NOT_DELETE'", scene, bizId);
    }

    private Page<MemberPointsLog> queryPage(MemberPointsLogPageParam pageParam, Long fixedUserId,
                                            boolean adminDefaultTimeWindow) {
        QueryWrapper<MemberPointsLog> queryWrapper = new QueryWrapper<MemberPointsLog>().checkSqlInjection();
        Long userId = ObjectUtil.isNotEmpty(fixedUserId) ? fixedUserId
                : (ObjectUtil.isEmpty(pageParam.getUserId()) ? null
                : memberUserIdResolveSupport.resolveForFilter(pageParam.getUserId()));
        if (ObjectUtil.isNotEmpty(userId) && tdengineAssetReader.available()) {
            Page<MemberPointsLog> requestPage = CommonPageRequest.defaultPage();
            Page<MemberPointsLog> tdPage = tdengineAssetReader.pagePoints(userId, pageParam.getScene(),
                    pageParam.getStartTime(), pageParam.getEndTime(), requestPage.getCurrent(), requestPage.getSize());
            if (tdPage != null) {
                fillUserInfo(tdPage.getRecords());
                return tdPage;
            }
        }
        if (ObjectUtil.isNotEmpty(userId)) {
            queryWrapper.lambda().eq(MemberPointsLog::getUserId, userId);
        }
        if (ObjectUtil.isNotEmpty(pageParam.getScene())) {
            queryWrapper.lambda().eq(MemberPointsLog::getScene, pageParam.getScene());
        }
        if (adminDefaultTimeWindow && ObjectUtil.isEmpty(userId)
                && ObjectUtil.isAllEmpty(pageParam.getStartTime(), pageParam.getEndTime())) {
            Date now = new Date();
            pageParam.setStartTime(DateUtil.formatDateTime(DateUtil.offsetDay(now, -30)));
            pageParam.setEndTime(DateUtil.formatDateTime(now));
        }
        if (ObjectUtil.isNotEmpty(pageParam.getStartTime())) {
            queryWrapper.lambda().ge(MemberPointsLog::getCreateTime, DateUtil.parse(pageParam.getStartTime()));
        }
        if (ObjectUtil.isNotEmpty(pageParam.getEndTime())) {
            queryWrapper.lambda().le(MemberPointsLog::getCreateTime, DateUtil.parse(pageParam.getEndTime()));
        }
        Date startTime = ObjectUtil.isEmpty(pageParam.getStartTime()) ? null : DateUtil.parse(pageParam.getStartTime());
        Date endTime = ObjectUtil.isEmpty(pageParam.getEndTime()) ? null : DateUtil.parse(pageParam.getEndTime());
        if ((startTime != null && startTime.before(memberLogArchiveSupport.hotStart()))
                || (startTime == null && ObjectUtil.isNotEmpty(userId))) {
            return queryArchiveAwarePage(pageParam, userId, startTime, endTime);
        }
        queryWrapper.lambda().orderByDesc(MemberPointsLog::getCreateTime).orderByDesc(MemberPointsLog::getId);
        Page<MemberPointsLog> page = this.page(CommonPageRequest.defaultPage(), queryWrapper);
        fillUserInfo(page.getRecords());
        return page;
    }

    private Page<MemberPointsLog> queryArchiveAwarePage(MemberPointsLogPageParam pageParam, Long userId,
                                                         Date startTime, Date endTime) {
        Page<MemberPointsLog> requestPage = CommonPageRequest.defaultPage();
        List<String> tables = memberLogArchiveSupport.readableTables(
                "member_points_log", startTime, endTime);
        long total = 0;
        List<Long> tableCounts = new ArrayList<>(tables.size());
        for (String table : tables) {
            long count = getBaseMapper().countFromTable(
                    table, userId, pageParam.getScene(), startTime, endTime);
            tableCounts.add(count);
            total += count;
        }
        long offset = (requestPage.getCurrent() - 1) * requestPage.getSize();
        long remaining = requestPage.getSize();
        List<MemberPointsLog> records = new ArrayList<>();
        for (int index = 0; index < tables.size() && remaining > 0; index++) {
            long count = tableCounts.get(index);
            if (offset >= count) {
                offset -= count;
                continue;
            }
            List<MemberPointsLog> rows = getBaseMapper().selectPageFromTable(
                    tables.get(index), userId, pageParam.getScene(), startTime, endTime, offset, remaining);
            records.addAll(rows);
            remaining -= rows.size();
            offset = 0;
        }
        Page<MemberPointsLog> page = new Page<>(requestPage.getCurrent(), requestPage.getSize(), total);
        page.setRecords(records);
        fillUserInfo(records);
        return page;
    }

    private void fillUserInfo(List<MemberPointsLog> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        List<Long> userIds = records.stream().map(MemberPointsLog::getUserId).distinct().collect(Collectors.toList());
        Map<String, MemberClientUser> userMap = memberClientUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(u -> String.valueOf(u.getId()), u -> u, (a, b) -> a));
        records.forEach(log -> {
            MemberClientUser user = userMap.get(log.getUserId() == null ? null : String.valueOf(log.getUserId()));
            if (ObjectUtil.isNotEmpty(user)) {
                log.setCid(user.getCid());
                log.setAccount(user.getAccount());
                log.setUserName(user.getName());
            }
        });
    }

    /** 场景列：描述优先，其次场景码转中文，兜底“其他变动”，与列表页展示口径一致 */
    private String pointsSceneLabel(MemberPointsLog pointsLog) {
        if (StrUtil.isNotBlank(pointsLog.getDescription())) {
            return pointsLog.getDescription();
        }
        return switch (StrUtil.nullToEmpty(pointsLog.getScene())) {
            case "ADJUST" -> "管理员调整";
            case "ORDER_GIFT" -> "下单赠送";
            case "SIGN" -> "签到奖励";
            case "CONSUME" -> "积分抵扣";
            case "EXCHANGE" -> "积分兑换";
            case "REFUND" -> "订单退回";
            default -> "其他变动";
        };
    }
}
