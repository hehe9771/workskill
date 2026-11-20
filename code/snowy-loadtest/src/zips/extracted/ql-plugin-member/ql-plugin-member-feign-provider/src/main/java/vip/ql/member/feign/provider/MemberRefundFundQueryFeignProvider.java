/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.feign.provider;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.member.api.MemberRefundFundQueryApi;
import vip.ql.member.api.param.MemberRefundFundRechargeQueryParam;
import vip.ql.member.feign.MemberRefundFundQueryFeign;
import vip.ql.member.modular.refundfund.entity.MemberRefundFundLog;

import java.util.List;

@RestController
public class MemberRefundFundQueryFeignProvider implements MemberRefundFundQueryFeign {

    @Resource(name = "memberRefundFundQueryApiProvider")
    private MemberRefundFundQueryApi memberRefundFundQueryApi;

    @Override
    public long countForRecharge(MemberRefundFundRechargeQueryParam param) {
        MemberRefundFundRechargeQueryParam query = param == null ? new MemberRefundFundRechargeQueryParam() : param;
        return memberRefundFundQueryApi.countForRecharge(query.getUserIds(), query.getOrderNo());
    }

    @Override
    public List<MemberRefundFundLog> listLatestForRecharge(MemberRefundFundRechargeQueryParam param) {
        MemberRefundFundRechargeQueryParam query = param == null ? new MemberRefundFundRechargeQueryParam() : param;
        int limit = query.getLimit() == null ? 0 : query.getLimit();
        return memberRefundFundQueryApi.listLatestForRecharge(query.getUserIds(), query.getOrderNo(), limit);
    }
}
