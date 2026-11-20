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

/**
 * 拼团参与记录
 **/
@Getter
@Setter
@TableName("marketing_group_participant")
public class MarketingGroupParticipant extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "拼团活动ID")
    private Long activityId;

    @Schema(description = "开团记录ID")
    private Long recordId;

    @Schema(description = "用户ID")
    private Long userId;

    @TableField(exist = false)
    @Schema(description = "用户编号（CID）")
    private Integer cid;

    @Schema(description = "用户昵称")
    private String userName;

    @Schema(description = "手机号")
    private String userPhone;

    @Schema(description = "头像")
    private String userAvatar;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "支付金额")
    private BigDecimal payAmount;

    @Schema(description = "支付时间")
    private Date payTime;

    @Schema(description = "是否团长")
    private String isLeader;
}
