/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.util.Date;

/**
 * 积分每日签到记录
 */
@Getter
@Setter
@TableName("marketing_points_sign_log")
public class MarketingPointsSignLog extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "用户ID")
    private Long userId;

    @TableField(exist = false)
    @Schema(description = "用户编号（CID）")
    private Integer cid;

    @Schema(description = "签到日")
    private Date signDate;

    @Schema(description = "连续天数")
    private Integer consecutiveDays;

    @Schema(description = "获得积分")
    private Integer points;

    @Schema(description = "配置ID")
    private Long configId;

    @Schema(description = "账号")
    @TableField(exist = false)
    private String account;

    @Schema(description = "昵称")
    @TableField(exist = false)
    private String userName;
}
