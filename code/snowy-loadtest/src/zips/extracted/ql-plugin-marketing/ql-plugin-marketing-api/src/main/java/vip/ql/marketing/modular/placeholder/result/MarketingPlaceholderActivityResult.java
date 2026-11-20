/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.placeholder.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 营销占位活动列表项
 **/
@Getter
@Setter
public class MarketingPlaceholderActivityResult {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "活动名称")
    private String activityName;

    @Schema(description = "状态")
    private String status;
}
