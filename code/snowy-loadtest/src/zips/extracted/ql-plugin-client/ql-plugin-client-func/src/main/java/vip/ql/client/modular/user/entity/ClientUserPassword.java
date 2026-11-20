/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.modular.user.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * C端用户密码实体
 *
 * @author xuyuxiang
 **/
@Getter
@Setter
@TableName("CLIENT_USER_PASSWORD")
public class ClientUserPassword extends CommonEntity {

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

    /** 密码 */
    @Schema(description = "密码")
    private String password;

}
