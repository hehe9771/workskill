/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.log.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * 无总数的游标分页结果。
 */
@Getter
@AllArgsConstructor
public class MemberLogCursorResult<T> {

    private List<T> records;

    private String nextCursor;

    private boolean hasMore;
}
