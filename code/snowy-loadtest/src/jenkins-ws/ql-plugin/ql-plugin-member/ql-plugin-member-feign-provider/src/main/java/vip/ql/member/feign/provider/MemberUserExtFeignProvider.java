/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.feign.provider;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.biz.api.MemberUserExtApi;
import vip.ql.biz.api.param.MemberBalanceChangeParam;
import vip.ql.biz.feign.MemberUserExtFeign;

/**
 * 会员扩展Feign提供者
 * <p>
 * 暴露在 ql-member-app，将 Feign 请求委托给 {@link MemberUserExtApi} 本地实现。
 *
 * @author lyq
 **/
@RestController
public class MemberUserExtFeignProvider implements MemberUserExtFeign {

    @Resource(name = "memberUserExtApiProvider")
    private MemberUserExtApi memberUserExtApi;

    /**
     * 注册时初始化会员扩展
     **/
    @Override
    public void initOnRegister(String userId, String tenantId) {
        memberUserExtApi.initOnRegister(userId, tenantId);
    }

    @Override
    public void onClientUsersDeleted(int count) {
        memberUserExtApi.onClientUsersDeleted(count);
    }

    /**
     * 注册时绑定推荐人
     **/
    @Override
    public void bindReferrerOnRegister(String userId, String parentUserId) {
        memberUserExtApi.bindReferrerOnRegister(userId, parentUserId);
    }

    @Override
    public void consumeBalanceForOrder(MemberBalanceChangeParam param) {
        memberUserExtApi.consumeBalanceForOrder(param.getUserId(), param.getAmount(),
                param.getOrderId(), param.getOrderNo(), param.getRemark());
    }

    @Override
    public void refundBalanceForOrder(MemberBalanceChangeParam param) {
        memberUserExtApi.refundBalanceForOrder(param.getUserId(), param.getAmount(),
                param.getOrderId(), param.getOrderNo(), param.getRemark(), param.getBizId());
    }
}
