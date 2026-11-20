/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.param;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 充值记录查询退款金增减
 */
@Getter
@Setter
public class MemberRefundFundRechargeQueryParam {

    /** null 不限用户，空列表表示没有匹配用户 */
    private List<Long> userIds;

    private String orderNo;

    private Integer limit;
}
