/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.enums;

import lombok.Getter;

/**
 * 会员余额转账风控类型
 */
@Getter
public enum MemberBalanceTransferRiskEnum {

  R1("R1", "同一时间转入转出多笔"),
  R2("R2", "同一用户在同一分钟收到多笔"),
  R3("R3", "同一用户在同一分钟转出多笔"),
  R4("R4", "转出金额超过系统设置金额，触发风控"),
  R5("R5", "转出金额超过自己的余额触发风控");

  private final String code;
  private final String label;

  MemberBalanceTransferRiskEnum(String code, String label) {
    this.code = code;
    this.label = label;
  }

  public static String labelOf(String code) {
    for (MemberBalanceTransferRiskEnum item : values()) {
      if (item.code.equals(code)) {
        return item.label;
      }
    }
    return code;
  }
}
