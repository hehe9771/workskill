/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 会员佣金明细分页参数
 */
@Getter
@Setter
public class MemberUserCommissionPageParam {

    @NotNull(message = "userId不能为空")
    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "当前页码")
    private Integer current;

    @Schema(description = "每页条数")
    private Integer size;

    @Schema(description = "下单用户编号（CID）")
    private String buyerCid;

    @Schema(description = "订单编号")
    private String orderNo;

    @Schema(description = "订单类型：FIRST 体验单，REPURCHASE 复购单")
    private String orderType;

    @Schema(description = "场景：PROMOTION 推广佣金，ADMIN 后台操作，SIGN 签到佣金，SHOP 商城分润，DELIVERY 配送费，WAREHOUSE 仓储费")
    private String scene;
}
