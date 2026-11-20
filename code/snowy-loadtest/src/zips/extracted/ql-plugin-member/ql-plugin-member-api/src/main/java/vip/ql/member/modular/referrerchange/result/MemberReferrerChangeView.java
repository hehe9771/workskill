/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.referrerchange.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 推荐人变更审核列表行
 */
@Getter
@Setter
public class MemberReferrerChangeView {

    @Schema(description = "申请ID")
    private Long id;

    @Schema(description = "申请人用户ID")
    private Long userId;

    @Schema(description = "用户编码")
    private Integer userCid;

    @Schema(description = "原推荐人用户编码")
    private Integer oldReferrerCid;

    @Schema(description = "原推荐人昵称")
    private String oldReferrerName;

    @Schema(description = "原推荐人手机号")
    private String oldReferrerPhone;

    @Schema(description = "更改后推荐人用户编码")
    private Integer newReferrerCid;

    @Schema(description = "更改后推荐人昵称")
    private String newReferrerName;

    @Schema(description = "更改后推荐人手机号")
    private String newReferrerPhone;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "状态名称")
    private String statusLabel;

    @Schema(description = "驳回原因")
    private String rejectReason;

    @Schema(description = "审批日志")
    private String auditLog;

    @Schema(description = "审批人")
    private String auditUserName;

    @Schema(description = "审批时间")
    private Date auditTime;

    @Schema(description = "提交时间")
    private Date createTime;
}
