package vip.ql.member.api.result;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 青蓝集团3.0系统开发
 * 钱包流水按资产、场景、支付方式分组后的收支合计。
 */
@Getter
@Setter
public class MemberWalletFlowAggregateView {
    private String asset;
    private String scene;
    private String payMethod;
    private BigDecimal incomeAmount;
    private long incomeCount;
    private BigDecimal expenseAmount;
    private long expenseCount;
}
