/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.connector.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConnectorInvokeResult {

    @Schema(description = "调用记录ID")
    private Long recordId;

    @Schema(description = "调用状态")
    private String invokeStatus;

    @Schema(description = "HTTP状态码")
    private Integer responseStatusCode;

    @Schema(description = "脱敏响应报文")
    private String responseBody;

    @Schema(description = "脱敏响应头")
    private String responseHeaders;

    @Schema(description = "第三方请求号")
    private String requestId;

    @Schema(description = "错误信息")
    private String errorMessage;

    @Schema(description = "耗时毫秒")
    private Long durationMs;
}
