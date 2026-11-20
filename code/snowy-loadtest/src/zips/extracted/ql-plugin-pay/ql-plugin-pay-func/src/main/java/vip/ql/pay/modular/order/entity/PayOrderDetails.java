/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 订单明细实体
 *
 * @author yubaoshan
 **/
@Getter
@Setter
@TableName("PAY_ORDER_DETAILS")
public class PayOrderDetails extends CommonEntity {

    /** id */
    @Schema(description = "id")
    private Long id;

    /** 租户id */
    @Schema(description = "租户id")
    private String tenantId;

    /** 订单id */
    @Schema(description = "订单id")
    private Long orderId;

    /** 产品id */
    @Schema(description = "产品id")
    private Long productId;

    /** 产品名称 */
    @Schema(description = "产品名称")
    private String productName;

    /** 产品价格 */
    @Schema(description = "产品价格")
    private String productAmount;

    /** 产品数量 */
    @Schema(description = "产品数量")
    private Integer productCount;
}
