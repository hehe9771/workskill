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
 * 外部系统认证凭据
 */
@Getter
@Setter
@TableName("biz_connector_credential")
public class BizConnectorCredential extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "应用ID，0为默认配置")
    private Integer appId;

    @Schema(description = "外部系统编码")
    private String systemCode;

    @Schema(description = "认证类型")
    private String authType;

    @Schema(description = "认证JSON。列表不返回；详情为脱敏明文")
    private String credentialJson;

    @Schema(description = "令牌缓存键")
    private String tokenCacheKey;

    @Schema(description = "过期时间")
    private Date expireTime;

    @Schema(description = "启停：0停用 1启用")
    private Integer status;
}
