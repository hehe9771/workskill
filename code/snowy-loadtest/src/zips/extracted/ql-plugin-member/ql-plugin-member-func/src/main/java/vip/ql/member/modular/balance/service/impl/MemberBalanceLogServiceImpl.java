/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.service.impl;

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
import vip.ql.member.modular.log.support.AssetFlowSnapshot;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.util.CommonDownloadUtil;
import vip.ql.common.util.CommonResponseUtil;
import vip.ql.member.modular.balance.entity.MemberBalanceLog;
import vip.ql.member.modular.balance.mapper.MemberBalanceLogMapper;
import vip.ql.member.modular.balance.param.MemberBalanceLogExportRow;
import vip.ql.member.modular.balance.param.MemberBalanceLogPageParam;
import vip.ql.member.modular.balance.service.MemberBalanceLogService;
import vip.ql.member.modular.log.param.MemberLogCursorParam;
import vip.ql.member.modular.log.result.MemberLogCursorResult;
import vip.ql.member.modular.log.support.MemberLogArchiveSupport;
import vip.ql.member.modular.log.support.MemberMonthLogStore;
import vip.ql.member.modular.log.td.TdengineAssetMirror;
import vip.ql.member.modular.log.td.TdengineAssetReader;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.enums.MemberIdentityTagEnum;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;
import vip.ql.member.modular.user.support.MemberUserIdResolveSupport;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Date;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 会员余额流水服务实现
 *
 * @author lyq
 */
