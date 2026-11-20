/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.horn.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 云喇叭新增
 */
@Getter
@Setter
public class ShopHornAddParam {

    @Schema(description = "标题")
    @NotBlank(message = "标题不能为空")
    private String subject;

    @Schema(description = "状态 ENABLE/DISABLE")
    private String status;

    @Schema(description = "厂商设备号")
    @NotBlank(message = "设备号不能为空")
    private String devId;

    @Schema(description = "绑定类型")
    @NotBlank(message = "绑定类型不能为空")
    private String modelName;

    @Schema(description = "绑定业务ID")
    @NotBlank(message = "绑定业务ID不能为空")
    private String modelId;

    @Schema(description = "播报文案")
    @NotBlank(message = "播报文案不能为空")
    private String message;
}
