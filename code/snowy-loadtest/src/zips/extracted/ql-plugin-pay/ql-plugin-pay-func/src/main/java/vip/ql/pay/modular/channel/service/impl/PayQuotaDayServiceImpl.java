/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.pay.modular.channel.entity.PayQuotaDay;
import vip.ql.pay.modular.channel.mapper.PayQuotaDayMapper;
import vip.ql.pay.modular.channel.service.PayQuotaDayService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * 支付日额度账本服务实现。
 */
@Service
public class PayQuotaDayServiceImpl implements PayQuotaDayService {

    private static final String DEFAULT_TENANT_ID = "-1";
    private static final ZoneId SHANGHAI_ZONE = ZoneId.of("Asia/Shanghai");

    @Resource
    private PayQuotaDayMapper payQuotaDayMapper;

    @Override
    public boolean hasRoom(String tenantId, String scopeType, Long scopeId,
                           BigDecimal quota, BigDecimal amount) {
        if (isUnlimited(quota)) {
            return true;
        }
        PayQuotaDay row = getToday(tenantId, scopeType, scopeId);
        BigDecimal used = row == null
                ? BigDecimal.ZERO
                : zeroIfNull(row.getReservedAmount()).add(zeroIfNull(row.getConfirmedAmount()));
        return used.add(amount).compareTo(quota) <= 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean tryReserve(String tenantId, String scopeType, Long scopeId,
                              BigDecimal quota, BigDecimal amount) {
        if (isUnlimited(quota)) {
            return true;
        }
        String effectiveTenantId = tenantId(tenantId);
        LocalDate today = today();
        PayQuotaDay row = getToday(effectiveTenantId, scopeType, scopeId);
        if (row == null) {
            if (amount.compareTo(quota) > 0) {
                return false;
            }
            PayQuotaDay created = new PayQuotaDay();
            created.setId(IdWorker.getId());
            created.setTenantId(effectiveTenantId);
            created.setStatDate(today);
            created.setScopeType(scopeType);
            created.setScopeId(scopeId);
            created.setReservedAmount(amount);
            created.setConfirmedAmount(BigDecimal.ZERO);
            try {
                return payQuotaDayMapper.insert(created) > 0;
            } catch (DuplicateKeyException ignored) {
                // A concurrent request created today's ledger first; use the guarded update below.
            }
        }
        return payQuotaDayMapper.update(null, reserveWrapper(
                effectiveTenantId, today, scopeType, scopeId, quota, amount)) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirm(String tenantId, String scopeType, Long scopeId, BigDecimal amount) {
        confirm(tenantId, scopeType, scopeId, amount, today());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirm(String tenantId, String scopeType, Long scopeId, BigDecimal amount, LocalDate statDate) {
        String effectiveTenantId = tenantId(tenantId);
        LocalDate date = statDate == null ? today() : statDate;
        if (getLedger(effectiveTenantId, scopeType, scopeId, date) == null) {
            return;
        }
        UpdateWrapper<PayQuotaDay> wrapper = identityWrapper(
                effectiveTenantId, date, scopeType, scopeId);
        wrapper.setSql("RESERVED_AMOUNT = GREATEST(COALESCE(RESERVED_AMOUNT, 0) - {0}, 0)", amount)
                .setSql("CONFIRMED_AMOUNT = COALESCE(CONFIRMED_AMOUNT, 0) + {0}", amount);
        payQuotaDayMapper.update(null, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void release(String tenantId, String scopeType, Long scopeId, BigDecimal amount) {
        release(tenantId, scopeType, scopeId, amount, today());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void release(String tenantId, String scopeType, Long scopeId, BigDecimal amount, LocalDate statDate) {
        String effectiveTenantId = tenantId(tenantId);
        LocalDate date = statDate == null ? today() : statDate;
        if (getLedger(effectiveTenantId, scopeType, scopeId, date) == null) {
            return;
        }
        UpdateWrapper<PayQuotaDay> wrapper = identityWrapper(
                effectiveTenantId, date, scopeType, scopeId);
        wrapper.setSql("RESERVED_AMOUNT = GREATEST(COALESCE(RESERVED_AMOUNT, 0) - {0}, 0)", amount);
        payQuotaDayMapper.update(null, wrapper);
    }

    @Override
    public PayQuotaDay getToday(String tenantId, String scopeType, Long scopeId) {
        return getLedger(tenantId, scopeType, scopeId, today());
    }

    private PayQuotaDay getLedger(String tenantId, String scopeType, Long scopeId, LocalDate statDate) {
        return payQuotaDayMapper.selectOne(new QueryWrapper<PayQuotaDay>()
                .eq("TENANT_ID", tenantId(tenantId))
                .eq("STAT_DATE", statDate)
                .eq("SCOPE_TYPE", scopeType)
                .eq("SCOPE_ID", scopeId));
    }

    private UpdateWrapper<PayQuotaDay> reserveWrapper(String tenantId, LocalDate statDate,
                                                       String scopeType, Long scopeId,
                                                       BigDecimal quota, BigDecimal amount) {
        return identityWrapper(tenantId, statDate, scopeType, scopeId)
                .setSql("RESERVED_AMOUNT = COALESCE(RESERVED_AMOUNT, 0) + {0}", amount)
                .apply("COALESCE(RESERVED_AMOUNT, 0) + COALESCE(CONFIRMED_AMOUNT, 0) + {0} <= {1}",
                        amount, quota);
    }

    private UpdateWrapper<PayQuotaDay> identityWrapper(String tenantId, LocalDate statDate,
                                                        String scopeType, Long scopeId) {
        return new UpdateWrapper<PayQuotaDay>()
                .eq("TENANT_ID", tenantId)
                .eq("STAT_DATE", statDate)
                .eq("SCOPE_TYPE", scopeType)
                .eq("SCOPE_ID", scopeId);
    }

    private boolean isUnlimited(BigDecimal quota) {
        return quota == null || quota.compareTo(BigDecimal.ZERO) <= 0;
    }

    private BigDecimal zeroIfNull(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }

    private String tenantId(String tenantId) {
        return tenantId == null || tenantId.isBlank() ? DEFAULT_TENANT_ID : tenantId;
    }

    private LocalDate today() {
        return LocalDate.now(SHANGHAI_ZONE);
    }
}
