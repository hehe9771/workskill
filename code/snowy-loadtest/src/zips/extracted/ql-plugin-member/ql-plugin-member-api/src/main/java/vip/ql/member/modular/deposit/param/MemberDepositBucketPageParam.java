/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.deposit.param;

import lombok.Getter;
import lombok.Setter;

/**
 * 会员押金桶分页查询参数
 */
@Getter
@Setter
public class MemberDepositBucketPageParam {
    private Integer current;
    private Integer size;
    private Long userId;
    private Long productId;
}
