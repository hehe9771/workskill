/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.investment.feign.provider;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.biz.modular.investment.api.BizRoleMemberExtSyncApi;
import vip.ql.investment.feign.BizRoleMemberExtSyncFeign;

/**
 * 招商角色会员扩展同步 Feign 服务端（部署于 ql-investment-app）。
 * 必须按名称注入本地 bizRoleMemberExtSyncApiProvider，避免拿到 Feign 代理自调用。
 *
 * @author lyq
 */
@RestController
public class BizRoleMemberExtSyncFeignProvider implements BizRoleMemberExtSyncFeign {

    @Resource(name = "bizRoleMemberExtSyncApiProvider")
    private BizRoleMemberExtSyncApi bizRoleMemberExtSyncApi;

    @Override
    public void syncAfterRoleChange(Long roleId) {
        bizRoleMemberExtSyncApi.syncAfterRoleChange(roleId);
    }

    @Override
    public void syncByUserId(Long userId) {
        bizRoleMemberExtSyncApi.syncByUserId(userId);
    }

    @Override
    public int syncUsers(Long userId) {
        return bizRoleMemberExtSyncApi.syncUsers(userId);
    }
}
