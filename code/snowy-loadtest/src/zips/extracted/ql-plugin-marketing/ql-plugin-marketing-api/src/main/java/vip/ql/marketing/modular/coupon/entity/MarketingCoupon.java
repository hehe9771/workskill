/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.coupon.entity;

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
 * 优惠券实体
 **/
@Getter
@Setter
@TableName("marketing_coupon")
public class MarketingCoupon extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "优惠券名称")
    private String couponName;

    @Schema(description = "类型：FULL_REDUCTION满减 DISCOUNT折扣")
    private String couponType;

    @Schema(description = "种类：NORMAL普通 MEMBER会员")
    private String couponCategory;

    @Schema(description = "领取方式")
    private String receiveType;

    @Schema(description = "适用类型")
    private String applyType;

    @Schema(description = "面值")
    private BigDecimal faceValue;

    @Schema(description = "门槛类型")
    private String thresholdType;

    @Schema(description = "最低消费金额")
    private BigDecimal minAmount;

    @Schema(description = "使用时间类型")
    private String validType;

    @Schema(description = "领取后有效天数")
    private Integer validDays;

    @Schema(description = "使用开始时间")
    private Date validStartTime;

    @Schema(description = "使用结束时间")
    private Date validEndTime;

    @Schema(description = "领取时间类型")
    private String receiveTimeType;

    @Schema(description = "领取开始时间")
    private Date receiveStartTime;

    @Schema(description = "领取结束时间")
    private Date receiveEndTime;

    @Schema(description = "是否限量")
    private String isLimited;

    @Schema(description = "发放总量")
    private Integer totalCount;

    @Schema(description = "剩余数量")
    private Integer remainCount;

    @Schema(description = "已领取数量")
    private Integer receiveCount;

    @Schema(description = "已使用数量")
    private Integer usedCount;

    @Schema(description = "每人限领")
    private Integer limitPerUser;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "适用范围ID")
    private String applyScopeIds;

    @Schema(description = "排序")
    private Integer sortCode;

    @TableField(exist = false)
    @Schema(description = "适用范围名称")
    private String applyScopeNames;

    @TableField(exist = false)
    @Schema(description = "是否可领取")
    private Boolean canReceive;

    @TableField(exist = false)
    @Schema(description = "用户已领数量")
    private Integer userReceivedCount;
}
