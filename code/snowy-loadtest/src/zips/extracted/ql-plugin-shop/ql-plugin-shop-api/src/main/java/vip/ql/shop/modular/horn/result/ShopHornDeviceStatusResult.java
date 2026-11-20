/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.horn.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 厂商设备在线状态
 */
@Getter
@Setter
public class ShopHornDeviceStatusResult {

    @Schema(description = "设备号")
    private String devId;

    @Schema(description = "设备名称")
    private String deviceName;

    @Schema(description = "状态标识 online/offline/1")
    private String state;

    @Schema(description = "状态说明")
    private String stateLabel;

    @Schema(description = "注册时间")
    private String createDate;
}
