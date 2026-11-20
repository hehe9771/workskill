/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.referrerchange.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 推荐人变更审核分页
 */
@Getter
@Setter
public class MemberReferrerChangePageParam {

    @Schema(description = "状态 PENDING/PASS/REJECT")
    private String status;

    @Schema(description = "用户编码或手机号")
    private String searchKey;
}
