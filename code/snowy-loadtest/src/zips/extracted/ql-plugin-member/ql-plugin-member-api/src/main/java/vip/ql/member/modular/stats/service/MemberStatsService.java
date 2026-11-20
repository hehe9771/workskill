/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.stats.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.member.modular.stats.entity.MemberStats;

import java.util.Date;

/**
 * 会员统计 Service
 *
 * @author lyq
 */
public interface MemberStatsService extends IService<MemberStats> {

    /**
     * 读取当前注册用户总数。
     */
    long getRegisteredUserCount();

    /** 读取指定日期范围内的注册用户数。 */
    long getRegisteredUserCount(Date startTime, Date endTime);

    /** 记录一次新用户注册，同时维护累计值和每日值。 */
    void recordRegisteredUser();

    /**
     * 增减注册用户总数（可正可负，结果不小于 0）。
     */
    void adjustRegisteredUserCount(long delta);

    /** 获取一个通用会员统计指标，不存在时使用默认值初始化。 */
    long getStatValue(String statKey, long defaultValue, String remark);

    /** 保存一个通用会员统计指标。 */
    void setStatValue(String statKey, long statValue, String remark);
}
