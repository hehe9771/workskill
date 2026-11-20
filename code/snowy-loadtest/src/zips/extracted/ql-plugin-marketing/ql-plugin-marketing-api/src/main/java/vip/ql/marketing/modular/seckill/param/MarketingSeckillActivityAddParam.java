/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * 秒杀活动添加参数
 **/
@Getter
@Setter
public class MarketingSeckillActivityAddParam {

    @Schema(description = "活动名称")
    @NotBlank(message = "活动名称不能为空")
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

    @Schema(description = "关联时段ID列表")
    private List<Long> timeSlotIdList;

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
}
