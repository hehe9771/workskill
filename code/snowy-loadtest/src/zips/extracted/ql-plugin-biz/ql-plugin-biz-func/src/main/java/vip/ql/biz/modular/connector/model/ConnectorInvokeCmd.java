/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.connector.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * 出站调用命令。凭据不放在这里，按系统编码从配置读取。
 */
@Getter
@Setter
public class ConnectorInvokeCmd {

    @Schema(description = "应用ID，空为默认配置0")
    private Integer appId;

    @Schema(description = "外部系统编码")
    private String systemCode;

    @Schema(description = "接口编码")
    private String apiCode;

    @Schema(description = "业务唯一键")
    private String businessKey;

    @Schema(description = "幂等键")
    private String idempotentKey;

    @Schema(description = "自定义请求头")
    private Map<String, String> headers;

    @Schema(description = "查询参数")
    private Map<String, String> queryParams;

    @Schema(description = "路径参数")
    private Map<String, String> pathParams;

    @Schema(description = "结构化请求体")
    private Object body;

    @Schema(description = "原始请求体，非空时优先")
    private String rawBody;
}
