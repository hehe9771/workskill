/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.auth.core.pojo.SaBaseLoginUser;
import vip.ql.auth.core.util.StpLoginUserUtil;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.util.CommonDownloadUtil;
import vip.ql.common.util.CommonResponseUtil;
import vip.ql.finance.modular.dividendpool.entity.FinanceDividendPoolIncome;
import vip.ql.finance.modular.dividendpool.entity.FinanceDividendPoolTransfer;
import vip.ql.finance.modular.dividendpool.mapper.FinanceDividendPoolIncomeMapper;
import vip.ql.finance.modular.dividendpool.mapper.FinanceDividendPoolTransferMapper;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendDistributionExportRow;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendDistributionPageParam;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendPoolExportRow;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendPoolIncomeExportRow;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendPoolIncomeLedgerExportRow;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendPoolIncomeLedgerPageParam;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendPoolIncomePageParam;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendPoolPageParam;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendPoolTransferExportRow;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendPoolTransferPageParam;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendPoolTransferParam;
import vip.ql.finance.modular.dividendpool.result.FinanceDividendDistributionView;
import vip.ql.finance.modular.dividendpool.result.FinanceDividendPoolIncomeLedgerView;
import vip.ql.finance.modular.dividendpool.result.FinanceDividendPoolIncomeView;
import vip.ql.finance.modular.dividendpool.result.FinanceDividendPoolSummaryResult;
import vip.ql.finance.modular.dividendpool.result.FinanceDividendPoolTransferView;
import vip.ql.finance.modular.dividendpool.result.FinanceDividendPoolView;
import vip.ql.finance.modular.dividendpool.service.FinanceDividendPoolService;
import vip.ql.order.api.OrderApi;
import vip.ql.finance.modular.dividendpool.entity.FinanceDividendDistribution;
import vip.ql.finance.modular.dividendpool.entity.FinanceDividendPool;
import vip.ql.finance.modular.dividendpool.mapper.FinanceDividendDistributionMapper;
import vip.ql.finance.modular.dividendpool.mapper.FinanceDividendPoolMapper;
import vip.ql.member.api.MemberProfileApi;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 财务Dividend资金池服务实现
 *
 * @author lyq
 */
@Slf4j
@Service
public class FinanceDividendPoolServiceImpl implements FinanceDividendPoolService {

    private static final String POOL_SHAREHOLDER = "shareholder";
    private static final String POOL_COFOUNDER = "cofounder";
    private static final String POOL_FUND = "fund";
    private static final String POOL_NO_SHAREHOLDER = "DP-SHAREHOLDER";
    private static final String POOL_NO_COFOUNDER = "DP-COFOUNDER";
    private static final String POOL_NO_FUND = "DP-FUND";

    @Resource
    private FinanceDividendPoolMapper financeDividendPoolMapper;
    @Resource
    private FinanceDividendDistributionMapper financeDividendDistributionMapper;
    @Resource
    private FinanceDividendPoolIncomeMapper financeDividendPoolIncomeMapper;
    @Resource
    private FinanceDividendPoolTransferMapper financeDividendPoolTransferMapper;
    @Resource
    private OrderApi orderApi;
    @Resource
    private MemberProfileApi memberProfileApi;

