/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.result;

import lombok.Getter;
import lombok.Setter;
import vip.ql.finance.modular.cash.entity.FinanceUserCash;

import java.util.ArrayList;
import java.util.List;

/**
 * 某个用户的提现记录分页
 */
@Getter
@Setter
public class FinanceUserCashUserPageResult {

    private long total;

    private List<FinanceUserCash> records = new ArrayList<>();
}
