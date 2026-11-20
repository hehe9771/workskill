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
 * 推荐人改绑重建任务（id 由 IdWorker.getId() 发号）
 */
@Getter
@Setter
@TableName("user_team_rebind_task")
public class UserTeamRebindTask {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "被改绑用户ID")
    private Long userId;

    @Schema(description = "原上级用户ID")
    private Long oldParentUserId;

    @Schema(description = "新上级用户ID")
    private Long newParentUserId;

    @Schema(description = "目标改绑版本")
    private Long targetVersion;

    @Schema(description = "任务状态 PENDING/RUNNING/SUCCESS/FAILED/CANCELLED")
    private String status;

    @Schema(description = "改绑瞬间伞下人数快照")
    private Integer subtreeCountSnap;

    @Schema(description = "改绑瞬间伞下业绩快照")
    private BigDecimal subtreeAmountSnap;

    @Schema(description = "分批游标")
    private Long cursorDescendantId;

    @Schema(description = "祖先人数/业绩增量是否已应用 0否 1是")
    private Integer statApplied;

    @Schema(description = "批大小")
    private Integer batchSize;

    @Schema(description = "重试次数")
    private Integer retryCount;

    @Schema(description = "最大重试次数")
    private Integer maxRetry;

    @Schema(description = "错误信息")
    private String errorMsg;

    @Schema(description = "锁定者")
    private String lockedBy;

    @Schema(description = "锁定时间")
    private Date lockedTime;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "更新时间")
    private Date updateTime;

    @Schema(description = "完成时间")
    private Date finishTime;
}
