/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.feign.result;

import lombok.Getter;
import lombok.Setter;

/**
 * 交易定时执行结果。字段与 ShopConfigTradeScheduledResult 对齐，供 web 反序列化。
 */
@Getter
@Setter
public class TradeScheduledRunResult {

    private int autoReceiveCount;

    private int closeUnpaidCount;

    private int betSettled;

    private int betSuccess;

    private int betFail;

    private int supplierSettled;

    private int supplierSettleSuccess;

    private int supplierSettleFail;
}
