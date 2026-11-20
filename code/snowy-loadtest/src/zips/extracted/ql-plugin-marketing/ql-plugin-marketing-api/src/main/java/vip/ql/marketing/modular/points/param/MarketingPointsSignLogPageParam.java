/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 营销积分签到流水分页查询参数
 */
@Getter
@Setter
public class MarketingPointsSignLogPageParam {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "签到日起")
    private String signDateBegin;

    @Schema(description = "签到日止")
    private String signDateEnd;
}
