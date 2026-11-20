/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 会员佣金明细行
 */
@Getter
@Setter
public class MemberUserCommissionItemResult {

    @Schema(description = "分佣明细ID")
    private Long id;

    @Schema(description = "订单编号")
    private String orderNo;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "下单用户ID")
    private Long buyerUserId;

    @Schema(description = "下单用户编号（CID）")
    private Integer buyerCid;

    @Schema(description = "商品摘要")
    private String productSummary;

    @Schema(description = "订单实付金额")
    private BigDecimal payAmount;

    @Schema(description = "佣金金额")
    private BigDecimal commissionAmount;

    @Schema(description = "订单类型：体验单 / 复购单")
    private String orderTypeLabel;

    @Schema(description = "场景：推广佣金 / 后台操作 / 签到佣金 / 拓客佣金 / 商城分润 / 配送费 / 仓储费")
    private String sceneLabel;

    @Schema(description = "状态：pending/settled/failed")
    private String status;

    @Schema(description = "来源：mall=商城订单分佣，biz=招商身份分佣")
    private String sourceType;

    @Schema(description = "创建时间（yyyy-MM-dd HH:mm:ss）")
    private String createTime;
}
