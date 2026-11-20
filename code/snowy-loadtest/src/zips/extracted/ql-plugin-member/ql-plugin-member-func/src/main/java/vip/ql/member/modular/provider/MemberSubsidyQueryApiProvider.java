/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.provider;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import vip.ql.member.api.MemberSubsidyQueryApi;
import vip.ql.member.modular.subsidy.entity.MemberSubsidyLog;
import vip.ql.member.modular.subsidy.service.MemberSubsidyLogService;

import java.util.List;

/**
 * 会员服务本地实现。业务服务不装这个类，改走 Feign。
 */
@Component("memberSubsidyQueryApiProvider")
public class MemberSubsidyQueryApiProvider implements MemberSubsidyQueryApi {

    @Resource
    private MemberSubsidyLogService memberSubsidyLogService;

    @Override
    public long countForRecharge(List<Long> userIds, String orderNo) {
        return memberSubsidyLogService.countForRecharge(userIds, orderNo);
    }

    @Override
    public List<MemberSubsidyLog> listLatestForRecharge(List<Long> userIds, String orderNo, int limit) {
        return memberSubsidyLogService.listLatestForRecharge(userIds, orderNo, limit);
    }
}
