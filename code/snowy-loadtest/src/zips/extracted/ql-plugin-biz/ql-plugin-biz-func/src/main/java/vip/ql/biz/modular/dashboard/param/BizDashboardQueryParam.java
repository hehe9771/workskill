/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.dashboard.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 经营驾驶舱查询参数
 */
@Getter
@Setter
public class BizDashboardQueryParam {

    @Schema(description = "统计范围 today/7d/30d/month")
    private String range;
}
