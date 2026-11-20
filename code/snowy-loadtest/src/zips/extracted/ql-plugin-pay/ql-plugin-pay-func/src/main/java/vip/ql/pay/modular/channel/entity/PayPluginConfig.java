/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 支付插件配置（含密钥 JSON）
 */
@Getter
@Setter
@TableName("PAY_PLUGIN_CONFIG")
public class PayPluginConfig extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户id")
    private String tenantId;

    @Schema(description = "插件编码")
    private String pluginCode;

    @Schema(description = "配置名称")
    private String configName;

    @Schema(description = "插件配置 JSON：key/notify_url/shop_no/api_url 等")
    private String pluginConfig;

    @Schema(description = "状态 0禁用 1启用")
    private Integer status;

    @Schema(description = "权重")
    private Integer weight;
}
