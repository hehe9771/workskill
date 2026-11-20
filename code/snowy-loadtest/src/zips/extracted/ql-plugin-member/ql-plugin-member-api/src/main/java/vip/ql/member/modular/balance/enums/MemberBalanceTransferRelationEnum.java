/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.enums;

import lombok.Getter;

/**
 * 会员余额转账关系枚举
 */
@Getter
public enum MemberBalanceTransferRelationEnum {

    DOWNLINE("DOWNLINE", "团队下级"),
    UPLINE("UPLINE", "直线上级");

    private final String value;
    private final String label;

    MemberBalanceTransferRelationEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }
}
