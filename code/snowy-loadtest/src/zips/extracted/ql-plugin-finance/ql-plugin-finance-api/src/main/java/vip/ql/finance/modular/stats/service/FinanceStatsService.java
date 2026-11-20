/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.stats.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.finance.modular.stats.entity.FinanceStats;

/**
 * 财务汇总统计 Service。
 *
 * @author lyq
 */
public interface FinanceStatsService extends IService<FinanceStats> {

    /** 返回仍在有效期内的统计结果，不存在或过期时返回 null。 */
    String getFreshPayload(String statKey);

    /** 返回最近一次统计结果（忽略过期），不存在时返回 null。 */
    String getLatestPayload(String statKey);

    /** 写入统计结果并设置有效期。 */
    void savePayload(String statKey, String payload, long ttlSeconds, String remark);
}
