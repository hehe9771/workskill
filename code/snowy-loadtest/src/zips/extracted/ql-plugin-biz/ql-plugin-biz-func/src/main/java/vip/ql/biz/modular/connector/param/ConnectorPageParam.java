/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.connector.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConnectorPageParam {

    @Schema(description = "应用ID")
    private Integer appId;

    @Schema(description = "关键字")
    private String keyword;

    @Schema(description = "系统编码")
    private String systemCode;

    @Schema(description = "接口编码")
    private String apiCode;

    @Schema(description = "认证类型")
    private String authType;

    @Schema(description = "启停")
    private Integer status;

    @Schema(description = "业务键")
    private String businessKey;

    @Schema(description = "调用状态")
    private String invokeStatus;

    @Schema(description = "回调状态")
    private String callbackStatus;

    @Schema(description = "回调编码")
    private String callbackCode;
}
