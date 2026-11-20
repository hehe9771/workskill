/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.group.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户组选择器参数
 *
 * @author yubaoshan
 **/
@Getter
@Setter
public class BizGroupSelectorParam {

    /** 名称关键词 */
    @Schema(description = "名称关键词")
    private String searchKey;
}
