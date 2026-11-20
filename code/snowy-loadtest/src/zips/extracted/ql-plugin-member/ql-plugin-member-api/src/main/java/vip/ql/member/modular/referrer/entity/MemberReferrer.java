/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.referrer.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 会员推荐关系（复用 agent_user 表）
 */
@Getter
@Setter
@TableName("agent_user")
public class MemberReferrer extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "C端用户ID")
    private Long userId;

    @Schema(description = "推荐人用户ID")
    private Long parentUserId;

    @Schema(description = "层级")
    private Integer level;

    @Schema(description = "状态 ENABLE/DISABLE")
    private String status;

    @Schema(description = "网体根用户ID")
    private Long rootUserId;

    @Schema(description = "相对root深度")
    private Integer depth;

    @Schema(description = "改绑版本")
    private Long relationVersion;

    @Schema(description = "闭包状态 READY/REBUILDING")
    private String closureStatus;
}
