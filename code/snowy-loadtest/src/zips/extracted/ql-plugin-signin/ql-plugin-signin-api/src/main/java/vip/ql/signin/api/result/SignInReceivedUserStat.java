package vip.ql.signin.api.result;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 已确认收货签到包按用户汇总。
 */
@Getter
@Setter
public class SignInReceivedUserStat {

    private Long userId;
    private BigDecimal amount;
}
