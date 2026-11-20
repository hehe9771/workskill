/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.context;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import vip.ql.member.api.MemberRoleApplyCertSyncApi;
import vip.ql.member.api.param.MemberRoleApplyCertSyncParam;
import vip.ql.member.feign.MemberRoleApplyCertSyncFeign;

@Component
@Primary
@RequiredArgsConstructor
@ConditionalOnMissingBean(name = "memberRoleApplyCertSyncApiProvider")
public class MemberRoleApplyCertSyncApiContextBean implements MemberRoleApplyCertSyncApi {

    private final MemberRoleApplyCertSyncFeign memberRoleApplyCertSyncFeign;

    @Override
    public void sync(MemberRoleApplyCertSyncParam param) {
        memberRoleApplyCertSyncFeign.sync(param);
    }
}
