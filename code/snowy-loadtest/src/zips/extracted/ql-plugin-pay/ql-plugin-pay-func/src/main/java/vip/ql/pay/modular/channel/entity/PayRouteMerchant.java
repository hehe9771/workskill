/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 路由规则关联商户
 */
@Getter
@Setter
@TableName("PAY_ROUTE_MERCHANT")
public class PayRouteMerchant extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户id")
    private String tenantId;

    @Schema(description = "路由规则ID")
    private Long ruleId;

    @Schema(description = "商户ID")
    private Long merchantId;

    @Schema(description = "权重")
    private Integer weight;

    @Schema(description = "状态 0禁用 1启用")
    private Integer status;

    @Schema(description = "轮询调用次数")
    private Long callCount;
}
