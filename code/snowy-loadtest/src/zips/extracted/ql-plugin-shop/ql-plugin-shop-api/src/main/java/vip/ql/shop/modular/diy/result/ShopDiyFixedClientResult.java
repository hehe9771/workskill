/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.diy.result;

import cn.hutool.json.JSONObject;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * C端固定页装修详情
 */
@Getter
@Setter
public class ShopDiyFixedClientResult {

    @Schema(description = "页面ID")
    private Long id;

    @Schema(description = "固定页模板编码")
    private String templateCode;

    @Schema(description = "版本号")
    private String version;

    @Schema(description = "固定页配置JSON")
    private JSONObject value;
}
