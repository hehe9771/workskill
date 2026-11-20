/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.result;

import lombok.AllArgsConstructor;
import lombok.Getter;
import vip.ql.member.modular.user.entity.MemberUserExt;

import java.util.List;

/**
 * 会员列表游标分页结果。
 */
@Getter
@AllArgsConstructor
public class MemberUserCursorResult {

    private List<MemberUserExt> records;

    private String nextCursor;

    private boolean hasMore;

    /** 符合当前筛选条件的总数；无筛选时取注册会员统计 */
    private long total;
}
