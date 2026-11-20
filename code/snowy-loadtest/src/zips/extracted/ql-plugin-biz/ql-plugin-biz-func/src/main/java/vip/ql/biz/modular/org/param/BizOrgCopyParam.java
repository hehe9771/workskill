/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.org.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 机构复制参数
 *
 * @author yubaoshan
 **/
@Getter
@Setter
public class BizOrgCopyParam {

    /** 目标父id */
    @Schema(description = "目标父id")
    @NotBlank(message = "targetParentId不能为空")
    private String targetParentId;

    /** 机构id集合 */
    @Schema(description = "机构id集合")
    @NotEmpty(message = "ids不能为空")
    private List<String> ids;
}
