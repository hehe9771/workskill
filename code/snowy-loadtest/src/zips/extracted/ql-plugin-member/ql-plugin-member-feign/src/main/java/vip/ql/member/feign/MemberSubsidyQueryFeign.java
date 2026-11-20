/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import vip.ql.common.consts.FeignConstant;
import vip.ql.member.api.param.MemberSubsidyRechargeQueryParam;
import vip.ql.member.modular.subsidy.entity.MemberSubsidyLog;

import java.util.List;

@FeignClient(name = FeignConstant.MEMBER_APP, contextId = "MemberSubsidyQueryFeign", primary = false)
public interface MemberSubsidyQueryFeign {

    @PostMapping("/feign/member/subsidy/countForRecharge")
    long countForRecharge(@RequestBody MemberSubsidyRechargeQueryParam param);

    @PostMapping("/feign/member/subsidy/listLatestForRecharge")
    List<MemberSubsidyLog> listLatestForRecharge(@RequestBody MemberSubsidyRechargeQueryParam param);
}
