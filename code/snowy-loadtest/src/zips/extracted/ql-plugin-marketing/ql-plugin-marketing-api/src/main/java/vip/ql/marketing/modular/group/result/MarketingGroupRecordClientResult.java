/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.group.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * C端公开拼团记录，不包含用户标识、订单及支付信息。
 */
@Getter
@Setter
public class MarketingGroupRecordClientResult {

    @Schema(description = "拼团记录ID")
    private Long id;

    @Schema(description = "拼团活动ID")
    private Long activityId;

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

    @Schema(description = "参团成员")
    private List<MarketingGroupParticipantClientResult> participantList;
}
