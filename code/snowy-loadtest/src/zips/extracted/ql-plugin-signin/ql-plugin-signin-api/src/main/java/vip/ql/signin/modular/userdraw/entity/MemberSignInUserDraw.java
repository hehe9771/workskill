/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.userdraw.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.time.LocalDate;

/**
 * 签到一键覆盖与自动抽名单
 */
@Getter
@Setter
@TableName("member_sign_in_user_draw")
public class MemberSignInUserDraw extends CommonEntity {

    @TableId
    private Long id;
    private String tenantId;
    private Long userId;
    private String userName;
    private String oneClickOverride;
    private String autoDrawTime;
    private LocalDate lastAutoDrawDate;
}
