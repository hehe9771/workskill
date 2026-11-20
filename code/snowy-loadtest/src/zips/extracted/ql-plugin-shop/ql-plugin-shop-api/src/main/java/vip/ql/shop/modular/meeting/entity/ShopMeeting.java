/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.util.Date;
import java.util.List;

/**
 * 培训会议
 **/
@Getter
@Setter
@TableName("shop_meeting")
public class ShopMeeting extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "介绍图")
    private String coverUrl;

    @Schema(description = "会议开始")
    private Date startTime;

    @Schema(description = "会议结束")
    private Date endTime;

    @Schema(description = "地点")
    private String location;

    @Schema(description = "富文本介绍")
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String content;

    @Schema(description = "是否必须选套餐 Y/N")
    private String productRequired;

    @Schema(description = "人数上限，空表示不限制")
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Integer capacity;

    @Schema(description = "当前占用人数")
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private Integer occupiedCount;

    @Schema(description = "报名区间开始")
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Date signupStart;

    @Schema(description = "报名区间结束")
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Date signupEnd;

    @Schema(description = "ON上架/OFF下架")
    private String status;

    @TableField(exist = false)
    @Schema(description = "绑定规格")
    private List<ShopMeetingProduct> productList;
}
