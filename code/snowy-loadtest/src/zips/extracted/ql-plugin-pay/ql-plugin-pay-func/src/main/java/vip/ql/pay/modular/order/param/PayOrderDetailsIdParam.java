/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 订单明细Id参数
 *
 * @author yubaoshan
 **/
@Getter
@Setter
public class PayOrderDetailsIdParam {

    /** id */
    @Schema(description = "id")
    @NotNull(message = "id不能为空")
    private Long id;
}
