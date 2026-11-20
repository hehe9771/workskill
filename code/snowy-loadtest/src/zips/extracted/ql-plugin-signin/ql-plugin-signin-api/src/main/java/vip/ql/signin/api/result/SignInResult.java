/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 签到到结果
 */
@Getter
@Setter
public class SignInResult {

    @Schema(description = "本次签到获得余额")
    private BigDecimal balanceGain;

    @Schema(description = "本次签到获得抵扣券")
    private BigDecimal voucherGain;

    @Schema(description = "累计已签次数")
    private Integer signedTimes;

    @Schema(description = "总签到次数")
    private Integer totalSignTimes;

    @Schema(description = "是否已完成全部签到")
    private Boolean completed;
}
