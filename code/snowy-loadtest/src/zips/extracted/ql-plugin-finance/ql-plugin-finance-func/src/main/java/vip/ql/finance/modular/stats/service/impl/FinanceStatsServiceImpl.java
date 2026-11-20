/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.stats.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.finance.modular.stats.entity.FinanceStats;
import vip.ql.finance.modular.stats.mapper.FinanceStatsMapper;
import vip.ql.finance.modular.stats.service.FinanceStatsService;

import java.util.Date;

/**
 * 财务汇总统计 Service 实现。
 *
 * @author lyq
 */
@Service
public class FinanceStatsServiceImpl extends ServiceImpl<FinanceStatsMapper, FinanceStats>
        implements FinanceStatsService {

    private static final String DEFAULT_TENANT = "-1";

    @Override
    public String getFreshPayload(String statKey) {
        FinanceStats row = findMetric(statKey);
        if (row == null || row.getExpireTime() == null || !row.getExpireTime().after(new Date())) {
            return null;
        }
        return StrUtil.blankToDefault(row.getStatPayload(), null);
    }

    @Override
    public String getLatestPayload(String statKey) {
        FinanceStats row = findMetric(statKey);
        if (row == null) {
            return null;
        }
        return StrUtil.blankToDefault(row.getStatPayload(), null);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void savePayload(String statKey, String payload, long ttlSeconds, String remark) {
        FinanceStats row = findMetric(statKey);
        if (row == null) {
            synchronized (FinanceStatsServiceImpl.class) {
                row = findMetric(statKey);
                if (row == null) {
                    row = new FinanceStats();
                    row.setId(IdWorker.getId());
                    row.setTenantId(DEFAULT_TENANT);
                    row.setStatKey(statKey);
                    fillPayload(row, payload, ttlSeconds, remark);
                    this.save(row);
                    return;
                }
            }
        }
        fillPayload(row, payload, ttlSeconds, remark);
        this.updateById(row);
    }

    private void fillPayload(FinanceStats row, String payload, long ttlSeconds, String remark) {
        row.setStatPayload(payload);
        row.setExpireTime(new Date(System.currentTimeMillis() + Math.max(1, ttlSeconds) * 1000));
        row.setRemark(remark);
    }

    private FinanceStats findMetric(String statKey) {
        return this.getOne(new LambdaQueryWrapper<FinanceStats>()
                .eq(FinanceStats::getTenantId, DEFAULT_TENANT)
                .eq(FinanceStats::getStatKey, statKey)
                .last("LIMIT 1"), false);
    }
}
