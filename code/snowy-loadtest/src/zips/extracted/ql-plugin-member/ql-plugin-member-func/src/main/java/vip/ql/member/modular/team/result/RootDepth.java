/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.team.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 网体根用户与相对深度。
 */
@Getter
@AllArgsConstructor
public class RootDepth {

    private final Long rootUserId;

    private final int depth;
}
