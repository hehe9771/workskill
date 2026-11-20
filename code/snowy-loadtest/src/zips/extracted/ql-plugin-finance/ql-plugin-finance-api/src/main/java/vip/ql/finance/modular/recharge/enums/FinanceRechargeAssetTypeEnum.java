/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recharge.enums;

import lombok.Getter;

/**
 * 后台充值资产类型
 */
@Getter
public enum FinanceRechargeAssetTypeEnum {

    BALANCE("BALANCE", "余额"),
    POINTS("POINTS", "积分"),
    VOUCHER("VOUCHER", "复购券"),
    SUBSIDY("SUBSIDY", "补贴券"),
    REFUND_CREDIT("REFUND_CREDIT", "退款金"),
    RECHARGE_CREDIT("RECHARGE_CREDIT", "充值金");

    private final String value;
    private final String label;

    FinanceRechargeAssetTypeEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }
}
