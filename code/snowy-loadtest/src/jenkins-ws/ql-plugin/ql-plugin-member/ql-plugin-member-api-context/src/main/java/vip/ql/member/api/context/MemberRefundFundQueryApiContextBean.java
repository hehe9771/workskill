/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.context;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import vip.ql.member.api.MemberRefundFundQueryApi;
import vip.ql.member.api.param.MemberRefundFundRechargeQueryParam;
import vip.ql.member.feign.MemberRefundFundQueryFeign;
import vip.ql.member.modular.refundfund.entity.MemberRefundFundLog;

import java.util.List;

@Component
@Primary
@RequiredArgsConstructor
@ConditionalOnMissingBean(name = "memberRefundFundQueryApiProvider")
public class MemberRefundFundQueryApiContextBean implements MemberRefundFundQueryApi {

    private final MemberRefundFundQueryFeign memberRefundFundQueryFeign;

    @Override
    public long countForRecharge(List<Long> userIds, String orderNo) {
        return memberRefundFundQueryFeign.countForRecharge(query(userIds, orderNo, null));
    }

    @Override
    public List<MemberRefundFundLog> listLatestForRecharge(List<Long> userIds, String orderNo, int limit) {
        return memberRefundFundQueryFeign.listLatestForRecharge(query(userIds, orderNo, limit));
    }

    private static MemberRefundFundRechargeQueryParam query(List<Long> userIds, String orderNo, Integer limit) {
        MemberRefundFundRechargeQueryParam param = new MemberRefundFundRechargeQueryParam();
        param.setUserIds(userIds);
        param.setOrderNo(orderNo);
        param.setLimit(limit);
        return param;
    }
}
