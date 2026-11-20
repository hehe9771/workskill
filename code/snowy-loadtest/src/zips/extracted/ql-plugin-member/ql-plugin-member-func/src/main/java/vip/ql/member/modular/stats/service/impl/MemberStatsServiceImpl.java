/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.stats.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.member.modular.stats.entity.MemberStats;
import vip.ql.member.modular.stats.enums.MemberStatsKeyEnum;
import vip.ql.member.modular.stats.mapper.MemberStatsMapper;
import vip.ql.member.modular.stats.service.MemberStatsService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/**
 * 会员统计 Service 实现
 *
 * @author lyq
 */
@Slf4j
@Service
public class MemberStatsServiceImpl extends ServiceImpl<MemberStatsMapper, MemberStats>
        implements MemberStatsService {

    private static final String DEFAULT_TENANT = "-1";
    private static final String NOT_DELETE = "NOT_DELETE";
    private static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.BASIC_ISO_DATE;
    /** 注册用户总数缓存最长有效时长；超过则与 client_user 实表校准一次，防止注册/删除漏记导致总数漂移 */
    private static final long USER_COUNT_REFRESH_MILLIS = 60 * 60 * 1000L;

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Override
    public long getRegisteredUserCount() {
        MemberStats row = findMetric(MemberStatsKeyEnum.REGISTERED_USER_COUNT);
        if (row == null) {
            try {
                row = getOrCreateMetric(MemberStatsKeyEnum.REGISTERED_USER_COUNT,
                        countLiveClientUsers(), "当前注册用户总数");
                return row.getStatValue() == null ? 0L : row.getStatValue();
            } catch (Exception e) {
                // CLIENT_USER 全表 COUNT 可能超时；初始化失败时不阻断调用方（驾驶舱等）
                log.warn("init registered user count failed, fallback 0: {}", e.getMessage());
                return 0L;
            }
        }
        long cached = row.getStatValue() == null ? 0L : row.getStatValue();
        // 缓存过期则重新统计实表并回写，避免长期展示错误的注册用户总数
        Date lastRefresh = row.getUpdateTime();
        long staleMillis = lastRefresh == null ? Long.MAX_VALUE
                : System.currentTimeMillis() - lastRefresh.getTime();
        if (staleMillis >= USER_COUNT_REFRESH_MILLIS) {
            try {
                long realTotal = countLiveClientUsers();
                // 无论数值是否变化都回写，刷新 updateTime，避免值不变时每次请求都打全表 COUNT
                row.setStatValue(realTotal);
                this.updateById(row);
                return realTotal;
            } catch (Exception e) {
                log.warn("refresh registered user count failed, fallback cached={}: {}",
                        cached, e.getMessage());
                try {
                    // 失败也回写以刷新 updateTime，避免请求路径反复打超时全表 COUNT
                    this.updateById(row);
                } catch (Exception ignored) {
                    // ignore secondary write failure
                }
                return cached;
            }
        }
        return cached;
    }

    @Override
    public long getRegisteredUserCount(Date startTime, Date endTime) {
        if (startTime == null || endTime == null) {
            return 0L;
        }
        String startKey = dailyKey(startTime);
        String endKey = dailyKey(endTime);
        return baseMapper.sumValueBetweenKeys(DEFAULT_TENANT, startKey, endKey);
    }

    /**
     * 注册用户 +1：总数行不存在时按实表初始化，同时记当天日指标。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void recordRegisteredUser() {
        MemberStats total = findMetric(MemberStatsKeyEnum.REGISTERED_USER_COUNT);
        if (total == null) {
            getOrCreateMetric(MemberStatsKeyEnum.REGISTERED_USER_COUNT, countLiveClientUsers(), "当前注册用户总数");
        } else {
            adjustMetric(MemberStatsKeyEnum.REGISTERED_USER_COUNT, 1, 0, "当前注册用户总数");
        }
        adjustMetric(dailyKey(new Date()), 1, 0, "每日注册用户数");
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void adjustRegisteredUserCount(long delta) {
        if (delta == 0) {
            return;
        }
        if (findMetric(MemberStatsKeyEnum.REGISTERED_USER_COUNT) == null) {
            getOrCreateMetric(MemberStatsKeyEnum.REGISTERED_USER_COUNT, countLiveClientUsers(), "当前注册用户总数");
            return;
        }
        int updated = baseMapper.adjustValue(DEFAULT_TENANT, MemberStatsKeyEnum.REGISTERED_USER_COUNT, delta);
        if (updated <= 0) {
            log.warn("adjustRegisteredUserCount missed row, delta={}", delta);
        }
    }

    @Override
    public long getStatValue(String statKey, long defaultValue, String remark) {
        MemberStats row = getOrCreateMetric(statKey, defaultValue, remark);
        return row.getStatValue() == null ? defaultValue : row.getStatValue();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void setStatValue(String statKey, long statValue, String remark) {
        MemberStats row = getOrCreateMetric(statKey, statValue, remark);
        row.setStatValue(Math.max(statValue, 0));
        row.setRemark(remark);
        this.updateById(row);
    }

    private void adjustMetric(String statKey, long delta, long defaultValue, String remark) {
        getOrCreateMetric(statKey, defaultValue, remark);
        int updated = baseMapper.adjustValue(DEFAULT_TENANT, statKey, delta);
        if (updated <= 0) {
            log.warn("adjustMetric missed row, statKey={}, delta={}", statKey, delta);
        }
    }

    /**
     * 双检创建指标行：并发下第二个线程会拿到已插入的那条。
     */
    private MemberStats getOrCreateMetric(String statKey, long defaultValue, String remark) {
        MemberStats existing = findMetric(statKey);
        if (existing != null) {
            return existing;
        }
        synchronized (MemberStatsServiceImpl.class) {
            existing = findMetric(statKey);
            if (existing != null) {
                return existing;
            }
            MemberStats created = new MemberStats();
            created.setId(IdWorker.getId());
            created.setTenantId(DEFAULT_TENANT);
            created.setStatKey(statKey);
            created.setStatValue(Math.max(defaultValue, 0));
            created.setRemark(remark);
            this.save(created);
            return created;
        }
    }

    private long countLiveClientUsers() {
        Long total = memberClientUserMapper.selectCount(new LambdaQueryWrapper<MemberClientUser>()
                .eq(MemberClientUser::getDeleteFlag, NOT_DELETE));
        return total == null ? 0L : total;
    }

    private MemberStats findMetric(String statKey) {
        return this.getOne(new LambdaQueryWrapper<MemberStats>()
                .eq(MemberStats::getTenantId, DEFAULT_TENANT)
                .eq(MemberStats::getStatKey, statKey)
                .last("LIMIT 1"), false);
    }

    private String dailyKey(Date date) {
        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return MemberStatsKeyEnum.REGISTERED_USER_DAILY_PREFIX + DAY_FORMATTER.format(localDate);
    }
}
