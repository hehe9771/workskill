/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recon.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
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
import org.springframework.scheduling.annotation.Scheduled;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.util.CommonDownloadUtil;
import vip.ql.common.util.CommonResponseUtil;
import vip.ql.finance.core.FinanceSerialIdUtil;
import vip.ql.finance.modular.recon.param.FinanceReconciliationDayExportRow;
import vip.ql.finance.modular.dashboard.param.FinanceIncomeExpensePayMethodQueryParam;
import vip.ql.finance.modular.dashboard.result.FinanceIncomeExpensePayMethodItemResult;
import vip.ql.finance.modular.dashboard.result.FinanceIncomeExpensePayMethodSummaryResult;
import vip.ql.finance.modular.dashboard.service.FinanceDashboardService;
import vip.ql.finance.modular.dashboard.service.support.FinancePayMethodCashSupport;
import vip.ql.finance.modular.recon.entity.FinanceReconciliationDay;
import vip.ql.finance.modular.recon.entity.FinanceReconciliationDiff;
import vip.ql.finance.modular.recon.enums.FinanceReconciliationDayStatusEnum;
import vip.ql.finance.modular.recon.enums.FinanceReconciliationDiffStatusEnum;
import vip.ql.finance.modular.recon.mapper.FinanceReconciliationDayMapper;
import vip.ql.finance.modular.recon.param.FinanceReconciliationDayPageParam;
import vip.ql.finance.modular.recon.service.FinanceReconciliationDayService;
import vip.ql.finance.modular.recon.service.FinanceReconciliationDiffService;
import vip.ql.finance.modular.todo.enums.FinanceTodoSourceTypeEnum;
import vip.ql.finance.modular.todo.service.FinanceTodoService;
import vip.ql.finance.modular.rule.service.FinanceRuleConfigService;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 财务Reconciliation日服务实现
 *
 * @author lyq
 */
