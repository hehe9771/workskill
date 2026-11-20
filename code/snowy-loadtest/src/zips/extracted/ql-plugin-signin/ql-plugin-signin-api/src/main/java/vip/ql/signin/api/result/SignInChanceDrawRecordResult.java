/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.result;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 签到到ChanceDraw记录结果
 */
@Getter
@Setter
public class SignInChanceDrawRecordResult {

    private Long id;
    private BigDecimal amount;
    private String createTime;
    private String description;
    private String account;
    private Integer signedTimes;
    private Integer totalSignTimes;
}
