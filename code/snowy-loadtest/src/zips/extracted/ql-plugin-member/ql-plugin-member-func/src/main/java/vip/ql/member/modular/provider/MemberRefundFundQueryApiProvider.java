/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.provider;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import vip.ql.member.api.MemberRefundFundQueryApi;
import vip.ql.member.modular.refundfund.entity.MemberRefundFundLog;
import vip.ql.member.modular.refundfund.service.MemberRefundFundLogService;

import java.util.List;

/**
 * 会员服务本地实现。业务服务不装这个类，改走 Feign。
 */
@Component("memberRefundFundQueryApiProvider")
public class MemberRefundFundQueryApiProvider implements MemberRefundFundQueryApi {

    @Resource
    private MemberRefundFundLogService memberRefundFundLogService;

    @Override
    public long countForRecharge(List<Long> userIds, String orderNo) {
        return memberRefundFundLogService.countForRecharge(userIds, orderNo);
    }

    @Override
    public List<MemberRefundFundLog> listLatestForRecharge(List<Long> userIds, String orderNo, int limit) {
        return memberRefundFundLogService.listLatestForRecharge(userIds, orderNo, limit);
    }
}
