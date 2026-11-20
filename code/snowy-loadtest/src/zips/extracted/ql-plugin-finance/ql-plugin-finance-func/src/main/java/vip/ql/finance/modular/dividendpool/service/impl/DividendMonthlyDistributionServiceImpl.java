/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.biz.modular.investment.mapper.BizRoleMapper;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.finance.modular.dividendpool.entity.FinanceDividendDistributionBatch;
import vip.ql.finance.modular.dividendpool.entity.FinanceDividendPerfDetail;
import vip.ql.finance.modular.dividendpool.entity.FinanceDividendPerfMonthly;
import vip.ql.finance.modular.dividendpool.entity.FinanceDividendWeightConfig;
import vip.ql.finance.modular.dividendpool.mapper.FinanceDividendDistributionBatchMapper;
import vip.ql.finance.modular.dividendpool.mapper.FinanceDividendPerfDetailMapper;
import vip.ql.finance.modular.dividendpool.mapper.FinanceDividendPerfMonthlyMapper;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendDistributionConfirmParam;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendMonthlyRunParam;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendPerfMonthlyPageParam;
import vip.ql.finance.modular.dividendpool.result.FinanceDividendMonthlyRunResult;
import vip.ql.finance.modular.dividendpool.service.DividendMonthlyDistributionService;
import vip.ql.finance.modular.dividendpool.service.FinanceDividendWeightService;
import vip.ql.finance.modular.dividendpool.entity.FinanceDividendDistribution;
import vip.ql.finance.modular.dividendpool.entity.FinanceDividendPool;
import vip.ql.finance.modular.dividendpool.mapper.FinanceDividendDistributionMapper;
import vip.ql.finance.modular.dividendpool.mapper.FinanceDividendPoolMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DividendMonthlyDistribution服务实现
 *
 * @author lyq
 */
@Slf4j
@Service
public class DividendMonthlyDistributionServiceImpl implements DividendMonthlyDistributionService {

    private static final Long SHAREHOLDER_TYPE_ID = 2067200100000000001L;
    private static final Long COFOUNDER_TYPE_ID = 2067200100000000002L;
    private static final String POOL_NO_SHAREHOLDER = "DP-SHAREHOLDER";
    private static final String POOL_NO_COFOUNDER = "DP-COFOUNDER";

    @Resource
    private FinanceDividendPerfDetailMapper perfDetailMapper;
    @Resource
    private FinanceDividendPerfMonthlyMapper perfMonthlyMapper;
    @Resource
    private FinanceDividendDistributionBatchMapper batchMapper;
    @Resource
    private FinanceDividendDistributionMapper distributionMapper;
    @Resource
    private FinanceDividendPoolMapper financeDividendPoolMapper;
    @Resource
    private BizRoleMapper bizRoleMapper;
    @Resource
    private FinanceDividendWeightService weightService;

