/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.connector.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.util.Date;

/**
 * 外部系统调用记录
 */
@Getter
@Setter
@TableName("biz_connector_invoke")
public class BizConnectorInvoke extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "应用ID")
    private Integer appId;

    @Schema(description = "外部系统编码")
    private String systemCode;

    @Schema(description = "接口编码")
    private String apiCode;

    @Schema(description = "业务唯一键")
    private String businessKey;

    @Schema(description = "幂等键")
    private String idempotentKey;

    @Schema(description = "请求方法")
    private String requestMethod;

    @Schema(description = "请求地址")
    private String requestUrl;

    @Schema(description = "请求摘要")
    private String requestDigest;

    @Schema(description = "脱敏请求快照")
    private String requestSnapshot;

    @Schema(description = "HTTP状态码")
    private Integer responseStatusCode;

    @Schema(description = "脱敏响应快照")
    private String responseSnapshot;

    @Schema(description = "脱敏响应头")
    private String responseHeaders;

    @Schema(description = "调用状态")
    private String invokeStatus;

    @Schema(description = "已重试次数")
    private Integer retryCount;

    @Schema(description = "下次重试时间")
    private Date nextRetryTime;

    @Schema(description = "耗时毫秒")
    private Long durationMs;

    @Schema(description = "错误信息")
    private String errorMessage;

    @Schema(description = "链路ID")
    private String traceId;
}
