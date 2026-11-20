/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.result;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 签到红包池汇总（不含当日/当月已抽，那部分仍由余额流水统计）。
 */
@Getter
@Setter
public class SignInPoolAggResult {

    private BigDecimal poolTotal;
    private BigDecimal drawn;
    private Long totalTimes;
    private Long drawnTimes;
}
