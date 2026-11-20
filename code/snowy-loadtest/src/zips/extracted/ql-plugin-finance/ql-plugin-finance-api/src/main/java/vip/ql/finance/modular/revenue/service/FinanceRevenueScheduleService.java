/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.revenue.service;

import java.util.Date;

/**
 * 统一计算各类收益的计划入账时间。
 *
 * @author lyq
 */
public interface FinanceRevenueScheduleService {

    Date calculateSettleAt(String revenueType, Date businessTime);

    int coolingDays(String revenueType);
}
