/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.index.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 通知公告列表参数
 *
 * @author yubaoshan
 **/
@Getter
@Setter
public class BizIndexNoticeListParam {

    /** 条数" */
    @Schema(description = "条数")
    private Integer limit;

    /** 类型" */
    @Schema(description = "类型")
    private String type;
}
