/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

/**
 * 首页秒杀专区参数
 **/
@Getter
@Setter
public class MarketingSeckillHomeZoneParam {

    @Pattern(regexp = "auto|fixed", message = "mode仅支持auto或fixed")
    private String mode = "auto";

    private Long activityId;

    private Long timeSlotId;

    @Schema(description = "秒杀商品ID，逗号分隔，最多10个")
    private String productIds;

    @Min(value = 1, message = "limit最小为1")
    @Max(value = 10, message = "limit最大为10")
    private Integer limit = 4;
}
