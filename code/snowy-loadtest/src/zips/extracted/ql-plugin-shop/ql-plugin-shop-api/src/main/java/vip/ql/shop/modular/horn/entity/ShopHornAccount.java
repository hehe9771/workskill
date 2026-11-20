/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.horn.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 云喇叭厂商账号。每个租户一条。
 */
@Getter
@Setter
@TableName("shop_horn_account")
public class ShopHornAccount extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "厂商账号")
    private String username;

    @Schema(description = "厂商签名密钥")
    private String secret;

    @Schema(description = "接口根地址")
    private String baseUrl;

    @Schema(description = "状态 ENABLE/DISABLE")
    private String status;
}
