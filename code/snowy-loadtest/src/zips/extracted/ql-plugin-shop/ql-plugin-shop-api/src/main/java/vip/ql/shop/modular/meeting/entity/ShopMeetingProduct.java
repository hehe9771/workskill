/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 培训会议绑定套餐
 **/
@Getter
@Setter
@TableName("shop_meeting_product")
public class ShopMeetingProduct extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "会议ID")
    private Long meetingId;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "规格ID")
    private Long skuId;

    @Schema(description = "排序")
    private Integer sortCode;
}
