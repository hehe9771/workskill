/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.api;

import java.util.Date;

/**
 * 财务收益冷静期对外 API。订单等跨插件只依赖本接口。
 * @author lyq
 */
public interface FinanceRevenueScheduleApi {

    Date calculateSettleAt(String revenueType, Date businessTime);

    int coolingDays(String revenueType);
}