    /**
     * 月度分红：按权重拆池额生成待发放；无业绩则跳过并把池额留给下月。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public FinanceDividendMonthlyRunResult runMonthly(FinanceDividendMonthlyRunParam param) {
        String periodMonth = StrUtil.blankToDefault(param.getPeriodMonth(),
                DateUtil.format(DateUtil.offsetMonth(new Date(), -1), "yyyy-MM"));
        String poolType = param.getPoolType();
        boolean dryRun = Boolean.TRUE.equals(param.getDryRun());

        FinanceDividendMonthlyRunResult result = new FinanceDividendMonthlyRunResult();
        result.setPeriodMonth(periodMonth);
        result.setPoolType(poolType);

        if (!dryRun) {
            FinanceDividendDistributionBatch existing = batchMapper.selectOne(new LambdaQueryWrapper<FinanceDividendDistributionBatch>()
                    .eq(FinanceDividendDistributionBatch::getPeriodMonth, periodMonth)
                    .eq(FinanceDividendDistributionBatch::getPoolType, poolType)
                    .last("LIMIT 1"));
            if (existing != null) {
                if ("skipped".equals(existing.getStatus())) {
                    // 上次因无业绩跳过，允许本月重跑
                    batchMapper.deleteById(existing.getId());
                } else {
                    throw new CommonException("该月{}池已生成发放批次，请勿重复执行", periodMonth);
                }
            }
        }

        FinanceDividendWeightConfig weight = weightService.requireEnabled(poolType);
        FinanceDividendPool pool = requirePool(poolType);
        BigDecimal poolAmount = poolAvailable(pool);
        if (poolAmount.compareTo(BigDecimal.ZERO) <= 0) {
            result.setStatus("skipped");
            result.setMessage("可发放池额为零，跳过");
            return result;
        }

        Long typeId = "shareholder".equals(poolType) ? SHAREHOLDER_TYPE_ID : COFOUNDER_TYPE_ID;
        List<BizRole> activeRoles = bizRoleMapper.selectList(new LambdaQueryWrapper<BizRole>()
                .eq(BizRole::getTypeId, typeId)
                .eq(BizRole::getStatus, "active"));

        Map<Long, PerfAgg> aggMap = aggregatePerf(periodMonth, poolType, activeRoles);
        List<FinanceDividendPerfMonthly> monthlyRows = buildMonthlyRows(periodMonth, poolType, activeRoles, aggMap, weight);

        BigDecimal totalWeight = monthlyRows.stream()
                .map(FinanceDividendPerfMonthly::getTotalWeightScore)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalWeight.compareTo(BigDecimal.ZERO) <= 0) {
            result.setStatus("skipped");
            result.setPoolAmount(poolAmount);
            result.setTotalWeightScore(BigDecimal.ZERO);
            result.setMessage("本月无有效业绩，池额滚入下月，不生成发放记录");
            if (!dryRun) {
                saveSkippedBatch(periodMonth, poolType, pool, poolAmount);
            }
            return result;
        }

        assignDividendAmounts(monthlyRows, poolAmount, totalWeight);
        fillPreview(result, monthlyRows, poolAmount, totalWeight);

        if (dryRun) {
            result.setStatus("preview");
            result.setMessage("预览成功");
            return result;
        }

        Long batchId = IdWorker.getId();
        String batchNo = "DB" + DateUtil.format(new Date(), "yyyyMMddHHmmss") + String.valueOf(batchId).substring(14);
        FinanceDividendDistributionBatch batch = new FinanceDividendDistributionBatch();
        batch.setId(batchId);
        batch.setTenantId("-1");
        batch.setBatchNo(batchNo);
        batch.setPeriodMonth(periodMonth);
        batch.setPoolType(poolType);
        batch.setPoolId(pool.getId());
        batch.setPoolAmount(poolAmount);
        batch.setTotalWeightScore(totalWeight);
        batch.setRoleCount(monthlyRows.size());
        batch.setStatus("pending");
        batch.setRunTime(new Date());
        batchMapper.insert(batch);

        BigDecimal distributedSum = BigDecimal.ZERO;
        for (int i = 0; i < monthlyRows.size(); i++) {
            FinanceDividendPerfMonthly row = monthlyRows.get(i);
            row.setId(IdWorker.getId());
            row.setTenantId("-1");
            row.setBatchId(batchId);
            perfMonthlyMapper.insert(row);

            BigDecimal amount = row.getDividendAmount();
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            if (i == monthlyRows.size() - 1) {
                // 尾差补给最后一人，避免四舍五入漏分
                amount = poolAmount.subtract(distributedSum);
                row.setDividendAmount(amount);
                perfMonthlyMapper.updateById(row);
            } else {
                distributedSum = distributedSum.add(amount);
            }

            FinanceDividendDistribution dist = new FinanceDividendDistribution();
            dist.setId(IdWorker.getId());
            dist.setTenantId("-1");
            dist.setPoolId(pool.getId());
            dist.setPeriodMonth(periodMonth);
            dist.setBatchId(batchId);
            dist.setRoleId(row.getRoleId());
            dist.setUserId(row.getUserId());
            dist.setBeneficiaryCode(poolType);
            dist.setRoleName(poolTypeName(poolType));
            dist.setUserName(row.getUserName());
            dist.setBatchNo(batchNo);
            dist.setAmount(amount);
            dist.setTeamWeightScore(row.getTeamWeightScore());
            dist.setDirectWeightScore(row.getDirectWeightScore());
            dist.setWeightRatio(row.getWeightRatio());
            dist.setStatus("pending");
            dist.setRemark(String.format("团队%.2f/直推%.2f/加权%.4f", row.getTeamGross(), row.getDirectGross(), row.getTotalWeightScore()));
            distributionMapper.insert(dist);
        }

        pool.setDistributedAmount(ObjectUtil.defaultIfNull(pool.getDistributedAmount(), BigDecimal.ZERO).add(poolAmount));
        financeDividendPoolMapper.updateById(pool);

        result.setBatchNo(batchNo);
        result.setStatus("pending");
        result.setRoleCount(monthlyRows.size());
        result.setMessage("已生成待发放记录，请财务确认后批量发放");
        return result;
    }

    @Override
    public Page<FinanceDividendPerfMonthly> perfMonthlyPage(FinanceDividendPerfMonthlyPageParam pageParam) {
        QueryWrapper<FinanceDividendPerfMonthly> qw = new QueryWrapper<FinanceDividendPerfMonthly>().checkSqlInjection();
        if (StrUtil.isNotBlank(pageParam.getPeriodMonth())) {
            qw.lambda().eq(FinanceDividendPerfMonthly::getPeriodMonth, pageParam.getPeriodMonth());
        }
        if (StrUtil.isNotBlank(pageParam.getPoolType())) {
            qw.lambda().eq(FinanceDividendPerfMonthly::getPoolType, pageParam.getPoolType());
        }
        if (pageParam.getUserId() != null) {
            qw.lambda().eq(FinanceDividendPerfMonthly::getUserId, pageParam.getUserId());
        }
        qw.lambda().orderByDesc(FinanceDividendPerfMonthly::getTotalWeightScore);
        return perfMonthlyMapper.selectPage(CommonPageRequest.defaultPage(), qw);
    }

    /**
     * 确认分红已发放：仅 pending 可改 paid，再回写批次状态。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmPaid(FinanceDividendDistributionConfirmParam param) {
        Date now = new Date();
        for (Long id : param.getIds()) {
            FinanceDividendDistribution dist = distributionMapper.selectById(id);
            if (dist == null) {
                continue;
            }
            if (!"pending".equals(dist.getStatus())) {
                throw new CommonException("仅待发放记录可确认，id={}", id);
            }
            dist.setStatus("paid");
            dist.setPayTime(now);
            distributionMapper.updateById(dist);
        }
        refreshBatchStatus(param.getIds());
    }

    private void refreshBatchStatus(List<Long> distIds) {
        if (distIds == null || distIds.isEmpty()) {
            return;
        }
        FinanceDividendDistribution first = distributionMapper.selectById(distIds.get(0));
        if (first == null || first.getBatchId() == null) {
            return;
        }
        Long batchId = first.getBatchId();
        long pending = distributionMapper.selectCount(new LambdaQueryWrapper<FinanceDividendDistribution>()
                .eq(FinanceDividendDistribution::getBatchId, batchId)
                .eq(FinanceDividendDistribution::getStatus, "pending"));
        FinanceDividendDistributionBatch batch = batchMapper.selectById(batchId);
        if (batch == null) {
            return;
        }
        if (pending == 0) {
            batch.setStatus("paid");
        } else {
            batch.setStatus("partial_paid");
        }
        batchMapper.updateById(batch);
    }

    private Map<Long, PerfAgg> aggregatePerf(String periodMonth, String poolType, List<BizRole> activeRoles) {
        Map<Long, PerfAgg> map = new HashMap<>();
        for (BizRole role : activeRoles) {
            map.put(role.getId(), new PerfAgg(role));
        }
        List<FinanceDividendPerfDetail> details = perfDetailMapper.selectList(new LambdaQueryWrapper<FinanceDividendPerfDetail>()
                .eq(FinanceDividendPerfDetail::getPeriodMonth, periodMonth)
                .eq(FinanceDividendPerfDetail::getPoolType, poolType));
        for (FinanceDividendPerfDetail detail : details) {
            PerfAgg agg = map.get(detail.getRoleId());
            if (agg == null) {
                continue;
            }
            BigDecimal amt = ObjectUtil.defaultIfNull(detail.getAmount(), BigDecimal.ZERO);
            switch (detail.getPerfType()) {
                case "order_team" -> agg.teamOrder = agg.teamOrder.add(amt);
                case "order_direct" -> agg.directOrder = agg.directOrder.add(amt);
                case "biz_team" -> agg.teamBiz = agg.teamBiz.add(amt);
                case "biz_direct" -> agg.directBiz = agg.directBiz.add(amt);
                default -> { }
            }
        }
        return map;
    }

    private List<FinanceDividendPerfMonthly> buildMonthlyRows(String periodMonth, String poolType,
                                                              List<BizRole> activeRoles, Map<Long, PerfAgg> aggMap,
                                                              FinanceDividendWeightConfig weight) {
        BigDecimal teamRate = weight.getTeamRatio().divide(new BigDecimal("100"), 8, RoundingMode.HALF_UP);
        BigDecimal directRate = weight.getDirectRatio().divide(new BigDecimal("100"), 8, RoundingMode.HALF_UP);
        List<FinanceDividendPerfMonthly> rows = new ArrayList<>();
        for (BizRole role : activeRoles) {
            PerfAgg agg = aggMap.getOrDefault(role.getId(), new PerfAgg(role));
            BigDecimal teamGross = agg.teamOrder.add(agg.teamBiz);
            BigDecimal directGross = agg.directOrder.add(agg.directBiz);
            BigDecimal teamWeight = teamGross.subtract(directGross).max(BigDecimal.ZERO).multiply(teamRate);
            BigDecimal directWeight = directGross.multiply(directRate);
            BigDecimal totalWeight = teamWeight.add(directWeight);

            FinanceDividendPerfMonthly row = new FinanceDividendPerfMonthly();
            row.setPeriodMonth(periodMonth);
            row.setPoolType(poolType);
            row.setRoleId(role.getId() == null ? null : role.getId());
            row.setUserId(role.getUserId() == null ? null : role.getUserId());
            row.setUserName(role.getUserName());
            row.setTeamOrderAmt(agg.teamOrder);
            row.setTeamBizAmt(agg.teamBiz);
            row.setDirectOrderAmt(agg.directOrder);
            row.setDirectBizAmt(agg.directBiz);
            row.setTeamGross(teamGross);
            row.setDirectGross(directGross);
            row.setTeamWeightScore(teamWeight);
            row.setDirectWeightScore(directWeight);
            row.setTotalWeightScore(totalWeight);
            if (totalWeight.compareTo(BigDecimal.ZERO) > 0) {
                rows.add(row);
            }
        }
        return rows;
    }

    /** 按权重拆池额，最后一笔吃尾差。 */
    private void assignDividendAmounts(List<FinanceDividendPerfMonthly> rows, BigDecimal poolAmount, BigDecimal totalWeight) {
        BigDecimal assigned = BigDecimal.ZERO;
        for (int i = 0; i < rows.size(); i++) {
            FinanceDividendPerfMonthly row = rows.get(i);
            BigDecimal ratio = row.getTotalWeightScore().divide(totalWeight, 8, RoundingMode.HALF_UP);
            row.setWeightRatio(ratio);
            if (i == rows.size() - 1) {
                // 尾差给最后一人，保证合计等于池额
                row.setDividendAmount(poolAmount.subtract(assigned).setScale(2, RoundingMode.HALF_UP));
            } else {
                BigDecimal amount = poolAmount.multiply(ratio).setScale(2, RoundingMode.HALF_UP);
                row.setDividendAmount(amount);
                assigned = assigned.add(amount);
            }
        }
    }

