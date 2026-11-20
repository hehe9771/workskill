/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.handler.CommonSm4CbcTypeHandler;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 培训会议参会人
 **/
@Getter
@Setter
@TableName(value = "shop_meeting_attendee", autoResultMap = true)
public class ShopMeetingAttendee extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "报名单ID")
    private Long signupId;

    @Schema(description = "会议ID")
    private Long meetingId;

    @Schema(description = "参会会员ID")
    private Long memberId;

    @Schema(description = "参会人用户编码")
    private Integer userCode;

    @Schema(description = "参会人姓名快照")
    private String memberName;

    @TableField(typeHandler = CommonSm4CbcTypeHandler.class)
    @Schema(description = "报名电话，SM4存储")
    private String phone;

    @Schema(description = "MALE/FEMALE")
    private String gender;

    @Schema(description = "省地区ID")
    private Long provinceId;

    @Schema(description = "市地区ID")
    private Long cityId;

    @Schema(description = "区地区ID")
    private Long districtId;

    @Schema(description = "省")
    private String provinceName;

    @Schema(description = "市")
    private String cityName;

    @Schema(description = "区")
    private String districtName;

    @Schema(description = "套餐商品ID")
    private Long productId;

    @Schema(description = "套餐规格ID")
    private Long skuId;

    @Schema(description = "套餐名称快照")
    private String productName;

    @Schema(description = "规格名称快照")
    private String skuName;

    @Schema(description = "单价快照")
    private BigDecimal price;

    @Schema(description = "订单商品行ID")
    private Long orderProductId;

    @Schema(description = "ACTIVE占用中/RELEASED已释放")
    private String status;
}