    @Override
    public FinanceDividendPoolSummaryResult summary() {
        FinanceDividendPoolSummaryResult result = new FinanceDividendPoolSummaryResult();
        result.setShareholderIncomeTotal(sumPoolTotalByType(POOL_SHAREHOLDER));
        result.setCofounderIncomeTotal(sumPoolTotalByType(POOL_COFOUNDER));
        result.setShareholderDistributedTotal(sumDistributedByType(POOL_SHAREHOLDER));
        result.setCofounderDistributedTotal(sumDistributedByType(POOL_COFOUNDER));
        result.setShareholderBalance(sumBalanceByType(POOL_SHAREHOLDER));
        result.setCofounderBalance(sumBalanceByType(POOL_COFOUNDER));

        FinanceDividendPool fundPool = findPoolByNo(POOL_NO_FUND);
        BigDecimal fundBalance = fundPool == null
                ? BigDecimal.ZERO
                : ObjectUtil.defaultIfNull(fundPool.getTransferredInAmount(), BigDecimal.ZERO);
        result.setFundBalance(fundBalance);
        result.setFundTransferInTotal(fundBalance);

        Date monthStart = DateUtil.beginOfMonth(new Date());
        String periodMonth = DateUtil.format(new Date(), "yyyy-MM");

        MonthIncomeStat shMonth = monthIncomeStat(POOL_SHAREHOLDER, monthStart);
        MonthIncomeStat cfMonth = monthIncomeStat(POOL_COFOUNDER, monthStart);
        BigDecimal shTransferred = sumMonthTransferOut(POOL_SHAREHOLDER, periodMonth);
        BigDecimal cfTransferred = sumMonthTransferOut(POOL_COFOUNDER, periodMonth);

        result.setMonthShareholderIncomeCount(shMonth.count);
        result.setMonthShareholderIncomeAmount(shMonth.amount);
        result.setMonthShareholderTransferable(shMonth.amount.subtract(shTransferred).max(BigDecimal.ZERO));
        result.setMonthCofounderIncomeCount(cfMonth.count);
        result.setMonthCofounderIncomeAmount(cfMonth.amount);
        result.setMonthCofounderTransferable(cfMonth.amount.subtract(cfTransferred).max(BigDecimal.ZERO));

        List<FinanceDividendDistribution> pending = financeDividendDistributionMapper.selectList(
                new LambdaQueryWrapper<FinanceDividendDistribution>().eq(FinanceDividendDistribution::getStatus, "pending"));
        result.setPendingDistributionCount((long) pending.size());
        result.setPendingDistributionAmount(pending.stream()
                .map(d -> ObjectUtil.defaultIfNull(d.getAmount(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        return result;
    }

    /**
     * 分红池划拨：只能从本月股东/联创池转到基金池，且不超过本月可划拨余额。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transfer(FinanceDividendPoolTransferParam param) {
        String fromType = param.getFromPoolType();
        if (!POOL_SHAREHOLDER.equals(fromType) && !POOL_COFOUNDER.equals(fromType)) {
            throw new CommonException("只能从本月股东池或联创池划拨至基金池");
        }
        BigDecimal amount = param.getAmount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("划拨金额必须大于0");
        }

        String periodMonth = DateUtil.format(new Date(), "yyyy-MM");
        Date monthStart = DateUtil.beginOfMonth(new Date());
        MonthIncomeStat monthStat = monthIncomeStat(fromType, monthStart);
        BigDecimal monthTransferred = sumMonthTransferOut(fromType, periodMonth);
        BigDecimal transferable = monthStat.amount.subtract(monthTransferred);
        if (amount.compareTo(transferable) > 0) {
            throw new CommonException("本月可划拨余额不足，当前可划拨：¥" + transferable);
        }

        FinanceDividendPool fromPool = requirePoolByNo(POOL_SHAREHOLDER.equals(fromType) ? POOL_NO_SHAREHOLDER : POOL_NO_COFOUNDER);
        FinanceDividendPool fundPool = requirePoolByNo(POOL_NO_FUND);
        if (!"open".equals(fromPool.getStatus()) || !"open".equals(fundPool.getStatus())) {
            throw new CommonException("资金池未开放，无法划拨");
        }

        SaBaseLoginUser loginUser = StpLoginUserUtil.getLoginUser();
        FinanceDividendPoolTransfer transfer = new FinanceDividendPoolTransfer();
        transfer.setId(IdWorker.getId());
        transfer.setTenantId("-1");
        transfer.setTransferNo("TR" + DateUtil.format(new Date(), "yyyyMMddHHmmss") + String.valueOf(IdWorker.getId()).substring(14));
        transfer.setPeriodMonth(periodMonth);
        transfer.setFromPoolType(fromType);
        transfer.setFromPoolId(fromPool.getId());
        transfer.setToPoolType(POOL_FUND);
        transfer.setToPoolId(fundPool.getId());
        transfer.setAmount(amount);
        transfer.setStatus("success");
        transfer.setRemark(param.getRemark());
        transfer.setOperatorId(loginUser.getId());
        transfer.setOperatorName(loginUser.getName());
        financeDividendPoolTransferMapper.insert(transfer);

        fromPool.setTransferredOutAmount(ObjectUtil.defaultIfNull(fromPool.getTransferredOutAmount(), BigDecimal.ZERO).add(amount));
        fundPool.setTransferredInAmount(ObjectUtil.defaultIfNull(fundPool.getTransferredInAmount(), BigDecimal.ZERO).add(amount));
        financeDividendPoolMapper.updateById(fromPool);
        financeDividendPoolMapper.updateById(fundPool);
    }

    @Override
    public Page<FinanceDividendPoolTransferView> transferPage(FinanceDividendPoolTransferPageParam pageParam) {
        QueryWrapper<FinanceDividendPoolTransfer> qw = buildTransferWrapper(pageParam);
        Page<FinanceDividendPoolTransfer> page = financeDividendPoolTransferMapper.selectPage(CommonPageRequest.defaultPage(), qw);
        Page<FinanceDividendPoolTransferView> viewPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        viewPage.setRecords(page.getRecords().stream().map(t -> toTransferView(t, fundPoolName())).collect(Collectors.toList()));
        return viewPage;
    }

    @Override
    public void transferExport(FinanceDividendPoolTransferPageParam pageParam, HttpServletResponse response) throws IOException {
        QueryWrapper<FinanceDividendPoolTransfer> qw = buildTransferWrapper(pageParam);
        qw.last("LIMIT 5000");
        List<FinanceDividendPoolTransfer> list = financeDividendPoolTransferMapper.selectList(qw);
        if (ObjectUtil.isEmpty(list)) {
            throw new CommonException("没有可导出的数据");
        }
        String fundName = fundPoolName();
        List<FinanceDividendPoolTransferExportRow> rows = list.stream().map(t -> {
            FinanceDividendPoolTransferView view = toTransferView(t, fundName);
            FinanceDividendPoolTransferExportRow row = new FinanceDividendPoolTransferExportRow();
            row.setId(view.getId());
            row.setTransferNo(view.getTransferNo());
            row.setPeriodMonth(view.getPeriodMonth());
            row.setFromPoolTypeName(view.getFromPoolTypeName());
            row.setToPoolName(view.getToPoolName());
            row.setAmount(view.getAmount());
            row.setOperatorName(view.getOperatorName());
            row.setRemark(view.getRemark());
            row.setCreateTime(view.getCreateTime());
            return row;
        }).collect(Collectors.toList());

        File tempFile = null;
        try {
            String fileName = "基金池划拨记录_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
            tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
            EasyExcel.write(tempFile.getPath(), FinanceDividendPoolTransferExportRow.class).sheet("基金池划拨记录").doWrite(rows);
            CommonDownloadUtil.download(tempFile, response);
        } catch (Exception e) {
            log.error(">>> 基金池划拨记录导出失败：", e);
            CommonResponseUtil.renderError(response, "基金池划拨记录导出失败");
        } finally {
            FileUtil.del(tempFile);
        }
    }

    @Override
    public Page<FinanceDividendPoolView> poolPage(FinanceDividendPoolPageParam pageParam) {
        QueryWrapper<FinanceDividendPool> qw = buildPoolWrapper(pageParam);
        Page<FinanceDividendPool> page = financeDividendPoolMapper.selectPage(CommonPageRequest.defaultPage(), qw);
        Page<FinanceDividendPoolView> viewPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        viewPage.setRecords(page.getRecords().stream().map(this::toPoolView).collect(Collectors.toList()));
        return viewPage;
    }

    @Override
    public void poolExport(FinanceDividendPoolPageParam pageParam, HttpServletResponse response) throws IOException {
        QueryWrapper<FinanceDividendPool> qw = buildPoolWrapper(pageParam);
        qw.last("LIMIT 5000");
        List<FinanceDividendPool> list = financeDividendPoolMapper.selectList(qw);
        if (ObjectUtil.isEmpty(list)) {
            throw new CommonException("没有可导出的数据");
        }
        List<FinanceDividendPoolExportRow> rows = list.stream().map(pool -> {
            FinanceDividendPoolView view = toPoolView(pool);
            FinanceDividendPoolExportRow row = new FinanceDividendPoolExportRow();
            row.setId(view.getId());
            row.setPoolNo(view.getPoolNo());
            row.setPoolName(view.getPoolName());
            row.setPoolTypeName(view.getPoolTypeName());
            row.setPeriodLabel(view.getPeriodLabel());
            row.setTotalAmount(view.getTotalAmount());
            row.setDistributedAmount(view.getDistributedAmount());
            row.setAvailableAmount(view.getAvailableAmount());
            row.setStatus("open".equals(view.getStatus()) ? "开放" : "已关闭");
            row.setCreateTime(view.getCreateTime());
            return row;
        }).collect(Collectors.toList());

        File tempFile = null;
        try {
            String fileName = "分红资金池_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
            tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
            EasyExcel.write(tempFile.getPath(), FinanceDividendPoolExportRow.class).sheet("分红资金池").doWrite(rows);
            CommonDownloadUtil.download(tempFile, response);
        } catch (Exception e) {
            log.error(">>> 分红资金池导出失败：", e);
            CommonResponseUtil.renderError(response, "分红资金池导出失败");
        } finally {
            FileUtil.del(tempFile);
        }
    }

    @Override
    public Page<FinanceDividendPoolIncomeView> incomePage(FinanceDividendPoolIncomePageParam pageParam) {
        List<FinanceDividendPoolIncomeView> all = listMonthlyIncomeViews(pageParam);
        Page<?> req = CommonPageRequest.defaultPage();
        long current = req.getCurrent();
        long size = req.getSize();
        int from = (int) Math.max(0, (current - 1) * size);
        int to = (int) Math.min(all.size(), from + size);
        List<FinanceDividendPoolIncomeView> pageRecords = from >= all.size()
                ? List.of()
                : all.subList(from, to);
        Page<FinanceDividendPoolIncomeView> viewPage = new Page<>(current, size, all.size());
        viewPage.setRecords(pageRecords);
        return viewPage;
    }

    @Override
    public void incomeExport(FinanceDividendPoolIncomePageParam pageParam, HttpServletResponse response) throws IOException {
        List<FinanceDividendPoolIncomeView> all = listMonthlyIncomeViews(pageParam);
        if (ObjectUtil.isEmpty(all)) {
            throw new CommonException("没有可导出的数据");
        }
        List<FinanceDividendPoolIncomeExportRow> rows = all.stream().map(view -> {
            FinanceDividendPoolIncomeExportRow row = new FinanceDividendPoolIncomeExportRow();
            row.setPeriodMonth(view.getPeriodMonth());
            row.setOrderCount(view.getOrderCount());
            row.setTotalAmount(view.getTotalAmount());
            row.setBalanceAmount(view.getBalanceAmount());
            row.setWechatAmount(view.getWechatAmount());
            row.setAlipayAmount(view.getAlipayAmount());
            row.setThirdPartyAmount(view.getThirdPartyAmount());
            row.setPointsAmount(view.getPointsAmount());
            return row;
        }).collect(Collectors.toList());

        File tempFile = null;
        try {
            String fileName = "订单入账月度汇总_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
            tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
            EasyExcel.write(tempFile.getPath(), FinanceDividendPoolIncomeExportRow.class).sheet("订单入账月度汇总").doWrite(rows);
            CommonDownloadUtil.download(tempFile, response);
        } catch (Exception e) {
            log.error(">>> 订单入账月度汇总导出失败：", e);
            CommonResponseUtil.renderError(response, "订单入账月度汇总导出失败");
        } finally {
            FileUtil.del(tempFile);
        }
    }

    @Override
    public Page<FinanceDividendPoolIncomeLedgerView> incomeLedgerPage(FinanceDividendPoolIncomeLedgerPageParam pageParam) {
        QueryWrapper<FinanceDividendPoolIncome> qw = buildIncomeLedgerWrapper(pageParam);
        Page<FinanceDividendPoolIncome> page = financeDividendPoolIncomeMapper.selectPage(CommonPageRequest.defaultPage(), qw);
        Page<FinanceDividendPoolIncomeLedgerView> viewPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        viewPage.setRecords(page.getRecords().stream().map(this::toIncomeLedgerView).collect(Collectors.toList()));
        return viewPage;
    }

    @Override
    public void incomeLedgerExport(FinanceDividendPoolIncomeLedgerPageParam pageParam, HttpServletResponse response) throws IOException {
        QueryWrapper<FinanceDividendPoolIncome> qw = buildIncomeLedgerWrapper(pageParam);
        qw.last("LIMIT 5000");
        List<FinanceDividendPoolIncome> list = financeDividendPoolIncomeMapper.selectList(qw);
        if (ObjectUtil.isEmpty(list)) {
            throw new CommonException("没有可导出的数据");
        }
        List<FinanceDividendPoolIncomeLedgerExportRow> rows = list.stream().map(income -> {
            FinanceDividendPoolIncomeLedgerView view = toIncomeLedgerView(income);
            FinanceDividendPoolIncomeLedgerExportRow row = new FinanceDividendPoolIncomeLedgerExportRow();
            row.setId(view.getId());
            row.setPoolTypeName(view.getPoolTypeName());
            row.setOrderNo(view.getOrderNo());
            row.setProductName(view.getProductName());
            row.setQuantity(view.getQuantity());
            row.setPerUnitAmount(view.getPerUnitAmount());
            row.setIncomeAmount(view.getIncomeAmount());
            row.setBeneficiaryCount(view.getBeneficiaryCount());
            row.setStatusName(view.getStatusName());
            row.setRemark(view.getRemark());
            row.setCreateTime(view.getCreateTime());
            return row;
        }).collect(Collectors.toList());

        File tempFile = null;
        try {
            String fileName = "分红池入账流水_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
            tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
            EasyExcel.write(tempFile.getPath(), FinanceDividendPoolIncomeLedgerExportRow.class).sheet("分红池入账流水").doWrite(rows);
            CommonDownloadUtil.download(tempFile, response);
        } catch (Exception e) {
            log.error(">>> 分红池入账流水导出失败：", e);
            CommonResponseUtil.renderError(response, "分红池入账流水导出失败");
        } finally {
            FileUtil.del(tempFile);
        }
    }

    @Override
    public Page<FinanceDividendDistributionView> distributionPage(FinanceDividendDistributionPageParam pageParam) {
        QueryWrapper<FinanceDividendDistribution> qw = buildDistributionWrapper(pageParam);
        qw.lambda().orderByDesc(FinanceDividendDistribution::getCreateTime);
        Page<FinanceDividendDistribution> page = financeDividendDistributionMapper.selectPage(CommonPageRequest.defaultPage(), qw);
        Map<Long, FinanceDividendPool> poolMap = financeDividendPoolMapper.selectList(new LambdaQueryWrapper<>()).stream()
                .collect(Collectors.toMap(FinanceDividendPool::getId, p -> p, (a, b) -> a));
        Map<Long, Integer> cidMap = memberProfileApi.mapCidByLongIds(page.getRecords().stream()
                .map(FinanceDividendDistribution::getUserId)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList()));
        Page<FinanceDividendDistributionView> viewPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        viewPage.setRecords(page.getRecords().stream()
                .map(d -> toDistributionView(d, poolMap.get(d.getPoolId()), cidMap.get(d.getUserId())))
                .collect(Collectors.toList()));
        return viewPage;
    }

    @Override
    public void distributionExport(FinanceDividendDistributionPageParam pageParam, HttpServletResponse response) throws IOException {
        QueryWrapper<FinanceDividendDistribution> qw = buildDistributionWrapper(pageParam);
        qw.lambda().orderByDesc(FinanceDividendDistribution::getCreateTime);
        qw.last("LIMIT 5000");
        List<FinanceDividendDistribution> list = financeDividendDistributionMapper.selectList(qw);
        if (ObjectUtil.isEmpty(list)) {
            throw new CommonException("没有可导出的数据");
        }
        Map<Long, FinanceDividendPool> poolMap = financeDividendPoolMapper.selectList(new LambdaQueryWrapper<>()).stream()
                .collect(Collectors.toMap(FinanceDividendPool::getId, p -> p, (a, b) -> a));
        Map<Long, Integer> cidMap = memberProfileApi.mapCidByLongIds(list.stream()
                .map(FinanceDividendDistribution::getUserId)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList()));
        List<FinanceDividendDistributionExportRow> rows = list.stream().map(d -> {
            FinanceDividendDistributionView view = toDistributionView(d, poolMap.get(d.getPoolId()), cidMap.get(d.getUserId()));
            FinanceDividendDistributionExportRow row = new FinanceDividendDistributionExportRow();
            row.setId(view.getId());
            row.setPeriodMonth(view.getPeriodMonth());
            row.setPayTime(view.getPayTime());
            row.setPoolName(view.getPoolName());
            row.setPoolTypeName(view.getPoolTypeName());
            row.setBeneficiaryName(view.getBeneficiaryName());
            row.setRoleName(view.getRoleName());
            row.setCid(view.getCid());
            row.setUserName(view.getUserName());
            row.setAmount(view.getAmount());
            row.setTeamWeightScore(view.getTeamWeightScore());
            row.setDirectWeightScore(view.getDirectWeightScore());
            row.setWeightRatio(view.getWeightRatio());
            row.setBatchNo(view.getBatchNo());
            row.setStatus("paid".equals(view.getStatus()) ? "已发放" : "待发放");
            row.setRemark(view.getRemark());
            row.setCreateTime(view.getCreateTime());
            return row;
        }).collect(Collectors.toList());

        File tempFile = null;
        try {
            String fileName = "股东联创分红发放_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
            tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
            EasyExcel.write(tempFile.getPath(), FinanceDividendDistributionExportRow.class).sheet("股东联创分红发放").doWrite(rows);
            CommonDownloadUtil.download(tempFile, response);
        } catch (Exception e) {
            log.error(">>> 股东联创分红发放导出失败：", e);
            CommonResponseUtil.renderError(response, "股东联创分红发放导出失败");
        } finally {
            FileUtil.del(tempFile);
        }
    }

    /**
     * 分页与导出共用的划拨记录查询条件。
     */
    private QueryWrapper<FinanceDividendPoolTransfer> buildTransferWrapper(FinanceDividendPoolTransferPageParam pageParam) {
        QueryWrapper<FinanceDividendPoolTransfer> qw = new QueryWrapper<FinanceDividendPoolTransfer>().checkSqlInjection();
        if (StrUtil.isNotBlank(pageParam.getFromPoolType())) {
            qw.lambda().eq(FinanceDividendPoolTransfer::getFromPoolType, pageParam.getFromPoolType());
        }
        if (StrUtil.isNotBlank(pageParam.getPeriodMonth())) {
            qw.lambda().eq(FinanceDividendPoolTransfer::getPeriodMonth, pageParam.getPeriodMonth());
        }
        if (StrUtil.isNotBlank(pageParam.getTransferNo())) {
            qw.lambda().like(FinanceDividendPoolTransfer::getTransferNo, pageParam.getTransferNo());
        }
        if (StrUtil.isNotBlank(pageParam.getCreateTimeStart())) {
            qw.lambda().ge(FinanceDividendPoolTransfer::getCreateTime, pageParam.getCreateTimeStart());
        }
        if (StrUtil.isNotBlank(pageParam.getCreateTimeEnd())) {
            qw.lambda().le(FinanceDividendPoolTransfer::getCreateTime, pageParam.getCreateTimeEnd());
        }
        qw.lambda().orderByDesc(FinanceDividendPoolTransfer::getCreateTime);
        return qw;
    }

    /**
     * 分页与导出共用的资金池查询条件。
     */
    private QueryWrapper<FinanceDividendPool> buildPoolWrapper(FinanceDividendPoolPageParam pageParam) {
        QueryWrapper<FinanceDividendPool> qw = new QueryWrapper<FinanceDividendPool>().checkSqlInjection();
        if (StrUtil.isNotBlank(pageParam.getPoolType())) {
            qw.lambda().eq(FinanceDividendPool::getPoolType, pageParam.getPoolType());
        }
        if (StrUtil.isNotBlank(pageParam.getStatus())) {
            qw.lambda().eq(FinanceDividendPool::getStatus, pageParam.getStatus());
        }
        qw.lambda().orderByAsc(FinanceDividendPool::getPoolType).orderByDesc(FinanceDividendPool::getCreateTime);
        return qw;
    }

    /**
     * 订单入账月度汇总：全量拉取后按统计月内存过滤（与页面口径一致）。
     */
    private List<FinanceDividendPoolIncomeView> listMonthlyIncomeViews(FinanceDividendPoolIncomePageParam pageParam) {
        List<Map<String, Object>> rows = orderApi.listPaidIncomeMonthly();
        String periodFilter = StrUtil.trimToNull(pageParam.getPeriodMonth());
        return rows.stream()
                .map(this::toMonthlyIncomeView)
                .filter(v -> periodFilter == null || periodFilter.equals(v.getPeriodMonth()))
                .collect(Collectors.toList());
    }

    /**
     * 分页与导出共用的入账流水查询条件。
     */
    private QueryWrapper<FinanceDividendPoolIncome> buildIncomeLedgerWrapper(FinanceDividendPoolIncomeLedgerPageParam pageParam) {
        QueryWrapper<FinanceDividendPoolIncome> qw = new QueryWrapper<FinanceDividendPoolIncome>().checkSqlInjection();
        if (StrUtil.isNotBlank(pageParam.getPoolType())) {
            qw.lambda().eq(FinanceDividendPoolIncome::getPoolType, pageParam.getPoolType());
        }
        if (StrUtil.isNotBlank(pageParam.getOrderNo())) {
            qw.lambda().like(FinanceDividendPoolIncome::getOrderNo, pageParam.getOrderNo());
        }
        if (StrUtil.isNotBlank(pageParam.getStatus())) {
            qw.lambda().eq(FinanceDividendPoolIncome::getStatus, pageParam.getStatus());
        }
        if (StrUtil.isNotBlank(pageParam.getPeriodMonth())) {
            String periodMonth = pageParam.getPeriodMonth().trim();
            if (!periodMonth.matches("\\d{4}-\\d{2}")) {
                throw new CommonException("月份格式应为 YYYY-MM");
            }
            Date month = DateUtil.parse(periodMonth, "yyyy-MM");
            qw.lambda().ge(FinanceDividendPoolIncome::getCreateTime, DateUtil.beginOfMonth(month));
            qw.lambda().le(FinanceDividendPoolIncome::getCreateTime, DateUtil.endOfMonth(month));
        }
        if (StrUtil.isNotBlank(pageParam.getCreateTimeStart())) {
            qw.lambda().ge(FinanceDividendPoolIncome::getCreateTime, pageParam.getCreateTimeStart());
        }
        if (StrUtil.isNotBlank(pageParam.getCreateTimeEnd())) {
            qw.lambda().le(FinanceDividendPoolIncome::getCreateTime, pageParam.getCreateTimeEnd());
        }
        qw.lambda().orderByDesc(FinanceDividendPoolIncome::getCreateTime);
        return qw;
    }

    /**
     * 分页与导出共用的发放记录查询条件（含池类型反查池ID）。
     */
    private QueryWrapper<FinanceDividendDistribution> buildDistributionWrapper(FinanceDividendDistributionPageParam pageParam) {
        QueryWrapper<FinanceDividendDistribution> qw = new QueryWrapper<FinanceDividendDistribution>().checkSqlInjection();
        if (pageParam.getPoolId() != null) {
            qw.lambda().eq(FinanceDividendDistribution::getPoolId, pageParam.getPoolId());
        }
        if (StrUtil.isNotBlank(pageParam.getPeriodMonth())) {
            qw.lambda().eq(FinanceDividendDistribution::getPeriodMonth, pageParam.getPeriodMonth());
        }
        if (StrUtil.isNotBlank(pageParam.getBatchNo())) {
            qw.lambda().like(FinanceDividendDistribution::getBatchNo, pageParam.getBatchNo());
        }
        if (StrUtil.isNotBlank(pageParam.getBeneficiaryCode())) {
            qw.lambda().eq(FinanceDividendDistribution::getBeneficiaryCode, pageParam.getBeneficiaryCode());
        }
        if (StrUtil.isNotBlank(pageParam.getStatus())) {
            qw.lambda().eq(FinanceDividendDistribution::getStatus, pageParam.getStatus());
        }
        if (pageParam.getUserId() != null) {
            qw.lambda().eq(FinanceDividendDistribution::getUserId,
                    memberProfileApi.resolveForFilterLong(pageParam.getUserId()));
        }
        if (StrUtil.isNotBlank(pageParam.getCreateTimeStart())) {
            qw.lambda().ge(FinanceDividendDistribution::getCreateTime, pageParam.getCreateTimeStart());
        }
        if (StrUtil.isNotBlank(pageParam.getCreateTimeEnd())) {
            qw.lambda().le(FinanceDividendDistribution::getCreateTime, pageParam.getCreateTimeEnd());
        }
        if (StrUtil.isNotBlank(pageParam.getPoolType())) {
            List<Long> poolIds = financeDividendPoolMapper.selectList(new LambdaQueryWrapper<FinanceDividendPool>()
                            .eq(FinanceDividendPool::getPoolType, pageParam.getPoolType()))
                    .stream().map(FinanceDividendPool::getId).collect(Collectors.toList());
            if (poolIds.isEmpty()) {
                qw.apply("1=0");
            } else {
                qw.lambda().in(FinanceDividendDistribution::getPoolId, poolIds);
            }
        }
        return qw;
    }

    /**
     * 基金池名称（划拨记录目标池展示）。
     */
    private String fundPoolName() {
        FinanceDividendPool fundPool = financeDividendPoolMapper.selectOne(
                new LambdaQueryWrapper<FinanceDividendPool>().eq(FinanceDividendPool::getPoolNo, POOL_NO_FUND).last("LIMIT 1"));
        return fundPool != null ? fundPool.getPoolName() : "基金池";
    }

    private FinanceDividendPool findPoolByNo(String poolNo) {
        return financeDividendPoolMapper.selectOne(
                new LambdaQueryWrapper<FinanceDividendPool>().eq(FinanceDividendPool::getPoolNo, poolNo).last("LIMIT 1"));
    }

    private FinanceDividendPool requirePoolByNo(String poolNo) {
        FinanceDividendPool pool = findPoolByNo(poolNo);
        if (pool == null) {
            throw new CommonException("资金池不存在：" + poolNo);
        }
        return pool;
    }

    private FinanceDividendPoolIncomeLedgerView toIncomeLedgerView(FinanceDividendPoolIncome income) {
        FinanceDividendPoolIncomeLedgerView view = BeanUtil.copyProperties(income, FinanceDividendPoolIncomeLedgerView.class);
        view.setPoolTypeName(poolTypeName(income.getPoolType()));
        view.setStatusName("recorded".equals(income.getStatus()) ? "已入账"
                : "REVERSED".equals(income.getStatus()) ? "已回冲" : income.getStatus());
        return view;
    }

    private FinanceDividendPoolIncomeView toMonthlyIncomeView(Map<String, Object> row) {
        FinanceDividendPoolIncomeView view = new FinanceDividendPoolIncomeView();
        String period = firstStr(row, "periodMonth", "periodmonth");
        view.setId(period);
        view.setPeriodMonth(period);
        view.setOrderCount(firstLong(row, "orderCount", "ordercount"));
        view.setTotalAmount(firstDecimal(row, "totalAmount", "totalamount"));
        view.setBalanceAmount(firstDecimal(row, "balanceAmount", "balanceamount"));
        view.setWechatAmount(firstDecimal(row, "wechatAmount", "wechatamount"));
        view.setAlipayAmount(firstDecimal(row, "alipayAmount", "alipayamount"));
        view.setThirdPartyAmount(firstDecimal(row, "thirdPartyAmount", "thirdpartyamount"));
        view.setPointsAmount(firstDecimal(row, "pointsAmount", "pointsamount"));
        return view;
    }

    private Object first(Map<String, Object> row, String... keys) {
        for (String key : keys) {
            if (row.containsKey(key) && row.get(key) != null) {
                return row.get(key);
            }
        }
        for (Map.Entry<String, Object> e : row.entrySet()) {
            for (String key : keys) {
                if (e.getKey() != null && e.getKey().equalsIgnoreCase(key) && e.getValue() != null) {
                    return e.getValue();
                }
            }
        }
        return null;
    }

    private String firstStr(Map<String, Object> row, String... keys) {
        return strVal(first(row, keys));
    }

    private Long firstLong(Map<String, Object> row, String... keys) {
        return longVal(first(row, keys));
    }

    private BigDecimal firstDecimal(Map<String, Object> row, String... keys) {
        return decimalVal(first(row, keys));
    }

    private String strVal(Object v) {
        return v == null ? null : String.valueOf(v);
    }

    private Long longVal(Object v) {
        if (v == null) {
            return 0L;
        }
        if (v instanceof Number n) {
            return n.longValue();
        }
        return Long.parseLong(String.valueOf(v));
    }

    private BigDecimal decimalVal(Object v) {
        if (v == null) {
            return BigDecimal.ZERO;
        }
        if (v instanceof BigDecimal bd) {
            return bd;
        }
        if (v instanceof Number n) {
            return BigDecimal.valueOf(n.doubleValue());
        }
        return new BigDecimal(String.valueOf(v));
    }

    private BigDecimal sumPoolTotalByType(String poolType) {
        List<FinanceDividendPool> pools = financeDividendPoolMapper.selectList(
                new LambdaQueryWrapper<FinanceDividendPool>().eq(FinanceDividendPool::getPoolType, poolType));
        return pools.stream().map(p -> ObjectUtil.defaultIfNull(p.getTotalAmount(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumBalanceByType(String poolType) {
        List<FinanceDividendPool> pools = financeDividendPoolMapper.selectList(
                new LambdaQueryWrapper<FinanceDividendPool>().eq(FinanceDividendPool::getPoolType, poolType));
        return pools.stream().map(this::poolAvailable).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumDistributedByType(String poolType) {
        List<Long> poolIds = financeDividendPoolMapper.selectList(new LambdaQueryWrapper<FinanceDividendPool>()
                        .eq(FinanceDividendPool::getPoolType, poolType))
                .stream().map(FinanceDividendPool::getId).collect(Collectors.toList());
        if (poolIds.isEmpty()) {
            return BigDecimal.ZERO;
        }
        List<FinanceDividendDistribution> list = financeDividendDistributionMapper.selectList(
                new LambdaQueryWrapper<FinanceDividendDistribution>().in(FinanceDividendDistribution::getPoolId, poolIds));
        return list.stream().map(d -> ObjectUtil.defaultIfNull(d.getAmount(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private MonthIncomeStat monthIncomeStat(String poolType, Date monthStart) {
        List<FinanceDividendPoolIncome> list = financeDividendPoolIncomeMapper.selectList(
                new LambdaQueryWrapper<FinanceDividendPoolIncome>()
                        .eq(FinanceDividendPoolIncome::getPoolType, poolType)
                        .ge(FinanceDividendPoolIncome::getCreateTime, monthStart));
        BigDecimal amount = list.stream()
                .map(i -> ObjectUtil.defaultIfNull(i.getIncomeAmount(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new MonthIncomeStat((long) list.size(), amount);
    }

    private BigDecimal sumMonthTransferOut(String fromPoolType, String periodMonth) {
        List<FinanceDividendPoolTransfer> list = financeDividendPoolTransferMapper.selectList(
                new LambdaQueryWrapper<FinanceDividendPoolTransfer>()
                        .eq(FinanceDividendPoolTransfer::getFromPoolType, fromPoolType)
                        .eq(FinanceDividendPoolTransfer::getPeriodMonth, periodMonth)
                        .eq(FinanceDividendPoolTransfer::getStatus, "success"));
        return list.stream().map(t -> ObjectUtil.defaultIfNull(t.getAmount(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal poolAvailable(FinanceDividendPool pool) {
        if (POOL_FUND.equals(pool.getPoolType())) {
            return ObjectUtil.defaultIfNull(pool.getTransferredInAmount(), BigDecimal.ZERO);
        }
        BigDecimal total = ObjectUtil.defaultIfNull(pool.getTotalAmount(), BigDecimal.ZERO);
        BigDecimal distributed = ObjectUtil.defaultIfNull(pool.getDistributedAmount(), BigDecimal.ZERO);
        BigDecimal transferredOut = ObjectUtil.defaultIfNull(pool.getTransferredOutAmount(), BigDecimal.ZERO);
        return total.subtract(distributed).subtract(transferredOut);
    }

    private FinanceDividendPoolView toPoolView(FinanceDividendPool pool) {
        FinanceDividendPoolView view = BeanUtil.copyProperties(pool, FinanceDividendPoolView.class);
        view.setPoolTypeName(poolTypeName(pool.getPoolType()));
        view.setAvailableAmount(poolAvailable(pool));
        return view;
    }

    private FinanceDividendDistributionView toDistributionView(FinanceDividendDistribution dist, FinanceDividendPool pool,
                                                               Integer cid) {
        FinanceDividendDistributionView view = BeanUtil.copyProperties(dist, FinanceDividendDistributionView.class);
        if (pool != null) {
            view.setPoolName(pool.getPoolName());
            view.setPoolType(pool.getPoolType());
            view.setPoolTypeName(poolTypeName(pool.getPoolType()));
        }
        view.setBeneficiaryName(beneficiaryName(dist.getBeneficiaryCode()));
        view.setCid(cid);
        return view;
    }

    private FinanceDividendPoolTransferView toTransferView(FinanceDividendPoolTransfer transfer, String fundName) {
        FinanceDividendPoolTransferView view = BeanUtil.copyProperties(transfer, FinanceDividendPoolTransferView.class);
        view.setFromPoolTypeName(poolTypeName(transfer.getFromPoolType()));
        view.setToPoolName(fundName);
        return view;
    }

    private String poolTypeName(String poolType) {
        if (POOL_COFOUNDER.equals(poolType)) {
            return "联创分红池";
        }
        if (POOL_SHAREHOLDER.equals(poolType)) {
            return "股东分红池";
        }
        if (POOL_FUND.equals(poolType)) {
            return "基金池";
        }
        return poolType;
    }

    private String beneficiaryName(String code) {
        if (POOL_COFOUNDER.equals(code)) {
            return "联创会员";
        }
        if (POOL_SHAREHOLDER.equals(code)) {
            return "股东";
        }
        return code;
    }

    private static class MonthIncomeStat {
        private final Long count;
        private final BigDecimal amount;

        private MonthIncomeStat(Long count, BigDecimal amount) {
            this.count = count;
            this.amount = amount;
        }
    }
}

