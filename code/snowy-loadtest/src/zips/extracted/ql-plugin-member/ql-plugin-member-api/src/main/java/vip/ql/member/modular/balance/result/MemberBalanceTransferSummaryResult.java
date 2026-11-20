/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 余额转账统计
 */
@Getter
@Setter
public class MemberBalanceTransferSummaryResult {

  @Schema(description = "总记录数")
  private Long totalCount;

  @Schema(description = "转出金额合计（成功）")
  private BigDecimal outAmount;

  @Schema(description = "转入金额合计（成功）")
  private BigDecimal inAmount;

  @Schema(description = "风控笔数")
  private Long riskCount;

  @Schema(description = "各风控类型笔数")
  private List<RiskTypeCount> riskTypeCounts = new ArrayList<>();

  @Getter
  @Setter
  public static class RiskTypeCount {
    private String code;
    private String label;
    private Long count;
  }
}
