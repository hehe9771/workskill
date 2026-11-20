/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.refundfund.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.ql.member.modular.refundfund.param.MemberRefundFundConvertParam;
import vip.ql.member.modular.refundfund.param.MemberRefundFundLogPageParam;
import vip.ql.member.modular.refundfund.result.MemberRefundFundProfileResult;
import vip.ql.member.modular.refundfund.result.MemberRefundFundRecordResult;

/**
 * C端退款金（资料 / 流水 / 转余额）
 *
 * @author lyq
 */
public interface MemberRefundFundService {

    MemberRefundFundProfileResult profile(Long userId);

    Page<MemberRefundFundRecordResult> clientRecords(Long userId, MemberRefundFundLogPageParam pageParam);

    String convertToBalance(Long userId, MemberRefundFundConvertParam param);

    /** 退款金按 1:1 转入本人充值金。clientRequestId 幂等。 */
    String convertToRecharge(Long userId, MemberRefundFundConvertParam param);
}
