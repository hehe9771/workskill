/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.biz.api.param.MemberBalanceChangeParam;
import vip.ql.common.consts.FeignConstant;

/**
 * 会员扩展Feign
 * <p>
 * 面向 ql-member-app 的远程调用接口，对应 {@link vip.ql.biz.api.MemberUserExtApi}。
 *
 * @author lyq
 **/
@FeignClient(name = FeignConstant.MEMBER_APP, contextId = "MemberUserExtFeign", primary = false)
public interface MemberUserExtFeign {

    /**
     * 注册时初始化会员扩展
     *
     * @param userId   会员用户ID
     * @param tenantId 租户ID，可为空
     **/
    @PostMapping("/feign/member/userExt/initOnRegister")
    void initOnRegister(@RequestParam("userId") String userId,
                        @RequestParam(value = "tenantId", required = false) String tenantId);

    /**
     * 客户端用户删除后扣减注册用户统计
     */
    @PostMapping("/feign/member/userExt/onClientUsersDeleted")
    void onClientUsersDeleted(@RequestParam("count") int count);

    /**
     * 注册时绑定推荐人
     *
     * @param userId       新注册会员用户ID
     * @param parentUserId 推荐人用户ID
     **/
    @PostMapping("/feign/member/userExt/bindReferrerOnRegister")
    void bindReferrerOnRegister(@RequestParam("userId") String userId,
                                @RequestParam("parentUserId") String parentUserId);

    @PostMapping("/feign/member/userExt/consumeBalanceForOrder")
    void consumeBalanceForOrder(@RequestBody MemberBalanceChangeParam param);

    @PostMapping("/feign/member/userExt/refundBalanceForOrder")
    void refundBalanceForOrder(@RequestBody MemberBalanceChangeParam param);
}
