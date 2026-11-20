package vip.ql.signin.api.result;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 已确认收货签到包按入账账户汇总，不返回明细行。
 */
@Getter
@Setter
public class SignInReceivedAccountStat {

    private String account;
    private BigDecimal amount;
    private Long userCount;
}
