/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.log.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

/**
 * 会员资产流水游标查询参数。
 */
@Getter
@Setter
public class MemberLogCursorParam {

    @Schema(description = "场景")
    private String scene;

    @Schema(description = "上页返回的不透明游标")
    private String cursor;

    @Min(1)
    @Max(50)
    @Schema(description = "每页条数，默认20，最大50")
    private Integer size;
}
