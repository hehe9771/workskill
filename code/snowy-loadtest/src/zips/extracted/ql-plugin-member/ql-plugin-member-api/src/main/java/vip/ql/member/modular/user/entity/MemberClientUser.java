/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.handler.CommonSm4CbcTypeHandler;

import java.util.Date;

/**
 * C端用户只读视图（会员列表关联）
 */
@Getter
@Setter
@TableName(value = "CLIENT_USER", autoResultMap = true)
public class MemberClientUser {

    @TableId("ID")
    @Schema(description = "id")
    private Long id;

    @TableField("CID")
    @Schema(description = "用户编号")
    private Integer cid;

    @TableField("ACCOUNT")
    @Schema(description = "账号")
    private String account;

    @TableField("PASSWORD")
    @Schema(description = "密码")
    private String password;

    @TableField("NAME")
    @Schema(description = "姓名")
    private String name;

    @TableField("NICKNAME")
    @Schema(description = "昵称")
    private String nickname;

    @TableField(value = "PHONE", typeHandler = CommonSm4CbcTypeHandler.class)
    @Schema(description = "手机")
    private String phone;

    @TableField(value = "ID_CARD_NUMBER", insertStrategy = FieldStrategy.ALWAYS, updateStrategy = FieldStrategy.ALWAYS,
            typeHandler = CommonSm4CbcTypeHandler.class)
    @Schema(description = "证件号码")
    private String idCardNumber;

    @TableField("ID_CARD_TYPE")
    @Schema(description = "证件类型")
    private String idCardType;

    @TableField("EMAIL")
    @Schema(description = "邮箱")
    private String email;

    @TableField("AVATAR")
    @Schema(description = "头像")
    private String avatar;

    @TableField("USER_STATUS")
    @Schema(description = "用户状态 ENABLE/DISABLE")
    private String userStatus;

    @TableField("CREATE_TIME")
    @Schema(description = "注册时间")
    private Date createTime;

    @TableField("LATEST_LOGIN_TIME")
    @Schema(description = "最近登录时间")
    private Date latestLoginTime;

    @TableField("DELETE_FLAG")
    @Schema(description = "删除标志")
    private String deleteFlag;
}
