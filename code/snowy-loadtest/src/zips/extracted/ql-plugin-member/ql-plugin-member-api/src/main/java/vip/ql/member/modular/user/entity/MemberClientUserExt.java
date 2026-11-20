/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * C端用户扩展（注册来源 + 门户设置扩展字段）
 */
@Getter
@Setter
@TableName("CLIENT_USER_EXT")
public class MemberClientUserExt {

    @TableId
    @TableField("ID")
    @Schema(description = "id")
    private Long id;

    @TableField("USER_ID")
    @Schema(description = "用户id")
    private Long userId;

    @TableField("SOURCE_FROM_TYPE")
    @Schema(description = "注册来源编码")
    private String sourceFromType;

    @TableField("REALNAME_STATUS")
    @Schema(description = "实名状态 none/pending/approved/rejected")
    private String realnameStatus;

    @TableField("REALNAME_REJECT_REASON")
    @Schema(description = "实名驳回原因")
    private String realnameRejectReason;

    @TableField("ID_CARD_FRONT_URL")
    @Schema(description = "身份证正面")
    private String idCardFrontUrl;

    @TableField("ID_CARD_BACK_URL")
    @Schema(description = "身份证反面")
    private String idCardBackUrl;

    @TableField("REALNAME_SUBMIT_TIME")
    @Schema(description = "实名提交时间")
    private Date realnameSubmitTime;

    @TableField("REALNAME_AUDIT_TIME")
    @Schema(description = "实名审核时间")
    private Date realnameAuditTime;

    @TableField("REALNAME_AUDIT_USER")
    @Schema(description = "实名审核人")
    private String realnameAuditUser;

    @TableField("PAYEE_ACCOUNTS_JSON")
    @Schema(description = "收款账户JSON")
    private String payeeAccountsJson;

    @TableField("ENTERPRISE_JSON")
    @Schema(description = "企业认证JSON")
    private String enterpriseJson;

    @TableField("CONTRACTS_JSON")
    @Schema(description = "合同列表JSON")
    private String contractsJson;
}
