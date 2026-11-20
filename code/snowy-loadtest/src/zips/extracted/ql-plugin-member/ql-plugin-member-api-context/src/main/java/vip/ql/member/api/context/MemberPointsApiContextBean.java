/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.context;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import vip.ql.member.api.MemberPointsApi;
import vip.ql.member.api.param.MemberPointsChangeParam;
import vip.ql.member.feign.MemberPointsFeign;

@Component
@Primary
@RequiredArgsConstructor
@ConditionalOnMissingBean(name = "memberPointsApiProvider")
public class MemberPointsApiContextBean implements MemberPointsApi {

    private final MemberPointsFeign memberPointsFeign;

    @Override
    public void creditPoints(Long userId, int points, String scene, Long orderId, String orderNo, String bizId,
                             String remark) {
        MemberPointsChangeParam param = new MemberPointsChangeParam();
        param.setUserId(userId);
        param.setPoints(points);
        param.setScene(scene);
        param.setOrderId(orderId);
        param.setOrderNo(orderNo);
        param.setBizId(bizId);
        param.setRemark(remark);
        memberPointsFeign.creditPoints(param);
    }

    @Override
    public int debitPoints(Long userId, int points, String scene, Long orderId, String orderNo, String bizId,
                           String remark, boolean strict) {
        MemberPointsChangeParam param = new MemberPointsChangeParam();
        param.setUserId(userId);
        param.setPoints(points);
        param.setScene(scene);
        param.setOrderId(orderId);
        param.setOrderNo(orderNo);
        param.setBizId(bizId);
        param.setRemark(remark);
        param.setStrict(strict);
        return memberPointsFeign.debitPoints(param);
    }
}
