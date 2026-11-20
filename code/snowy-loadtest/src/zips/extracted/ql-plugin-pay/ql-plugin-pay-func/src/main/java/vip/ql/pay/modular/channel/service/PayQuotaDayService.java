/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.service;

import vip.ql.pay.modular.channel.entity.PayQuotaDay;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 支付日额度账本服务。
 */
public interface PayQuotaDayService {

    String RULE = "RULE";
    String MERCHANT = "MERCHANT";

    boolean hasRoom(String tenantId, String scopeType, Long scopeId, BigDecimal quota, BigDecimal amount);

    boolean tryReserve(String tenantId, String scopeType, Long scopeId, BigDecimal quota, BigDecimal amount);

    void confirm(String tenantId, String scopeType, Long scopeId, BigDecimal amount);

    void confirm(String tenantId, String scopeType, Long scopeId, BigDecimal amount, LocalDate statDate);

    void release(String tenantId, String scopeType, Long scopeId, BigDecimal amount);

    void release(String tenantId, String scopeType, Long scopeId, BigDecimal amount, LocalDate statDate);

    PayQuotaDay getToday(String tenantId, String scopeType, Long scopeId);
}