@Slf4j
@Service
public class MemberBalanceLogServiceImpl extends ServiceImpl<MemberBalanceLogMapper, MemberBalanceLog>
        implements MemberBalanceLogService {

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private MemberUserExtMapper memberUserExtMapper;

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
    public Page<MemberBalanceLog> page(MemberBalanceLogPageParam pageParam) {
        return queryPage(pageParam, null, true);
    }

    @Override
    public void export(MemberBalanceLogPageParam pageParam, HttpServletResponse response) throws IOException {
        QueryWrapper<MemberBalanceLog> queryWrapper = new QueryWrapper<MemberBalanceLog>().checkSqlInjection();
        Long userId = null;
        if (pageParam.getUserId() != null) {
            userId = memberUserIdResolveSupport.resolveToInternalIdLong(String.valueOf(pageParam.getUserId()));
            if (userId == null) {
                queryWrapper.apply("1=0");
            }
        }
        if (userId != null) {
            queryWrapper.lambda().eq(MemberBalanceLog::getUserId, userId);
        }
        if (ObjectUtil.isNotEmpty(pageParam.getScene())) {
            queryWrapper.lambda().eq(MemberBalanceLog::getScene, pageParam.getScene());
        } else {
            queryWrapper.lambda().ne(MemberBalanceLog::getScene,
                    vip.ql.member.modular.user.enums.MemberBalanceSceneEnum.WITHDRAW_CONFIRM.getValue());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getOrderKeyword())) {
            String keyword = pageParam.getOrderKeyword();
            if (StrUtil.isNumeric(keyword)) {
                queryWrapper.lambda().and(w -> w.eq(MemberBalanceLog::getOrderId, Long.valueOf(keyword))
                        .or().eq(MemberBalanceLog::getOrderNo, keyword));
            } else {
                queryWrapper.lambda().eq(MemberBalanceLog::getOrderNo, keyword);
            }
        }
        // 管理端未指定用户且未传时间时默认近 30 天，与列表口径一致；导出仅走热表
        applyTimeFilter(queryWrapper, pageParam, ObjectUtil.isEmpty(userId));
        queryWrapper.lambda().orderByDesc(MemberBalanceLog::getCreateTime).orderByDesc(MemberBalanceLog::getId);
        queryWrapper.last("LIMIT 5000");
        List<MemberBalanceLog> list = this.list(queryWrapper);
        if (ObjectUtil.isEmpty(list)) {
            throw new CommonException("没有可导出的数据");
        }
        fillUserInfo(list);
        List<MemberBalanceLogExportRow> rows = list.stream().map(balanceLog -> {
            MemberBalanceLogExportRow row = new MemberBalanceLogExportRow();
            row.setId(balanceLog.getId());
            row.setCreateTime(balanceLog.getCreateTime());
            row.setCid(balanceLog.getCid());
            row.setUserId(balanceLog.getUserId());
            row.setAccount(balanceLog.getAccount());
            row.setUserName(balanceLog.getUserName());
            row.setSceneLabel(balanceSceneLabel(balanceLog));
            row.setDescription(balanceLog.getDescription());
            row.setAmount(balanceLog.getAmount());
            row.setAfterBalance(balanceLog.getAfterBalance());
            row.setOrderId(balanceLog.getOrderId());
            row.setOrderNo(balanceLog.getOrderNo());
            row.setBizId(balanceLog.getBizId());
            row.setSignPackageId(balanceLog.getSignPackageId());
            row.setRemark(balanceLog.getRemark());
            return row;
        }).collect(Collectors.toList());
        File tempFile = null;
        try {
            String fileName = "余额流水_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
            tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
            EasyExcel.write(tempFile.getPath(), MemberBalanceLogExportRow.class).sheet("余额流水").doWrite(rows);
            CommonDownloadUtil.download(tempFile, response);
        } catch (Exception e) {
            log.error(">>> 余额流水导出失败：", e);
            CommonResponseUtil.renderError(response, "余额流水导出失败");
        } finally {
            FileUtil.del(tempFile);
        }
    }

    @Override
    public Page<MemberBalanceLog> clientPage(Long userId, MemberBalanceLogPageParam pageParam) {
        Page<MemberBalanceLog> page = queryPage(pageParam, userId, false);
        if (page.getRecords() != null) {
            page.setRecords(page.getRecords().stream()
                    .filter(row -> !vip.ql.member.modular.user.enums.MemberBalanceSceneEnum.hiddenFromClient(row.getScene()))
                    .toList());
        }
        return page;
    }

    /**
     * 跨热表+归档表游标读：去重 id，多取一条判断是否还有下一页。
     */
    @Override
    public MemberLogCursorResult<MemberBalanceLog> clientCursor(Long userId, MemberLogCursorParam cursorParam) {
        int size = cursorParam.getSize() == null ? 20 : Math.max(1, Math.min(cursorParam.getSize(), 50));
        MemberLogArchiveSupport.Cursor cursor = memberLogArchiveSupport.decodeCursor(cursorParam.getCursor());
        List<String> tables = memberLogArchiveSupport.readableTables("member_balance_log", cursor.createTime());
        List<MemberBalanceLog> records = new ArrayList<>(size);
        Set<Long> seenIds = new HashSet<>();
        boolean hasMore = false;
        for (int tableIndex = 0; tableIndex < tables.size() && records.size() < size; tableIndex++) {
            int remaining = size - records.size();
            List<MemberBalanceLog> rows = getBaseMapper().selectCursorFromTable(
                    tables.get(tableIndex), userId, cursorParam.getScene(),
                    cursor.createTime(), cursor.id(), remaining + 1);
            for (MemberBalanceLog row : rows) {
                if (!seenIds.add(row.getId())
                        || vip.ql.member.modular.user.enums.MemberBalanceSceneEnum.hiddenFromClient(row.getScene())) {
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
        MemberBalanceLog last = records.isEmpty() ? null : records.get(records.size() - 1);
        String nextCursor = last == null ? null
                : memberLogArchiveSupport.encodeCursor(last.getCreateTime(), last.getId() == null ? null : String.valueOf(last.getId()));
        return new MemberLogCursorResult<>(records, nextCursor, hasMore);
    }

    @Override
    public void appendLog(Long userId, String tenantId, String scene, BigDecimal amount, BigDecimal afterBalance,
                          String description, String remark, Long orderId, String orderNo) {
        appendLog(userId, tenantId, scene, amount, afterBalance, description, remark, orderId, orderNo, (Long) null);
    }

    @Override
    public void appendLog(Long userId, String tenantId, String scene, BigDecimal amount, BigDecimal afterBalance,
                          String description, String remark, Long orderId, String orderNo, Long signPackageId) {
        appendLog(userId, tenantId, scene, amount, afterBalance, description, remark, orderId, orderNo,
                signPackageId, null);
    }

    @Override
    public void appendLog(Long userId, String tenantId, String scene, BigDecimal amount, BigDecimal afterBalance,
                          String description, String remark, Long orderId, String orderNo, Long signPackageId,
                          String bizId) {
        MemberBalanceLog log = new MemberBalanceLog();
        log.setUserId(userId);
        log.setTenantId(tenantId);
        log.setScene(scene);
        log.setAmount(amount);
        log.setAfterBalance(afterBalance);
        log.setDescription(description);
        log.setRemark(remark);
        log.setOrderId(orderId);
        log.setOrderNo(orderNo);
        log.setSignPackageId(signPackageId);
        log.setBizId(bizId);
        memberMonthLogStore.insertBalance(log);
        tdengineAssetMirror.mirrorBalance(log);
    }

    @Override
    public void appendLog(Long userId, String tenantId, String scene, BigDecimal amount, BigDecimal afterBalance,
                          String description, String remark, Long orderId, String orderNo, String bizId) {
        MemberBalanceLog log = new MemberBalanceLog();
        log.setUserId(userId);
        log.setTenantId(tenantId);
        log.setScene(scene);
        log.setAmount(amount);
        log.setAfterBalance(afterBalance);
        log.setDescription(description);
        log.setRemark(remark);
        log.setOrderId(orderId);
        log.setOrderNo(orderNo);
        log.setBizId(bizId);
        memberMonthLogStore.insertBalance(log);
        tdengineAssetMirror.mirrorBalance(log);
    }

    @Override
    public boolean exists(String scene, String bizId) {
        if (StrUtil.hasBlank(scene, bizId)) {
            return false;
        }
        return memberMonthLogStore.exists("member_balance_log", new Date(),
                "scene = ? AND biz_id = ? AND delete_flag = 'NOT_DELETE'", scene, bizId);
    }

    @Override
    public MemberBalanceLog findActive(String scene, String bizId) {
        if (StrUtil.hasBlank(scene, bizId)) {
            return null;
        }
        return memberMonthLogStore.findBalance(
                "scene = ? AND biz_id = ? AND delete_flag = 'NOT_DELETE'", scene, bizId);
    }

    @Override
    public boolean exists(Long userId, String scene, String bizId) {
        if (userId == null || StrUtil.hasBlank(scene, bizId)) {
            return false;
        }
        return memberMonthLogStore.exists("member_balance_log", new Date(),
                "user_id = ? AND scene = ? AND biz_id = ? AND delete_flag = 'NOT_DELETE'", userId, scene, bizId);
    }

    @Override
    public int voidByBizId(String scene, String bizId) {
        if (StrUtil.hasBlank(scene, bizId)) {
            return 0;
        }
        return memberMonthLogStore.markDeleted("member_balance_log", new Date(),
                "scene = ? AND biz_id = ?", scene, bizId);
    }

    @Override
    public boolean reviveVoidedLog(Long userId, String tenantId, String scene, BigDecimal amount,
                                   BigDecimal afterBalance, String description, String remark, Long orderId,
                                   String orderNo, String bizId) {
        if (userId == null || StrUtil.hasBlank(scene, bizId)) {
            return false;
        }
        MemberBalanceLog log = new MemberBalanceLog();
        log.setUserId(userId);
        log.setTenantId(tenantId);
        log.setScene(scene);
        log.setAmount(amount);
        log.setAfterBalance(afterBalance);
        log.setDescription(description);
        log.setRemark(remark);
        log.setOrderId(orderId);
        log.setOrderNo(orderNo);
        log.setBizId(bizId);
        return memberMonthLogStore.reviveBalance(log) > 0;
    }

    private Page<MemberBalanceLog> queryPage(MemberBalanceLogPageParam pageParam, Long fixedUserId,
                                             boolean adminDefaultTimeWindow) {
        QueryWrapper<MemberBalanceLog> queryWrapper = new QueryWrapper<MemberBalanceLog>().checkSqlInjection();
        Long userId = fixedUserId;
        if (userId == null && pageParam.getUserId() != null) {
            userId = memberUserIdResolveSupport.resolveToInternalIdLong(String.valueOf(pageParam.getUserId()));
            if (userId == null) {
                queryWrapper.apply("1=0");
            }
        }
        if (userId != null && tdengineAssetReader.available()) {
            Page<MemberBalanceLog> requestPage = resolveRequestPage(pageParam);
            Page<MemberBalanceLog> tdPage = tdengineAssetReader.pageBalance(userId, pageParam.getScene(),
                    pageParam.getOrderKeyword(), pageParam.getStartTime(), pageParam.getEndTime(),
                    requestPage.getCurrent(), requestPage.getSize());
            if (tdPage != null) {
                fillUserInfo(tdPage.getRecords());
                return tdPage;
            }
        }
        if (userId != null) {
            queryWrapper.lambda().eq(MemberBalanceLog::getUserId, userId);
        }
        if (ObjectUtil.isNotEmpty(pageParam.getScene())) {
            queryWrapper.lambda().eq(MemberBalanceLog::getScene, pageParam.getScene());
        } else {
            queryWrapper.lambda().ne(MemberBalanceLog::getScene,
                    vip.ql.member.modular.user.enums.MemberBalanceSceneEnum.WITHDRAW_CONFIRM.getValue());
        }
		if (ObjectUtil.isNotEmpty(pageParam.getOrderKeyword())) {
			String keyword = pageParam.getOrderKeyword();
			if (StrUtil.isNumeric(keyword)) {
				queryWrapper.lambda().and(w -> w.eq(MemberBalanceLog::getOrderId, Long.valueOf(keyword))
						.or().eq(MemberBalanceLog::getOrderNo, keyword));
			} else {
				queryWrapper.lambda().eq(MemberBalanceLog::getOrderNo, keyword);
			}
		}
        // 管理端未指定用户且未传时间时默认近 30 天；指定用户或 C 端按 user_id 查可不限时间
        applyTimeFilter(queryWrapper, pageParam, adminDefaultTimeWindow && ObjectUtil.isEmpty(userId));
        Date startTime = ObjectUtil.isEmpty(pageParam.getStartTime()) ? null : DateUtil.parse(pageParam.getStartTime());
        Date endTime = ObjectUtil.isEmpty(pageParam.getEndTime()) ? null : DateUtil.parse(pageParam.getEndTime());
		if ((startTime != null && startTime.before(memberLogArchiveSupport.hotStart()))
				|| (startTime == null && (ObjectUtil.isNotEmpty(userId) || ObjectUtil.isNotEmpty(pageParam.getOrderKeyword())))) {
            return queryArchiveAwarePage(pageParam, userId, startTime, endTime);
        }
        queryWrapper.lambda().orderByDesc(MemberBalanceLog::getCreateTime).orderByDesc(MemberBalanceLog::getId);
        Page<MemberBalanceLog> page = this.page(resolveRequestPage(pageParam), queryWrapper);
        fillUserInfo(page.getRecords());
        return page;
    }

    private Page<MemberBalanceLog> queryArchiveAwarePage(MemberBalanceLogPageParam pageParam, Long userId,
                                                          Date startTime, Date endTime) {
        Page<MemberBalanceLog> requestPage = resolveRequestPage(pageParam);
        List<String> tables = memberLogArchiveSupport.readableTables(
                "member_balance_log", startTime, endTime);
        long total = 0;
        List<Long> tableCounts = new ArrayList<>(tables.size());
        for (String table : tables) {
            long count = getBaseMapper().countFromTable(
                    table, userId, pageParam.getScene(), startTime, endTime, pageParam.getOrderKeyword());
            tableCounts.add(count);
            total += count;
        }
        long offset = (requestPage.getCurrent() - 1) * requestPage.getSize();
        long remaining = requestPage.getSize();
        List<MemberBalanceLog> records = new ArrayList<>();
        for (int index = 0; index < tables.size() && remaining > 0; index++) {
            long count = tableCounts.get(index);
            if (offset >= count) {
                offset -= count;
                continue;
            }
            List<MemberBalanceLog> rows = getBaseMapper().selectPageFromTable(
                    tables.get(index), userId, pageParam.getScene(), startTime, endTime,
                    pageParam.getOrderKeyword(), offset, remaining);
            records.addAll(rows);
            remaining -= rows.size();
            offset = 0;
        }
        Page<MemberBalanceLog> page = new Page<>(requestPage.getCurrent(), requestPage.getSize(), total);
        page.setRecords(records);
        fillUserInfo(records);
        return page;
    }

    private Page<MemberBalanceLog> resolveRequestPage(MemberBalanceLogPageParam pageParam) {
        if (pageParam != null && pageParam.getCurrent() != null && pageParam.getSize() != null) {
            return new Page<>(pageParam.getCurrent(), pageParam.getSize());
        }
        return CommonPageRequest.defaultPage();
    }

    private void applyTimeFilter(QueryWrapper<MemberBalanceLog> queryWrapper, MemberBalanceLogPageParam pageParam,
                                 boolean forceDefaultWindow) {
        if (forceDefaultWindow && ObjectUtil.isAllEmpty(pageParam.getStartTime(), pageParam.getEndTime())) {
            Date now = new Date();
            pageParam.setStartTime(DateUtil.formatDateTime(DateUtil.offsetDay(now, -30)));
            pageParam.setEndTime(DateUtil.formatDateTime(now));
        }
        if (ObjectUtil.isAllEmpty(pageParam.getStartTime(), pageParam.getEndTime())) {
            return;
        }
        if (ObjectUtil.isNotEmpty(pageParam.getStartTime())) {
            queryWrapper.lambda().ge(MemberBalanceLog::getCreateTime, DateUtil.parse(pageParam.getStartTime()));
        }
        if (ObjectUtil.isNotEmpty(pageParam.getEndTime())) {
            queryWrapper.lambda().le(MemberBalanceLog::getCreateTime, DateUtil.parse(pageParam.getEndTime()));
        }
    }

    private void fillUserInfo(List<MemberBalanceLog> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        List<Long> userIds = records.stream().map(MemberBalanceLog::getUserId).distinct().collect(Collectors.toList());
        Map<String, MemberClientUser> userMap = memberClientUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(u -> String.valueOf(u.getId()), u -> u, (a, b) -> a));
        Map<String, MemberUserExt> extMap = memberUserExtMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(item -> String.valueOf(item.getId()), item -> item, (a, b) -> a));
        records.forEach(log -> {
            MemberClientUser user = userMap.get(log.getUserId() == null ? null : String.valueOf(log.getUserId()));
            if (ObjectUtil.isNotEmpty(user)) {
                log.setAccount(user.getAccount());
                log.setCid(user.getCid());
                log.setUserName(user.getName());
            }
            MemberUserExt ext = extMap.get(log.getUserId() == null ? null : String.valueOf(log.getUserId()));
            log.setIdentityTagName(ext == null ? "用户" : StrUtil.blankToDefault(
                    MemberIdentityTagEnum.getLabel(ext.getIdentityTag()), "用户"));
            log.setBeforeBalance(AssetFlowSnapshot.before(log.getAfterBalance(), log.getAmount()));
        });
    }

    /** 场景列：描述优先，其次场景码转中文，兜底“其他变动”，与列表页展示口径一致 */
    private String balanceSceneLabel(MemberBalanceLog balanceLog) {
        if (StrUtil.isNotBlank(balanceLog.getDescription())) {
            return balanceLog.getDescription();
        }
        return switch (StrUtil.nullToEmpty(balanceLog.getScene())) {
            case "ADJUST" -> "管理员调整";
            case "RECHARGE" -> "用户充值";
            case "CONSUME" -> "商城下单";
            case "REFUND" -> "订单退款";
            case "WITHDRAW" -> "余额提现";
            case "REWARD" -> "活动奖励";
            case "GIFTCARD" -> "礼品卡领取";
            case "TRANSFER_OUT" -> "余额转出";
            case "TRANSFER_IN" -> "余额转入";
            default -> "其他变动";
        };
    }
}
