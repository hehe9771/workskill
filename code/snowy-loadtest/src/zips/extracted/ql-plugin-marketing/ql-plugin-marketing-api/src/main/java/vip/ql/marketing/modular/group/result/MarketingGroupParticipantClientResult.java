/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.group.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * C端公开拼团成员信息。
 */
@Getter
@Setter
public class MarketingGroupParticipantClientResult {

    @Schema(description = "用户昵称")
    private String userName;

    @Schema(description = "头像")
    private String userAvatar;

    @Schema(description = "是否团长")
    private String isLeader;
}
