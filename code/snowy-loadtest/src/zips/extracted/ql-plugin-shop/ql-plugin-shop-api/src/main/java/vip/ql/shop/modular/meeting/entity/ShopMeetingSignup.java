/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 培训会议报名单
 **/
@Getter
@Setter
@TableName("shop_meeting_signup")
public class ShopMeetingSignup extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "报名编号")
    private String signupNo;

    @Schema(description = "会议ID")
    private Long meetingId;

    @Schema(description = "报名人用户ID")
    private Long buyerUserId;

    @Schema(description = "报名人用户编码")
    private Integer buyerCid;

    @Schema(description = "报名人姓名快照")
    private String buyerName;

    @Schema(description = "PENDING_PAY/CONFIRMED/CLOSED")
    private String status;

    @Schema(description = "订单ID，应付为0时为空")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "套餐单价合计")
    private BigDecimal payAmount;

    @Schema(description = "本次参会人数")
    private Integer attendeeCount;
}
