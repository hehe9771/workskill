/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.risk.service.impl;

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
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.util.CommonDownloadUtil;
import vip.ql.common.util.CommonResponseUtil;
import vip.ql.finance.core.FinanceSerialIdUtil;
import vip.ql.finance.modular.risk.entity.FinanceRiskAlert;
import vip.ql.finance.modular.risk.entity.FinanceRiskHandleLog;
import vip.ql.finance.modular.risk.enums.FinanceRiskAlertStatusEnum;
import vip.ql.finance.modular.risk.enums.FinanceRiskHandleActionEnum;
import vip.ql.finance.modular.risk.mapper.FinanceRiskAlertMapper;
import vip.ql.finance.modular.risk.param.FinanceRiskAlertBatchHandleParam;
import vip.ql.finance.modular.risk.param.FinanceRiskAlertExportRow;
import vip.ql.finance.modular.risk.param.FinanceRiskAlertHandleParam;
import vip.ql.finance.modular.risk.param.FinanceRiskAlertPageParam;
import vip.ql.finance.modular.risk.service.FinanceRiskAlertService;
import vip.ql.finance.modular.risk.service.FinanceRiskHandleLogService;
import vip.ql.finance.modular.todo.enums.FinanceTodoSourceTypeEnum;
import vip.ql.finance.modular.todo.service.FinanceTodoService;
import vip.ql.finance.modular.cash.entity.FinanceUserCash;
import vip.ql.finance.modular.cash.service.FinanceUserCashService;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.api.MemberWalletApi;
import vip.ql.member.api.result.MemberBalanceTransferView;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.enums.MemberIdentityTagEnum;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;
import vip.ql.order.api.OrderApi;
import vip.ql.order.modular.business.entity.ShopOrderAllocDetail;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 财务风控Alert服务实现
 *
 * @author lyq
 */
