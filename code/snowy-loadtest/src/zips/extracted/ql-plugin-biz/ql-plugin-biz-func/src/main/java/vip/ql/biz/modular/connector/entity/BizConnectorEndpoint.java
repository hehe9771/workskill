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
 * 外部接口配置
 */
@Getter
@Setter
@TableName("biz_connector_endpoint")
public class BizConnectorEndpoint extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "应用ID，0为默认配置")
    private Integer appId;

    @Schema(description = "外部系统编码")
    private String systemCode;

    @Schema(description = "接口编码")
    private String apiCode;

    @Schema(description = "接口名称")
    private String apiName;

    @Schema(description = "请求方法")
    private String httpMethod;

    @Schema(description = "接口路径")
    private String path;

    @Schema(description = "请求格式")
    private String requestFormat;

    @Schema(description = "响应格式")
    private String responseFormat;

    @Schema(description = "成功判定表达式")
    private String successExpression;

    @Schema(description = "启停：0停用 1启用")
    private Integer status;

    @Schema(description = "接口级重试，空则继承系统")
    private Integer retryEnabled;

    @Schema(description = "备注")
    private String remark;
}
