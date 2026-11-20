/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.index.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 通知公告详情参数
 *
 * @author yubaoshan
 **/
@Getter
@Setter
public class BizIndexNoticeIdParam {

    /** ID */
    @Schema(description = "ID")
    private Long id;
}
