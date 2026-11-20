/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 经营驾驶舱待办项
 **/
@Getter
@Setter
public class BizDashboardTodoItemResult {

    @Schema(description = "标题")
    private String label;

    @Schema(description = "数量")
    private Long count;

    @Schema(description = "级别 high/warn/info")
    private String level;

    @Schema(description = "跳转路径")
    private String path;

    @Schema(description = "查询参数")
    private String query;
}