@Slf4j
@Service
public class FinanceReconciliationDayServiceImpl extends ServiceImpl<FinanceReconciliationDayMapper, FinanceReconciliationDay>
        implements FinanceReconciliationDayService {

    private static final String DIFF_TYPE_BALANCE = "BALANCE_MISMATCH";

    @Resource
    private FinanceReconciliationDiffService financeReconciliationDiffService;

    @Lazy
    @Resource
    private FinanceTodoService financeTodoService;

    @Resource
    private FinanceRuleConfigService financeRuleConfigService;

    /** 与 FinanceDashboardServiceImpl 相互引用，@Lazy 打破循环依赖 */
    @Lazy
    @Resource
    private FinanceDashboardService financeDashboardService;

    /** 每分钟检查一次配置时间；日对账记录唯一性保证同日只执行一次。 */
    @Scheduled(cron = "0 * * * * *")
    @Transactional(rollbackFor = Exception.class)
    public void runConfiguredDailyReconciliation() {
        String configured = financeRuleConfigService.getReconciliationRules().getRunTime();
        String current = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        if (current.equals(configured)) {
            // 新口径：自动生成昨日待填记录（收入已算好，银行入账留空，待人工执行对账）
            runDaily(LocalDate.now().minusDays(1));
        }
    }

    @Override
    public Page<FinanceReconciliationDay> page(FinanceReconciliationDayPageParam pageParam) {
        QueryWrapper<FinanceReconciliationDay> queryWrapper = buildWrapper(pageParam);
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Override
    public void export(FinanceReconciliationDayPageParam pageParam, HttpServletResponse response) throws IOException {
        QueryWrapper<FinanceReconciliationDay> queryWrapper = buildWrapper(pageParam);
        queryWrapper.last("LIMIT 5000");
        List<FinanceReconciliationDay> list = this.list(queryWrapper);
        if (ObjectUtil.isEmpty(list)) {
            throw new CommonException("没有可导出的数据");
        }
        List<FinanceReconciliationDayExportRow> rows = list.stream().map(day -> {
            FinanceReconciliationDayExportRow row = new FinanceReconciliationDayExportRow();
            row.setId(day.getId());
            row.setReconDate(day.getReconDate() == null ? null : day.getReconDate().toString());
            row.setSysBalance(day.getSysBalance());
            row.setCashIncome(day.getCashIncome());
            row.setAccountBalance(day.getAccountBalance());
            row.setDiffAmount(day.getDiffAmount());
            row.setStatus(dayStatusLabel(day.getStatus()));
            row.setCreateTime(day.getCreateTime());
            return row;
        }).collect(Collectors.toList());

        File tempFile = null;
        try {
            String fileName = "日对账单_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
            tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
            EasyExcel.write(tempFile.getPath(), FinanceReconciliationDayExportRow.class).sheet("日对账单").doWrite(rows);
            CommonDownloadUtil.download(tempFile, response);
        } catch (Exception e) {
            log.error(">>> 日对账单导出失败：", e);
            CommonResponseUtil.renderError(response, "日对账单导出失败");
        } finally {
            FileUtil.del(tempFile);
        }
    }

    /**
     * 分页与导出共用的查询条件。
     */
    private QueryWrapper<FinanceReconciliationDay> buildWrapper(FinanceReconciliationDayPageParam pageParam) {
        QueryWrapper<FinanceReconciliationDay> queryWrapper = new QueryWrapper<FinanceReconciliationDay>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(pageParam.getStatus())) {
            queryWrapper.lambda().eq(FinanceReconciliationDay::getStatus, pageParam.getStatus());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getReconDateStart())) {
            queryWrapper.lambda().ge(FinanceReconciliationDay::getReconDate, LocalDate.parse(pageParam.getReconDateStart()));
        }
        if (ObjectUtil.isNotEmpty(pageParam.getReconDateEnd())) {
            queryWrapper.lambda().le(FinanceReconciliationDay::getReconDate, LocalDate.parse(pageParam.getReconDateEnd()));
        }
        queryWrapper.lambda().orderByDesc(FinanceReconciliationDay::getReconDate);
        return queryWrapper;
    }

    private static String dayStatusLabel(String status) {
        for (FinanceReconciliationDayStatusEnum statusEnum : FinanceReconciliationDayStatusEnum.values()) {
            if (statusEnum.getValue().equals(status)) {
                return statusEnum.getLabel();
            }
        }
        return status;
    }

    /**
     * 定时生成昨日待填对账记录，已有记录则直接返回。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public FinanceReconciliationDay runDaily(LocalDate reconDate) {
        return run(reconDate, null);
    }

    /**
     * 人工录入银行入账后完成对账，待填记录才能改。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public FinanceReconciliationDay runManual(LocalDate reconDate, BigDecimal bankDailyIncome) {
        return run(reconDate, bankDailyIncome);
    }

    /**
     * 日终对账（2026-08-29 新口径）：
     * 系统侧 = 当日平台收入（sysBalance 全口径合计）+ 其中现金类收入（cashIncome，对账基准）；
     * 银行侧 = 人工录入当日入账合计；差异 = cashIncome - 银行入账。
     * 余额等非现金收款在支付方式汇总中展示，但不参与银行对账。
     */
    private FinanceReconciliationDay run(LocalDate reconDate, BigDecimal bankDailyIncome) {
        FinanceReconciliationDay existing = this.getOne(new LambdaQueryWrapper<FinanceReconciliationDay>()
                .eq(FinanceReconciliationDay::getReconDate, reconDate), false);
        if (ObjectUtil.isNotEmpty(existing)) {
            // 已完成对账（BALANCED/DIFF）不允许修改；定时生成的待填记录（PENDING）可录入银行入账后完成对账
            if (bankDailyIncome == null
                    || !FinanceReconciliationDayStatusEnum.PENDING.getValue().equals(existing.getStatus())) {
                return existing;
            }
        }

        // 当日平台收入与现金类收入（复用收支汇总口径，含 300s 缓存）
        FinanceIncomeExpensePayMethodQueryParam payParam = new FinanceIncomeExpensePayMethodQueryParam();
        payParam.setDate(reconDate.toString());
        FinanceIncomeExpensePayMethodSummaryResult paySummary =
                financeDashboardService.incomeExpensePayMethodSummary(payParam);
        BigDecimal platformIncome = BigDecimal.ZERO;
        BigDecimal cashIncome = BigDecimal.ZERO;
        for (FinanceIncomeExpensePayMethodItemResult item : paySummary.getItems()) {
            BigDecimal amount = ObjectUtil.defaultIfNull(item.getAmount(), BigDecimal.ZERO);
            platformIncome = platformIncome.add(amount);
            if (FinancePayMethodCashSupport.countsAsCashIncome(item.getCash(), item.getPayMethod())) {
                cashIncome = cashIncome.add(amount);
            }
        }

        FinanceReconciliationDay day = ObjectUtil.isNotEmpty(existing) ? existing : new FinanceReconciliationDay();
        boolean isNew = day.getId() == null;
        if (isNew) {
            day.setId(FinanceSerialIdUtil.nextSerialId(this));
            day.setReconDate(reconDate);
        }
        day.setSysBalance(platformIncome);
        day.setCashIncome(cashIncome);
        // 收款方式明细快照：与 sysBalance/cashIncome 同源同步固化，页面支付方式抽屉以快照为准；
        // PENDING 待填阶段随重新生成/完成对账刷新，BALANCED/DIFF 后不再变更
        day.setPayMethodDetail(JSONUtil.toJsonStr(paySummary.getItems()));

        BigDecimal diffAmount = null;
        String status;
        if (bankDailyIncome != null) {
            day.setAccountBalance(bankDailyIncome);
            diffAmount = cashIncome.subtract(bankDailyIncome);
            // 现金类收入与银行入账对得上才记 BALANCED
            status = diffAmount.compareTo(BigDecimal.ZERO) == 0
                    ? FinanceReconciliationDayStatusEnum.BALANCED.getValue()
                    : FinanceReconciliationDayStatusEnum.DIFF.getValue();
        } else {
            // 定时任务只生成待填，银行入账留给人工
            day.setAccountBalance(null);
            status = FinanceReconciliationDayStatusEnum.PENDING.getValue();
        }
        day.setDiffAmount(diffAmount);
        day.setStatus(status);
        this.saveOrUpdate(day);

        if (diffAmount != null && FinanceReconciliationDayStatusEnum.DIFF.getValue().equals(status)) {
            // 有差异才落差异单和待办，平账不打扰财务
            FinanceReconciliationDiff diff = new FinanceReconciliationDiff();
            diff.setId(FinanceSerialIdUtil.nextSerialId(financeReconciliationDiffService));
            diff.setDayId(day.getId());
            diff.setDiffType(DIFF_TYPE_BALANCE);
            diff.setAmount(diffAmount);
            diff.setReason("当日现金类收入与银行入账不一致");
            diff.setStatus(FinanceReconciliationDiffStatusEnum.PENDING.getValue());
            financeReconciliationDiffService.save(diff);
            financeTodoService.pushTodo(FinanceTodoSourceTypeEnum.RECON_DIFF.getValue(), diff.getId(),
                    "对账差异：" + diffAmount + " 元");
        }
        return day;
    }
}
