/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.feign.provider;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.member.api.MemberSubsidyQueryApi;
import vip.ql.member.api.param.MemberSubsidyRechargeQueryParam;
import vip.ql.member.feign.MemberSubsidyQueryFeign;
import vip.ql.member.modular.subsidy.entity.MemberSubsidyLog;

import java.util.List;

@RestController
public class MemberSubsidyQueryFeignProvider implements MemberSubsidyQueryFeign {

    @Resource(name = "memberSubsidyQueryApiProvider")
    private MemberSubsidyQueryApi memberSubsidyQueryApi;

    @Override
    public long countForRecharge(MemberSubsidyRechargeQueryParam param) {
        MemberSubsidyRechargeQueryParam query = param == null ? new MemberSubsidyRechargeQueryParam() : param;
        return memberSubsidyQueryApi.countForRecharge(query.getUserIds(), query.getOrderNo());
    }

    @Override
    public List<MemberSubsidyLog> listLatestForRecharge(MemberSubsidyRechargeQueryParam param) {
        MemberSubsidyRechargeQueryParam query = param == null ? new MemberSubsidyRechargeQueryParam() : param;
        int limit = query.getLimit() == null ? 0 : query.getLimit();
        return memberSubsidyQueryApi.listLatestForRecharge(query.getUserIds(), query.getOrderNo(), limit);
    }
}
