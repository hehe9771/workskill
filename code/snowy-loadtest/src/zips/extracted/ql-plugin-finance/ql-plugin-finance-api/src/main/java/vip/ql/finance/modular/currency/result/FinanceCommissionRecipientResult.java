package vip.ql.finance.modular.currency.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 佣金转入对象。
 */
@Getter
@Setter
public class FinanceCommissionRecipientResult {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户编码")
    private Integer cid;

    @Schema(description = "姓名")
    private String name;
}
