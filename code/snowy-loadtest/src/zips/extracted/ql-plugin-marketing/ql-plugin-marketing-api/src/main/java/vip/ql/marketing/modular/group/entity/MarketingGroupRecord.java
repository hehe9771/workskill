/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.group.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 拼团开团记录
 **/
@Getter
@Setter
@TableName("marketing_group_record")
public class MarketingGroupRecord extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "拼团活动ID")
    private Long activityId;

    @Schema(description = "团长用户ID")
    private Long leaderUserId;

    @Schema(description = "团长昵称")
    private String leaderUserName;

    @Schema(description = "团长头像")
    private String leaderUserAvatar;

    @Schema(description = "成团人数")
    private Integer groupSize;

    @Schema(description = "当前人数")
    private Integer currentSize;

    @Schema(description = "开团时间")
    private Date startTime;

    @Schema(description = "结束时间")
    private Date endTime;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "支付金额")
    private BigDecimal payAmount;

    @TableField(exist = false)
    @Schema(description = "参团成员")
    private List<MarketingGroupParticipant> participantList;
}
