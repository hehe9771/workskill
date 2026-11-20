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
 * 外部系统回调记录
 */
@Getter
@Setter
@TableName("biz_connector_callback")
public class BizConnectorCallback extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "应用ID")
    private Integer appId;

    @Schema(description = "外部系统编码")
    private String systemCode;

    @Schema(description = "回调编码")
    private String callbackCode;

    @Schema(description = "外部请求流水号")
    private String connectorRequestId;

    @Schema(description = "报文摘要")
    private String payloadDigest;

    @Schema(description = "脱敏报文快照")
    private String payloadSnapshot;

    @Schema(description = "回调状态")
    private String callbackStatus;

    @Schema(description = "错误信息")
    private String errorMessage;

    @Schema(description = "链路ID")
    private String traceId;

    @Schema(description = "处理完成时间")
    private Date handledTime;
}
