/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 占座结果。应付为 0 时 needPay 为 false，且没有订单。
 **/
@Getter
@Setter
public class ShopMeetingReserveResult {

    @Schema(description = "报名单ID")
    private Long signupId;

    @Schema(description = "是否需要支付")
    private boolean needPay;

    @Schema(description = "应付金额")
    private BigDecimal payAmount;

    @Schema(description = "订单ID，免支付时为空")
    private Long orderId;

    @Schema(description = "订单号，免支付时为空")
    private String orderNo;

    @Schema(description = "选了套餐的参会人，顺序与提交一致")
    private List<Line> lines = new ArrayList<>();

    @Getter
    @Setter
    public static class Line {

        @Schema(description = "参会人ID")
        private Long attendeeId;

        @Schema(description = "参会会员ID")
        private Long memberId;

        @Schema(description = "商品ID")
        private Long productId;

        @Schema(description = "规格ID")
        private Long skuId;

        @Schema(description = "套餐名称")
        private String productName;

        @Schema(description = "规格名")
        private String skuName;

        @Schema(description = "现价")
        private BigDecimal price;
    }
}
