/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.bankcard.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 银行卡分页
 */
@Getter
@Setter
public class FinanceUserBankCardPageParam {

    @Schema(description = "用户ID或用户编号")
    private Long userId;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "银行卡号")
    private String cardNo;
}
