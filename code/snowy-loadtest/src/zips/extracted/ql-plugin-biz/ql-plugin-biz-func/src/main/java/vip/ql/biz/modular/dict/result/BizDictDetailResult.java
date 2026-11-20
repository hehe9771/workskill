/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.dict.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 业务字典详情
 */
@Getter
@Setter
public class BizDictDetailResult {

    @Schema(description = "id")
    private String id;

    @Schema(description = "父id")
    private String parentId;

    @Schema(description = "字典文字")
    private String dictLabel;

    @Schema(description = "字典值")
    private String dictValue;

    @Schema(description = "排序码")
    private Integer sortCode;

    @Schema(description = "扩展信息")
    private String extJson;

    @Schema(description = "上级字典值，如 PAY_METHOD / PAY_SCENE")
    private String parentDictValue;
}
