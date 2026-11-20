/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.paymethod.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 支付场景下拉选项
 */
@Getter
@Setter
public class PaySceneOptionResult {

    @Schema(description = "场景 code")
    private String value;

    @Schema(description = "显示名称")
    private String label;

    @Schema(description = "client / biz")
    private String sceneType;
}
