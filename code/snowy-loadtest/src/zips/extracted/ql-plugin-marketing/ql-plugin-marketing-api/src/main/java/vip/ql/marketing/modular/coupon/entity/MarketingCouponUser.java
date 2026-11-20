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
 * 用户优惠券领取记录
 **/
@Getter
@Setter
@TableName("marketing_coupon_user")
public class MarketingCouponUser extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "优惠券ID")
    private Long couponId;

    @Schema(description = "C端用户ID")
    private Long userId;

    @TableField(exist = false)
    @Schema(description = "用户编号（CID）")
    private Integer cid;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "用户头像")
    private String userAvatar;

    @Schema(description = "领取方式")
    private String receiveType;

    @Schema(description = "领取时间")
    private Date receiveTime;

    @Schema(description = "使用时间")
    private Date useTime;

    @Schema(description = "使用状态")
    private String useStatus;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "抵扣金额")
    private BigDecimal discountAmount;

    @Schema(description = "有效开始")
    private Date validStartTime;

    @Schema(description = "有效结束")
    private Date validEndTime;

    @TableField(exist = false)
    @Schema(description = "优惠券名称")
    private String couponName;

    @TableField(exist = false)
    @Schema(description = "优惠券类型")
    private String couponType;

    @TableField(exist = false)
    @Schema(description = "面值")
    private BigDecimal faceValue;
}
