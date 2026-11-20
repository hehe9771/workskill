/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.result;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单签到包及领取记录。
 */
@Getter
@Setter
public class SignInOrderPackageDetailResult {

    private Long id;
    private Long productId;
    private String status;
    private BigDecimal totalBalanceAmount;
    private BigDecimal grantedBalance;
    private BigDecimal remainBalance;
    private Integer totalSignTimes;
    private Integer signedTimes;
    private String lotteryAccount;
    private String actualAccount;
    private List<SignInChanceDrawRecordResult> records;
}
