/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 会员余额礼配置出参
 */
@Getter
@Setter
public class MemberBalanceGiftConfigResult {

    @Schema(description = "是否开启C端余额转赠/互转")
    private Boolean giftEnabled;

    @Schema(description = "允许转赠的身份码，USER=普通用户，其余为 beneficiaryCode")
    private List<String> giftRoleCodes;

    @Schema(description = "是否允许余额提现。关闭后 C 端不显示余额、退款金、现金收益和角色佣金提现入口")
    private Boolean balanceWithdrawEnabled;
}
