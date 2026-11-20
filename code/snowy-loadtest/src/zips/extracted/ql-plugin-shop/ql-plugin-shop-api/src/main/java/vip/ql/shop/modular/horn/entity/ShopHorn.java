/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.horn.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 云喇叭设备绑定
 */
@Getter
@Setter
@TableName("shop_horn")
public class ShopHorn extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "标题")
    private String subject;

    @Schema(description = "状态 ENABLE/DISABLE")
    private String status;

    @Schema(description = "厂商设备号")
    private String devId;

    @Schema(description = "绑定类型 supplier_horn/station_horn/employee_horn/water_horn/plat_horn")
    private String modelName;

    @Schema(description = "绑定业务ID")
    private String modelId;

    @Schema(description = "播报文案")
    private String message;
}
