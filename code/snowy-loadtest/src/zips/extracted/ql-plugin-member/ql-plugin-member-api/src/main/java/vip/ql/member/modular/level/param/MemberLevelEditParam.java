/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.level.param;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 会员等级编辑参数
 */
@Getter
@Setter
public class MemberLevelEditParam extends MemberLevelAddParam {

    @NotNull(message = "主键不能为空")
    private Long id;
}
