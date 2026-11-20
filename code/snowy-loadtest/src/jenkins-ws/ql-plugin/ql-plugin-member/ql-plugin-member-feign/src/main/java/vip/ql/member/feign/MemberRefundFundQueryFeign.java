/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import vip.ql.common.consts.FeignConstant;
import vip.ql.member.api.param.MemberRefundFundRechargeQueryParam;
import vip.ql.member.modular.refundfund.entity.MemberRefundFundLog;

import java.util.List;

@FeignClient(name = FeignConstant.MEMBER_APP, contextId = "MemberRefundFundQueryFeign", primary = false)
public interface MemberRefundFundQueryFeign {

    @PostMapping("/feign/member/refundFund/countForRecharge")
    long countForRecharge(@RequestBody MemberRefundFundRechargeQueryParam param);

    @PostMapping("/feign/member/refundFund/listLatestForRecharge")
    List<MemberRefundFundLog> listLatestForRecharge(@RequestBody MemberRefundFundRechargeQueryParam param);
}
