/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.api.enums;

import lombok.Getter;

/**
 * 对外简化的支付状态枚举
 * 屏蔽了支付宝/微信平台原生状态的差异，业务方只需理解 4 个状态。
 *
 * @author yubaoshan
 **/
@Getter
public enum PayStatusEnum {

    /** 未支付：包含下单未付、用户支付中、未付款关闭前 */
    UNPAID("UNPAID"),

    /** 已支付：支付平台确认成功 */
    PAID("PAID"),

    /** 已关闭：交易关闭/撤销/失败 */
    CLOSED("CLOSED"),

    /** 已退款：已发起或完成全额/部分退款 */
    REFUNDED("REFUNDED");

    private final String value;

    PayStatusEnum(String value) {
        this.value = value;
    }
}
