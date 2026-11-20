/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.result;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * 会员提现记录分页
 */
@Getter
@Setter
public class MemberUserCashPageResult {

    private long total;

    private List<MemberUserCashItemResult> records = new ArrayList<>();
}
