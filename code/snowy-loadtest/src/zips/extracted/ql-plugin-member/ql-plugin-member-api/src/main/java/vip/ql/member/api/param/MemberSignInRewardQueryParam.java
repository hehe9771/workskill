/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.param;

import lombok.Getter;
import lombok.Setter;

import java.util.Collection;
import java.util.Date;

/**
 * 签到红包依赖的奖励流水查询参数。
 */
@Getter
@Setter
public class MemberSignInRewardQueryParam {

    private Long userId;
    private Long orderId;
    private Collection<Long> orderIds;
    private Long signPackageId;
    private Collection<Long> signPackageIds;
    private Date fromInclusive;
    private Date toInclusive;
}