    private void fillPreview(FinanceDividendMonthlyRunResult result, List<FinanceDividendPerfMonthly> rows,
                             BigDecimal poolAmount, BigDecimal totalWeight) {
        result.setPoolAmount(poolAmount);
        result.setTotalWeightScore(totalWeight);
        result.setRoleCount(rows.size());
        for (FinanceDividendPerfMonthly row : rows) {
            FinanceDividendMonthlyRunResult.FinanceDividendMonthlyRunItem item =
                    new FinanceDividendMonthlyRunResult.FinanceDividendMonthlyRunItem();
            item.setRoleId(row.getRoleId());
            item.setUserName(row.getUserName());
            item.setTeamGross(row.getTeamGross());
            item.setDirectGross(row.getDirectGross());
            item.setTotalWeightScore(row.getTotalWeightScore());
            item.setWeightRatio(row.getWeightRatio());
            item.setDividendAmount(row.getDividendAmount());
            result.getItems().add(item);
        }
    }

    private void saveSkippedBatch(String periodMonth, String poolType, FinanceDividendPool pool, BigDecimal poolAmount) {
        FinanceDividendDistributionBatch batch = new FinanceDividendDistributionBatch();
        batch.setId(IdWorker.getId());
        batch.setTenantId("-1");
        batch.setBatchNo("DB-SKIP-" + periodMonth + "-" + poolType);
        batch.setPeriodMonth(periodMonth);
        batch.setPoolType(poolType);
        batch.setPoolId(pool.getId());
        batch.setPoolAmount(poolAmount);
        batch.setTotalWeightScore(BigDecimal.ZERO);
        batch.setRoleCount(0);
        batch.setStatus("skipped");
        batch.setRemark("本月无有效业绩，池额滚入下月");
        batch.setRunTime(new Date());
        batchMapper.insert(batch);
    }

