/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.diy.result;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * C端装修页面详情
 */
@Getter
@Setter
public class ShopDiyClientDetailResult {

    @Schema(description = "页面ID")
    private Long id;

    @Schema(description = "模板名称")
    private String name;

    @Schema(description = "页面标题")
    private String title;

    @Schema(description = "版本号")
    private String version;

    @Schema(description = "页面元信息")
    private JSONObject pageMeta;

    @Schema(description = "组件列表（已回填动态数据）")
    private JSONArray widgets;
}
