/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import vip.ql.common.consts.FeignConstant;
import vip.ql.member.api.param.MemberPointsChangeParam;

@FeignClient(name = FeignConstant.MEMBER_APP, contextId = "MemberPointsFeign", primary = false)
public interface MemberPointsFeign {

    @PostMapping("/feign/member/points/creditPoints")
    void creditPoints(@RequestBody MemberPointsChangeParam param);

    @PostMapping("/feign/member/points/debitPoints")
    int debitPoints(@RequestBody MemberPointsChangeParam param);
}
