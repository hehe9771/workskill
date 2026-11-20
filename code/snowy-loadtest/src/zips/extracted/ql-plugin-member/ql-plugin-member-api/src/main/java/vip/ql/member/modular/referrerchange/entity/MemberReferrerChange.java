/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.referrerchange.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import org.dromara.core.trans.anno.Trans;
import org.dromara.core.trans.constant.TransType;
import vip.ql.common.pojo.CommonEntity;

import java.util.Date;

/**
 * 会员推荐人变更审核
 */
@Getter
@Setter
@TableName("member_referrer_change")
public class MemberReferrerChange extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "申请人用户ID")
    private Long userId;

    @Schema(description = "原推荐人用户ID")
    private Long oldParentUserId;

    @Schema(description = "更改后推荐人用户ID")
    private Long newParentUserId;

    @Schema(description = "状态 PENDING/PASS/REJECT")
    private String status;

    @Schema(description = "驳回原因")
    private String rejectReason;

    @Schema(description = "审核人")
    @Trans(type = TransType.RPC, targetClassName = "vip.ql.sys.modular.user.entity.SysUser", fields = "name", alias = "auditUser", ref = "auditUserName", serviceName = "ql-web-app")
    private String auditUser;

    @Schema(description = "审核人姓名")
    @TableField(exist = false)
    private String auditUserName;

    @Schema(description = "审核时间")
    private Date auditTime;
}
