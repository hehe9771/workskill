/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.feign.provider;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.member.api.MemberRoleApplyCertSyncApi;
import vip.ql.member.api.param.MemberRoleApplyCertSyncParam;
import vip.ql.member.feign.MemberRoleApplyCertSyncFeign;

/**
 * 会员角色申请 CertSync Feign 服务端（部署于 ql-member-app）。
 */
@RestController
public class MemberRoleApplyCertSyncFeignProvider implements MemberRoleApplyCertSyncFeign {

    @Resource(name = "memberRoleApplyCertSyncApiProvider")
    private MemberRoleApplyCertSyncApi memberRoleApplyCertSyncApi;

    @Override
    public void sync(MemberRoleApplyCertSyncParam param) {
        memberRoleApplyCertSyncApi.sync(param);
    }
}
