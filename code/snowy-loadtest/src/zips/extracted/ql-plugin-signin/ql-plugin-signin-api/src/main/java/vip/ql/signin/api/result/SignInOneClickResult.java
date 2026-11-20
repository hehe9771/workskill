/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 一键签到结果。
 */
@Getter
@Setter
public class SignInOneClickResult {

    @Schema(description = "抽奖账户")
    private String account;

    @Schema(description = "实际抽取次数")
    private Integer drawnCount;

    @Schema(description = "累计获得金额")
    private BigDecimal totalGain;
}
