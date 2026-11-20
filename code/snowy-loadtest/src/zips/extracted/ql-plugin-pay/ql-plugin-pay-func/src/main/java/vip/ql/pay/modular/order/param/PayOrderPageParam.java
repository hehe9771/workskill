/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 订单查询参数
 *
 * @author xuyuxiang
 */
@Getter
@Setter
public class PayOrderPageParam {

    /** 当前页 */
    @Schema(description = "当前页码")
    private Integer current;

    /** 每页条数 */
    @Schema(description = "每页条数")
    private Integer size;

    /** 排序字段 */
    @Schema(description = "排序字段，字段驼峰名称，如：userName")
    private String sortField;

    /** 排序方式 */
    @Schema(description = "排序方式，升序：ASCEND；降序：DESCEND")
    private String sortOrder;

    /** 订单关键词 */
    @Schema(description = "订单关键词")
    private String searchKey;

    /** 支付平台 */
    @Schema(description = "支付平台")
    private String payPlatform;

    /** 支付状态 */
    @Schema(description = "支付状态")
    private String payStatus;

    /** 是否有退款 */
    @Schema(description = "是否有退款")
    private String hasRefund;

    /** 支付开始时间 */
    @Schema(description = "支付开始时间")
    private String startPayTime;

    /** 支付结束时间 */
    @Schema(description = "支付结束时间")
    private String endPayTime;

    /** 创建开始时间 */
    @Schema(description = "创建开始时间")
    private String startCreateTime;

    /** 创建结束时间 */
    @Schema(description = "创建结束时间")
    private String endCreateTime;
}
