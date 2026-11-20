/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.support;

import java.util.Collection;
import java.util.Map;

/**
 * 后台用户编号解析：CID 优先，未命中再按雪花 ID 回退。
 * 接口留在 member-api，供 order/finance 等模块编译依赖；实现在 member-func。
 * 对外仍返回 String，供尚未改 Long 的插件过滤其自身 String 字段；
 * 会员域内部请用 {@link #resolveToInternalIdLong(String)}。
 *
 * @author lyq
 */
public interface MemberUserIdResolveSupport {

    /**
     * @param input 运营输入的用户编号（CID）或雪花 ID
     * @return 内部 CLIENT_USER.ID；无法解析时返回 null
     */
    String resolveToInternalId(String input);

    /**
     * 会员域内部使用：返回 Long 主键。
     */
    Long resolveToInternalIdLong(String input);

    /**
     * 解析筛选用的内部 ID；输入非空但解析失败时返回空串，便于调用方 eq 空结果。
     */
    String resolveForFilter(String input);

    /**
     * 分页筛选项已是 Long 时：按 CID/雪花回退解析。
     */
    Long resolveForFilter(Long input);

    /**
     * 会员域内部：雪花 Long ID → CID。
     */
    Map<Long, Integer> mapCidByLongIds(Collection<Long> userIds);

    /**
     * 批量雪花 ID → CID。入参按字符串兼容尚未改 Long 的插件。
     */
    Map<String, Integer> mapCidByUserIds(Collection<String> userIds);
}
