/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.cart.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * C端购物车结算预检结果。
 */
@Getter
@Setter
public class MemberUserCartCheckoutResult {

    @Schema(description = "是否可结算")
    private boolean ok;

    @Schema(description = "预检行")
    private List<MemberUserCartCheckoutLine> lines;

    /**
     * 结算预检行。
     */
    @Getter
    @Setter
    public static class MemberUserCartCheckoutLine {

        @Schema(description = "购物车ID")
        private Long cartId;

        @Schema(description = "商品名称")
        private String productName;

        @Schema(description = "失效原因")
        private String invalidReason;

        @Schema(description = "失效说明")
        private String invalidMessage;
    }
}
