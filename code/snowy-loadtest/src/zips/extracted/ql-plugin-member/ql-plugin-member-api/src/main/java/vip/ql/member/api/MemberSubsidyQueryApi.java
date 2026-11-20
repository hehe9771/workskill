/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api;

import vip.ql.member.modular.subsidy.entity.MemberSubsidyLog;

import java.util.List;

/**
 * 充值记录读取补贴券增减。业务服务不装会员实现，经 Feign 调会员服务。
 */
public interface MemberSubsidyQueryApi {

    /**
     * userIds 为 null 不限用户，空列表表示没有匹配用户。
     * 只含管理员调整和佣金转入，不含下单、签到和金额为 0 的流水。
     */
    long countForRecharge(List<Long> userIds, String orderNo);

    List<MemberSubsidyLog> listLatestForRecharge(List<Long> userIds, String orderNo, int limit);
}
