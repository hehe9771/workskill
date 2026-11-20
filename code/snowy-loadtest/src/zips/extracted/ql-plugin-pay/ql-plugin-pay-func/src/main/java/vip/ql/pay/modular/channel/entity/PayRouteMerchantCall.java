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
 * 路由商户在某个场景下的轮询次数
 */
@Getter
@Setter
@TableName("PAY_ROUTE_MERCHANT_CALL")
public class PayRouteMerchantCall extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户id")
    private String tenantId;

    @Schema(description = "路由商户绑定ID")
    private Long routeMerchantId;

    @Schema(description = "场景桶键")
    private String payScene;

    @Schema(description = "该场景调用次数")
    private Long callCount;
}
