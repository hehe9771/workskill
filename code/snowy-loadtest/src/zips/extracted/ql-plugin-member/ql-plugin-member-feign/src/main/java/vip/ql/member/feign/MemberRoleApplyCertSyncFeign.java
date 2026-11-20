/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import vip.ql.common.consts.FeignConstant;
import vip.ql.member.api.MemberRoleApplyCertSyncApi;
import vip.ql.member.api.param.MemberRoleApplyCertSyncParam;

@FeignClient(name = FeignConstant.MEMBER_APP, contextId = "MemberRoleApplyCertSyncFeign", primary = false)
public interface MemberRoleApplyCertSyncFeign extends MemberRoleApplyCertSyncApi {

    @Override
    @PostMapping("/feign/member/roleApplyCert/sync")
    void sync(@RequestBody(required = false) MemberRoleApplyCertSyncParam param);
}
