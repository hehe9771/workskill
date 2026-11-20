/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.address.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 会员收货地址查询参数
 */
@Getter
@Setter
public class MemberUserAddressPageParam {

    @Schema(description = "当前页码")
    private Integer current;

    @Schema(description = "每页条数")
    private Integer size;

    @Schema(description = "排序字段")
    private String sortField;

    @Schema(description = "排序方式")
    private String sortOrder;

    @Schema(description = "C端用户ID")
    private Long userId;

    @Schema(description = "收货人")
    private String receiverName;
}
