/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.result;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MemberCartSnapshot {
    private Long id;
    private Long userId;
    private Long productId;
    private Long skuId;
    private Integer quantity;
}
