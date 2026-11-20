/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.context;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import vip.ql.member.api.MemberSubsidyQueryApi;
import vip.ql.member.api.param.MemberSubsidyRechargeQueryParam;
import vip.ql.member.feign.MemberSubsidyQueryFeign;
import vip.ql.member.modular.subsidy.entity.MemberSubsidyLog;

import java.util.List;

@Component
@Primary
@RequiredArgsConstructor
@ConditionalOnMissingBean(name = "memberSubsidyQueryApiProvider")
public class MemberSubsidyQueryApiContextBean implements MemberSubsidyQueryApi {

    private final MemberSubsidyQueryFeign memberSubsidyQueryFeign;

    @Override
    public long countForRecharge(List<Long> userIds, String orderNo) {
        return memberSubsidyQueryFeign.countForRecharge(query(userIds, orderNo, null));
    }

    @Override
    public List<MemberSubsidyLog> listLatestForRecharge(List<Long> userIds, String orderNo, int limit) {
        return memberSubsidyQueryFeign.listLatestForRecharge(query(userIds, orderNo, limit));
    }

    private static MemberSubsidyRechargeQueryParam query(List<Long> userIds, String orderNo, Integer limit) {
        MemberSubsidyRechargeQueryParam param = new MemberSubsidyRechargeQueryParam();
        param.setUserIds(userIds);
        param.setOrderNo(orderNo);
        param.setLimit(limit);
        return param;
    }
}
