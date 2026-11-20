/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.provider;

import jakarta.annotation.Resource;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import vip.ql.member.api.MemberPointsApi;
import vip.ql.member.modular.user.service.MemberUserExtService;

/**
 * 会员积分 API 实现。
 *
 * @author lyq
 */
@Service("memberPointsApiProvider")
@Primary
public class MemberPointsApiProvider implements MemberPointsApi {

    @Resource
    private MemberUserExtService memberUserExtService;

    @Override
    public void creditPoints(Long userId, int points, String scene, Long orderId, String orderNo, String bizId,
                             String remark) {
        memberUserExtService.creditPoints(userId, points, scene, orderId, orderNo, bizId, remark);
    }

    @Override
    public int debitPoints(Long userId, int points, String scene, Long orderId, String orderNo, String bizId,
                           String remark, boolean strict) {
        return memberUserExtService.debitPoints(userId, points, scene, orderId, orderNo, bizId, remark, strict);
    }
}
