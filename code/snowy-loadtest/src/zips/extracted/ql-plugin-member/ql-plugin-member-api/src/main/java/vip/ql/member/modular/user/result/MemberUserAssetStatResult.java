package vip.ql.member.modular.user.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 会员青元宝与现金收益余额。
 */
@Getter
@Setter
public class MemberUserAssetStatResult {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "青元宝")
    private BigDecimal yuanbao;

    @Schema(description = "现金收益")
    private BigDecimal cashIncome;
}
