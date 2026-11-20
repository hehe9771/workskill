/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.notice.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 通知公告Id参数
 *
 * @author yubaoshan
 **/
@Getter
@Setter
public class BizNoticeIdParam {

    /** 主键 */
    @Schema(description = "主键")
    @NotNull(message = "id不能为空")
    private Long id;
}
