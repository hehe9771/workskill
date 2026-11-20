/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.degrade;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 全站降级配置（biz-app / 插件共享，Nacos 中 ql.degrade 前缀）
 *
 * @author lyq
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "ql.degrade")
public class QlDegradeProperties {

    private int exportMaxConcurrent = 3;

    private int listPageMaxQpsPerUser = 30;

    private int supplierPortalMaxQps = 40;

    private boolean dashboardPreferSnapshot = false;

    private boolean dashboardDisableDrill = false;

    private long dashboardSnapshotTtlSeconds = 3600;

    private long logisticsTrackCacheTtlSeconds = 300;

    private int logisticsHttpTimeoutMs = 5000;

    private int logisticsQueryMaxQps = 5;

    private int paySyncMaxQpsPerOrder = 2;

    /** 单进程同时进行的签到抽奖数，超出立即拒绝，避免行锁占满连接池。0 表示不限制 */
    private int signInMaxConcurrent = 32;

    /** 单进程同时进行的提现申请数，超出立即拒绝。0 表示不限制 */
    private int withdrawMaxConcurrent = 16;

    /** 同一用户换 IP 的观察窗口。窗口内换 IP 签到或登录，锁定 user-action-lock-seconds。0 表示不检查 */
    private int userIpSwitchWindowSeconds = 30;

    /** 用户维度限流命中后的锁定秒数。0 表示关闭签到、提现、登录这套限制 */
    private int userActionLockSeconds = 90;

    /** 签到同一用户同一 IP 每秒允许次数，超过记为一次热秒 */
    private int signInSameIpMaxPerSecond = 1;

    /** 签到热秒连续达到该秒数后锁定 */
    private int signInSameIpConsecutiveSeconds = 10;

    /** 提现同一用户任意 IP，该秒数内第二次提交即锁定 */
    private int withdrawRepeatWindowSeconds = 10;

    /** 登录同一账号任意 IP 的重复提交统计窗口（秒） */
    private int loginRepeatWindowSeconds = 10;

    /** 登录同一账号在统计窗口内允许的最大尝试次数，窗口内下一次提交即锁定 user-action-lock-seconds */
    private int loginRepeatWindowMaxTimes = 5;
}
