/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.modular.user.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.util.Date;

/**
 * C端用户扩展实体
 *
 * @author xuyuxiang
 **/
@Getter
@Setter
@TableName("CLIENT_USER_EXT")
public class ClientUserExt extends CommonEntity {

    /** id */
    @TableId
    @Schema(description = "id")
    private Long id;

    /** 租户id */
    @Schema(description = "租户id")
    private String tenantId;

    /** 用户id */
    @Schema(description = "用户id")
    private Long userId;

    /** 来源类别 */
    @Schema(description = "来源类别")
    private String sourceFromType;

    /** 密码修改日期 */
    @Schema(description = "密码修改日期")
    private Date passwordUpdateTime;

    /** OTP密钥 */
    @Schema(description = "OTP密钥")
    private String otpSecretKey;

    /** OTP绑定状态 */
    @Schema(description = "OTP绑定状态")
    private String hasBindOtp;
}
