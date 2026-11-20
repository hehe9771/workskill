/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.connector.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 系统、接口、凭据保存参数。各接口只校验自己用到的字段。
 */
@Getter
@Setter
public class ConnectorConfigParam {

    @Schema(description = "主键，编辑时必填")
    private Long id;

    @Schema(description = "应用ID，空为0")
    private Integer appId;

    @NotBlank(message = "系统编码不能为空")
    @Schema(description = "外部系统编码")
    private String systemCode;

    @Schema(description = "外部系统名称")
    private String systemName;

    @Schema(description = "协议")
    private String protocol;

    @Schema(description = "基础地址")
    private String baseUrl;

    @Schema(description = "启停")
    private Integer status;

    @Schema(description = "认证类型")
    private String authType;

    @Schema(description = "连接超时毫秒")
    private Integer connectTimeoutMs;

    @Schema(description = "读取超时毫秒")
    private Integer readTimeoutMs;

    @Schema(description = "是否重试")
    private Integer retryEnabled;

    @Schema(description = "最大重试次数")
    private Integer maxRetryTimes;

    @Schema(description = "限流QPS")
    private Integer rateLimitQps;

    @Schema(description = "是否记审计日志")
    private Integer enableAuditLog;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "接口编码")
    private String apiCode;

    @Schema(description = "接口名称")
    private String apiName;

    @Schema(description = "请求方法")
    private String httpMethod;

    @Schema(description = "路径")
    private String path;

    @Schema(description = "请求格式")
    private String requestFormat;

    @Schema(description = "响应格式")
    private String responseFormat;

    @Schema(description = "成功表达式")
    private String successExpression;

    @Schema(description = "凭据JSON明文，服务端加密存储")
    private String credentialJson;

    @Schema(description = "令牌缓存键")
    private String tokenCacheKey;

    @Schema(description = "过期时间")
    private Date expireTime;
}
