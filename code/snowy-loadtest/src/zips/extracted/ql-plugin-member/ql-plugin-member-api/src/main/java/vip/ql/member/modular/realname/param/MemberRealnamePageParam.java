/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.realname.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 会员实名分页查询参数
 */
@Getter
@Setter
public class MemberRealnamePageParam {

    @Schema(description = "状态")
    private String status;
    @Schema(description = "关键词（账号/姓名）")
    private String searchKey;
    @Schema(description = "用户ID")
    private Long userId;
    @Schema(description = "提交时间起（yyyy-MM-dd HH:mm:ss）")
    private String startSubmitTime;
    @Schema(description = "提交时间止（yyyy-MM-dd HH:mm:ss）")
    private String endSubmitTime;
    private Long current;
    private Long size;
}
