/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.org.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 机构树懒加载参数
 *
 * @author xuyuxiang
 **/
@Getter
@Setter
public class BizOrgSelectorTreeParam {

    /** 父id */
    @Schema(description = "父id")
    private String parentId;

    /** 搜索关键字 */
    @Schema(description = "搜索关键字")
    private String searchKey;
}
