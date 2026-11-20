/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.feign.provider;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.member.api.MemberPointsApi;
import vip.ql.member.api.param.MemberPointsChangeParam;
import vip.ql.member.feign.MemberPointsFeign;

@RestController
public class MemberPointsFeignProvider implements MemberPointsFeign {

    @Resource(name = "memberPointsApiProvider")
    private MemberPointsApi memberPointsApi;

    @Override
    public void creditPoints(MemberPointsChangeParam param) {
        memberPointsApi.creditPoints(param.getUserId(), param.getPoints(), param.getScene(),
                param.getOrderId(), param.getOrderNo(), param.getBizId(), param.getRemark());
    }

    @Override
    public int debitPoints(MemberPointsChangeParam param) {
        return memberPointsApi.debitPoints(param.getUserId(), param.getPoints(), param.getScene(),
                param.getOrderId(), param.getOrderNo(), param.getBizId(), param.getRemark(), param.isStrict());
    }
}