@Slf4j
@Service
public class FinanceRiskAlertServiceImpl extends ServiceImpl<FinanceRiskAlertMapper, FinanceRiskAlert>
        implements FinanceRiskAlertService {

    private static final String DEFAULT_DISPOSAL = "ALERT";

    @Resource
    private FinanceRiskHandleLogService financeRiskHandleLogService;

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private MemberProfileApi memberProfileApi;

    @Resource
    private MemberUserExtMapper memberUserExtMapper;

    @Resource
    private FinanceUserCashService financeUserCashService;

    @Resource
    private MemberWalletApi memberWalletApi;

    @Resource
    private OrderApi orderApi;

    @Lazy
    @Resource
    private FinanceTodoService financeTodoService;

    @Override
    public Page<FinanceRiskAlert> page(FinanceRiskAlertPageParam pageParam) {
        QueryWrapper<FinanceRiskAlert> queryWrapper = buildWrapper(pageParam);
        Page<FinanceRiskAlert> page = this.page(CommonPageRequest.defaultPage(), queryWrapper);
        fillUserInfo(page.getRecords());
        return page;
    }

    @Override
    public void export(FinanceRiskAlertPageParam pageParam, HttpServletResponse response) throws IOException {
        QueryWrapper<FinanceRiskAlert> queryWrapper = buildWrapper(pageParam);
        queryWrapper.last("LIMIT 5000");
        List<FinanceRiskAlert> list = this.list(queryWrapper);
        if (ObjectUtil.isEmpty(list)) {
            throw new CommonException("没有可导出的数据");
        }
        fillUserInfo(list);
        List<FinanceRiskAlertExportRow> rows = list.stream().map(alert -> {
            FinanceRiskAlertExportRow row = new FinanceRiskAlertExportRow();
            row.setId(alert.getId());
            row.setTitle(alert.getTitle());
            row.setSourceTypeLabel(sourceTypeLabel(alert.getSourceType()));
            row.setCid(alert.getCid());
            row.setAccount(alert.getAccount());
            row.setUserName(alert.getUserName());
            row.setIdentityTagName(alert.getIdentityTagName());
            row.setInvolvedAmount(alert.getInvolvedAmount());
            row.setLevelLabel(levelLabel(alert.getLevel()));
            row.setStatusLabel(statusLabel(alert.getStatus()));
            row.setRuleCode(alert.getRuleCode());
            row.setCreateTime(alert.getCreateTime());
            return row;
        }).collect(Collectors.toList());

        File tempFile = null;
        try {
            String fileName = "风控预警_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
            tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
            EasyExcel.write(tempFile.getPath(), FinanceRiskAlertExportRow.class).sheet("风控预警").doWrite(rows);
            CommonDownloadUtil.download(tempFile, response);
        } catch (Exception e) {
            log.error(">>> 风控预警导出失败：", e);
            CommonResponseUtil.renderError(response, "风控预警导出失败");
        } finally {
            FileUtil.del(tempFile);
        }
    }

    private QueryWrapper<FinanceRiskAlert> buildWrapper(FinanceRiskAlertPageParam pageParam) {
        QueryWrapper<FinanceRiskAlert> queryWrapper = new QueryWrapper<FinanceRiskAlert>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(pageParam.getSourceType())) {
            queryWrapper.lambda().eq(FinanceRiskAlert::getSourceType, pageParam.getSourceType());
        }
        if (pageParam.getUserId() != null) {
            queryWrapper.lambda().eq(FinanceRiskAlert::getUserId,
                    memberProfileApi.resolveForFilterLong(pageParam.getUserId()));
        }
        if (StrUtil.isNotBlank(pageParam.getKeyword())) {
            String keyword = pageParam.getKeyword().trim();
            String resolvedId = memberProfileApi.resolveToInternalId(keyword);
            List<String> matchedUserIds = memberClientUserMapper.selectList(new LambdaQueryWrapper<MemberClientUser>()
                            .and(wrapper -> {
                                if (StrUtil.isNotBlank(resolvedId)) {
                                    wrapper.eq(MemberClientUser::getId, resolvedId).or();
                                }
                                wrapper.eq(MemberClientUser::getId, keyword)
                                        .or().like(MemberClientUser::getName, keyword)
                                        .or().like(MemberClientUser::getNickname, keyword)
                                        .or().like(MemberClientUser::getAccount, keyword);
                            }))
                    .stream().map(u -> String.valueOf(u.getId())).distinct().collect(Collectors.toList());
            queryWrapper.lambda().in(FinanceRiskAlert::getUserId,
                    matchedUserIds.isEmpty() ? List.of("__NO_MATCH__") : matchedUserIds);
        }
        if (ObjectUtil.isNotEmpty(pageParam.getLevel())) {
            queryWrapper.lambda().eq(FinanceRiskAlert::getLevel, pageParam.getLevel());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getStatus())) {
            queryWrapper.lambda().eq(FinanceRiskAlert::getStatus, pageParam.getStatus());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getRuleCode())) {
            queryWrapper.lambda().eq(FinanceRiskAlert::getRuleCode, pageParam.getRuleCode());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getCreateTimeStart())) {
            queryWrapper.lambda().ge(FinanceRiskAlert::getCreateTime, pageParam.getCreateTimeStart());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getCreateTimeEnd())) {
            queryWrapper.lambda().le(FinanceRiskAlert::getCreateTime, pageParam.getCreateTimeEnd());
        }
        queryWrapper.lambda().orderByDesc(FinanceRiskAlert::getCreateTime);
        return queryWrapper;
    }

    private String sourceTypeLabel(String value) {
        if ("WITHDRAW".equals(value)) {
            return "提现";
        }
        if ("TRANSFER".equals(value)) {
            return "转账";
        }
        if ("REVENUE".equals(value)) {
            return "入账";
        }
        return value;
    }

    private String levelLabel(String value) {
        if ("low".equals(value)) {
            return "低";
        }
        if ("medium".equals(value)) {
            return "中";
        }
        if ("high".equals(value)) {
            return "高";
        }
        return value;
    }

    private String statusLabel(String value) {
        for (FinanceRiskAlertStatusEnum item : FinanceRiskAlertStatusEnum.values()) {
            if (item.getValue().equals(value)) {
                return item.getLabel();
            }
        }
        return value;
    }

    /**
     * 处理风控预警：待处理才能关单。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void handle(String handlerId, FinanceRiskAlertHandleParam handleParam) {
        doHandle(handlerId, handleParam.getId(), handleParam.getAction(), handleParam.getRemark());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void batchHandle(String handlerId, FinanceRiskAlertBatchHandleParam batchParam) {
        for (Long id : batchParam.getIds()) {
            doHandle(handlerId, id, batchParam.getAction(), batchParam.getRemark());
        }
    }

    /**
     * 触发预警：同一来源已有待处理单就不重复建。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void triggerAlert(String sourceType, Long sourceId, Long userId, String level, String title, String ruleCode) {
        long pendingCount = this.count(new LambdaQueryWrapper<FinanceRiskAlert>()
                .eq(FinanceRiskAlert::getSourceType, sourceType)
                .eq(FinanceRiskAlert::getSourceId, sourceId)
                .eq(FinanceRiskAlert::getStatus, FinanceRiskAlertStatusEnum.PENDING.getValue()));
        if (pendingCount > 0) {
            return;
        }
        FinanceRiskAlert alert = new FinanceRiskAlert();
        alert.setId(FinanceSerialIdUtil.nextSerialId(this));
        alert.setTenantId("-1");
        alert.setSourceType(sourceType);
        alert.setSourceId(sourceId);
        alert.setUserId(userId);
        alert.setLevel(level);
        alert.setTitle(title);
        alert.setDisposal(DEFAULT_DISPOSAL);
        alert.setStatus(FinanceRiskAlertStatusEnum.PENDING.getValue());
        alert.setRuleCode(ruleCode);
        this.save(alert);
        financeTodoService.pushTodo(FinanceTodoSourceTypeEnum.RISK_ALERT.getValue(), alert.getId(), title);
    }

    @Override
    public FinanceRiskAlert queryEntity(Serializable id) {
        FinanceRiskAlert entity = this.getById(id);
        if (ObjectUtil.isEmpty(entity)) {
            throw new CommonException("风控预警不存在，id值为：{}", id);
        }
        fillUserInfo(List.of(entity));
        return entity;
    }

    /**
     * 处理或忽略预警，写处理日志并消待办。
     */
    private void doHandle(String handlerId, Long id, String action, String remark) {
        FinanceRiskAlert alert = this.queryEntity(id);
        if (!FinanceRiskAlertStatusEnum.PENDING.getValue().equals(alert.getStatus())) {
            throw new CommonException("该预警已处理，无法重复操作");
        }
        if (!FinanceRiskHandleActionEnum.HANDLE.getValue().equals(action)
                && !FinanceRiskHandleActionEnum.IGNORE.getValue().equals(action)) {
            throw new CommonException("不支持的处理动作：{}", action);
        }
        // HANDLE 关单，IGNORE 忽略，都消待办
        String status = FinanceRiskHandleActionEnum.HANDLE.getValue().equals(action)
                ? FinanceRiskAlertStatusEnum.HANDLED.getValue()
                : FinanceRiskAlertStatusEnum.IGNORED.getValue();
        alert.setStatus(status);
        this.updateById(alert);

        FinanceRiskHandleLog log = new FinanceRiskHandleLog();
        log.setId(FinanceSerialIdUtil.nextSerialId(financeRiskHandleLogService));
        log.setAlertId(id);
        log.setAction(action);
        log.setHandler(handlerId);
        log.setRemark(StrUtil.blankToDefault(remark, null));
        financeRiskHandleLogService.save(log);
        financeTodoService.resolveBySource(FinanceTodoSourceTypeEnum.RISK_ALERT.getValue(), id);
    }

    private void fillUserInfo(List<FinanceRiskAlert> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        List<Long> userIds = records.stream().map(FinanceRiskAlert::getUserId).filter(ObjectUtil::isNotEmpty).distinct().collect(Collectors.toList());
        Map<Long, MemberClientUser> userMap = userIds.isEmpty() ? Collections.emptyMap()
                : memberClientUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(MemberClientUser::getId, u -> u, (a, b) -> a));
        Map<String, MemberUserExt> extMap = userIds.isEmpty() ? Collections.emptyMap()
                : memberUserExtMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(item -> String.valueOf(item.getId()), item -> item, (a, b) -> a));
        records.forEach(record -> {
            MemberClientUser user = userMap.get(record.getUserId());
            if (ObjectUtil.isNotEmpty(user)) {
                record.setCid(user.getCid());
                record.setAccount(user.getAccount());
                record.setUserName(user.getName());
            }
            MemberUserExt ext = extMap.get(record.getUserId());
            record.setIdentityTagName(ext == null ? "-" : StrUtil.blankToDefault(
                    MemberIdentityTagEnum.getLabel(ext.getIdentityTag()), "用户"));
            record.setInvolvedAmount(resolveAmount(record));
        });
    }

    private java.math.BigDecimal resolveAmount(FinanceRiskAlert alert) {
        if (alert.getSourceId() == null) {
            return java.math.BigDecimal.ZERO;
        }
        if ("WITHDRAW".equals(alert.getSourceType())) {
            FinanceUserCash cash = financeUserCashService.getById(alert.getSourceId());
            return cash == null ? java.math.BigDecimal.ZERO : ObjectUtil.defaultIfNull(cash.getMoney(), java.math.BigDecimal.ZERO);
        }
        if ("TRANSFER".equals(alert.getSourceType())) {
            MemberBalanceTransferView transfer = memberWalletApi.getTransfer(alert.getSourceId());
            return transfer == null ? java.math.BigDecimal.ZERO : ObjectUtil.defaultIfNull(transfer.getAmount(), java.math.BigDecimal.ZERO);
        }
        if ("REVENUE".equals(alert.getSourceType())) {
            ShopOrderAllocDetail detail = orderApi.getAllocDetailById(
                    alert.getSourceId() == null ? null : Long.valueOf(alert.getSourceId()));
            return detail == null ? java.math.BigDecimal.ZERO : ObjectUtil.defaultIfNull(detail.getAllocAmount(), java.math.BigDecimal.ZERO);
        }
        return java.math.BigDecimal.ZERO;
    }
}
