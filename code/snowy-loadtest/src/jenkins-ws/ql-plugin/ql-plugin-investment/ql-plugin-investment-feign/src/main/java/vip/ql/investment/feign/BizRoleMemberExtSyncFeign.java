/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.investment.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.biz.modular.investment.api.BizRoleMemberExtSyncApi;
import vip.ql.common.consts.FeignConstant;

/**
 * 招商角色会员扩展同步 Feign：通过本接口访问 ql-investment-app 上的 BizRoleMemberExtSyncApi。
 *
 * @author lyq
 */
@FeignClient(name = FeignConstant.INVESTMENT_APP, contextId = "BizRoleMemberExtSyncFeign", primary = false)
public interface BizRoleMemberExtSyncFeign extends BizRoleMemberExtSyncApi {

    @Override
    @PostMapping("/feign/investment/roleExt/syncAfterRoleChange")
    void syncAfterRoleChange(@RequestParam(value = "roleId", required = false) Long roleId);

    @Override
    @PostMapping("/feign/investment/roleExt/syncByUserId")
    void syncByUserId(@RequestParam(value = "userId", required = false) Long userId);

    @Override
    @PostMapping("/feign/investment/roleExt/syncUsers")
    int syncUsers(@RequestParam(value = "userId", required = false) Long userId);
}
