/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.connector.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 外部系统配置
 */
@Getter
@Setter
@TableName("biz_connector_system")
public class BizConnectorSystem extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "应用ID，0为默认配置")
    private Integer appId;

    @Schema(description = "外部系统编码")
    private String systemCode;

    @Schema(description = "外部系统名称")
    private String systemName;

    @Schema(description = "通信协议")
    private String protocol;

    @Schema(description = "基础地址")
    private String baseUrl;

    @Schema(description = "启停：0停用 1启用")
    private Integer status;

    @Schema(description = "认证类型")
    private String authType;

    @Schema(description = "连接超时毫秒")
    private Integer connectTimeoutMs;

    @Schema(description = "读取超时毫秒")
    private Integer readTimeoutMs;

    @Schema(description = "是否允许重试")
    private Integer retryEnabled;

    @Schema(description = "最大重试次数")
    private Integer maxRetryTimes;

    @Schema(description = "每秒限流，空不限")
    private Integer rateLimitQps;

    @Schema(description = "是否记录审计快照")
    private Integer enableAuditLog;

    @Schema(description = "备注")
    private String remark;
}
