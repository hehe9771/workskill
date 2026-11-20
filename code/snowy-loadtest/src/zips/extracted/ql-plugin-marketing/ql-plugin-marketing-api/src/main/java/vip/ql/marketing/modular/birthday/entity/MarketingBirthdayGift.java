/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.birthday.entity;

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
 * 生日有礼任务实体
 **/
@Getter
@Setter
@TableName("marketing_birthday_gift")
public class MarketingBirthdayGift extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "任务名称")
    private String taskName;

    @Schema(description = "任务类型")
    private String taskType;

    @Schema(description = "有效期类型")
    private String validityType;

    @Schema(description = "有效开始时间")
    private Date validStartTime;

    @Schema(description = "有效结束时间")
    private Date validEndTime;

    @Schema(description = "生日范围")
    private String birthdayRange;

    @Schema(description = "推送时段类型")
    private String pushTimeType;

    @Schema(description = "推送开始时段")
    private String pushTimeStart;

    @Schema(description = "推送结束时段")
    private String pushTimeEnd;

    @Schema(description = "提前推送天数")
    private Integer pushAdvanceDays;

    @Schema(description = "推送人群类型")
    private String audienceType;

    @Schema(description = "指定人群标识")
    private String audienceScopeIds;

    @Schema(description = "是否赠优惠券")
    private String giftCouponEnabled;

    @Schema(description = "优惠券ID")
    private String couponIds;

    @Schema(description = "是否赠送积分")
    private String giftPointsEnabled;

    @Schema(description = "赠送积分数")
    private Integer giftPoints;

    @Schema(description = "是否多倍积分")
    private String multiPointsEnabled;

    @Schema(description = "多倍积分倍数")
    private BigDecimal multiPointsRate;

    @Schema(description = "是否赠送余额")
    private String giftBalanceEnabled;

    @Schema(description = "赠送余额")
    private BigDecimal giftBalance;

    @Schema(description = "是否全场包邮")
    private String freeShippingEnabled;

    @Schema(description = "消息提醒")
    private String pushChannelMessage;

    @Schema(description = "弹框广告")
    private String pushChannelPopup;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "排序")
    private Integer sortCode;

    @TableField(exist = false)
    @Schema(description = "赠送内容摘要")
    private String giftContentSummary;

    @TableField(exist = false)
    @Schema(description = "推送渠道摘要")
    private String pushChannelSummary;

    @TableField(exist = false)
    @Schema(description = "有效期摘要")
    private String validitySummary;

    @TableField(exist = false)
    @Schema(description = "优惠券ID列表")
    private java.util.List<Long> couponIdList;

    @TableField(exist = false)
    @Schema(description = "指定人群列表")
    private java.util.List<Long> audienceScopeIdList;
}
