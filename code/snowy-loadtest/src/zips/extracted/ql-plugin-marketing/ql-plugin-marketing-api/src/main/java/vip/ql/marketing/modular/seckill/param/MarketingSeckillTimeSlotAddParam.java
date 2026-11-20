/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 秒杀时间段添加参数
 **/
@Getter
@Setter
public class MarketingSeckillTimeSlotAddParam {

    @Schema(description = "场次名称")
    @NotBlank(message = "场次名称不能为空")
    private String slotName;

    @Schema(description = "展示图")
    private String slotImage;

    @Schema(description = "描述")
    private String slotDesc;

    @Schema(description = "开始时间 HH:mm:ss")
    @NotBlank(message = "开始时间不能为空")
    private String startTime;

    @Schema(description = "结束时间 HH:mm:ss")
    @NotBlank(message = "结束时间不能为空")
    private String endTime;

    @Schema(description = "状态 ENABLED/DISABLED")
    private String status;

    @Schema(description = "排序")
    private Integer sortCode;
}
