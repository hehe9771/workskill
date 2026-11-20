/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.team.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户团队统计
 */
@Getter
@Setter
@TableName("user_team_stat")
public class UserTeamStat {

    @TableId
    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "直推人数")
    private Integer directCount;

    @Schema(description = "伞下人数不含自己")
    private Integer teamCount;

    @Schema(description = "伞下业绩")
    private BigDecimal teamAmount;

    @Schema(description = "统计版本")
    private Long statVersion;

    @Schema(description = "更新时间")
    private Date updateTime;
}
