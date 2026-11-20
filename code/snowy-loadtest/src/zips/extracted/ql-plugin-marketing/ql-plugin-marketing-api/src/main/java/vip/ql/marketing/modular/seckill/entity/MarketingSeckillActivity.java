/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.entity;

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
 * 秒杀活动实体
 **/
@Getter
@Setter
@TableName("marketing_seckill_activity")
public class MarketingSeckillActivity extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "活动名称")
    private String activityName;

    @Schema(description = "氛围图")
    private String activityImage;

    @Schema(description = "活动开始日期")
    private Date activityStartDate;

    @Schema(description = "活动结束日期")
    private Date activityEndDate;

    @Schema(description = "每日开始 HH:mm:ss")
    private String dailyStartTime;

    @Schema(description = "每日结束 HH:mm:ss")
    private String dailyEndTime;

    @Schema(description = "关联时段ID逗号分隔")
    private String timeSlotIds;

    @Schema(description = "每人每日限购0不限")
    private Integer dailyBuyLimit;

    @Schema(description = "活动总限购0不限")
    private Integer totalBuyLimit;

    @Schema(description = "上架状态 ON/OFF")
    private String listingStatus;

    @Schema(description = "是否推荐 YES/NO")
    private String isRecommend;

    @Schema(description = "排序")
    private Integer sortCode;

    @TableField(exist = false)
    @Schema(description = "关联时段ID列表")
    private List<Long> timeSlotIdList;

    @TableField(exist = false)
    @Schema(description = "关联时段名称")
    private String timeSlotNames;
}
