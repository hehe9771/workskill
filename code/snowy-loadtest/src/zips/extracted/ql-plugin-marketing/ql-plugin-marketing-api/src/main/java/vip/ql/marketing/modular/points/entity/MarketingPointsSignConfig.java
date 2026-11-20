/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 积分每日签到配置（与首单红包 member_first_order_sign 分离）
 */
@Getter
@Setter
@TableName("marketing_points_sign_config")
public class MarketingPointsSignConfig extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "是否开启 Y/N")
    private String enabled;

    @Schema(description = "周期天数")
    private Integer cycleDays;

    @Schema(description = "断签是否重置 Y/N")
    private String resetOnBreak;

    @Schema(description = "阶梯规则JSON")
    private String rulesJson;
}