    private FinanceDividendPool requirePool(String poolType) {
        String poolNo = "shareholder".equals(poolType) ? POOL_NO_SHAREHOLDER : POOL_NO_COFOUNDER;
        FinanceDividendPool pool = financeDividendPoolMapper.selectOne(new LambdaQueryWrapper<FinanceDividendPool>()
                .eq(FinanceDividendPool::getPoolNo, poolNo).last("LIMIT 1"));
        if (pool == null) {
            throw new CommonException("分红池不存在：{}", poolNo);
        }
        return pool;
    }

    private BigDecimal poolAvailable(FinanceDividendPool pool) {
        BigDecimal total = ObjectUtil.defaultIfNull(pool.getTotalAmount(), BigDecimal.ZERO);
        BigDecimal distributed = ObjectUtil.defaultIfNull(pool.getDistributedAmount(), BigDecimal.ZERO);
        BigDecimal transferredOut = ObjectUtil.defaultIfNull(pool.getTransferredOutAmount(), BigDecimal.ZERO);
        return total.subtract(distributed).subtract(transferredOut);
    }

    private String poolTypeName(String poolType) {
        return "shareholder".equals(poolType) ? "股东" : "联创";
    }

    private static class PerfAgg {
        private BigDecimal teamOrder = BigDecimal.ZERO;
        private BigDecimal teamBiz = BigDecimal.ZERO;
        private BigDecimal directOrder = BigDecimal.ZERO;
        private BigDecimal directBiz = BigDecimal.ZERO;

        private PerfAgg(BizRole role) {
        }
    }
}

