/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.service;

import vip.ql.finance.modular.currency.result.FinanceTraceOrderResult;
import vip.ql.finance.modular.currency.result.FinanceTraceUserResult;

/**
 * 资金溯源服务
 * @author lyq
 */
public interface FinanceTraceService {

    /**
     * 用户维度资金溯源：汇总该用户的充值、消费、退款、分润入账、角色流水等全链路
     *
     * @param keyword 用户ID / 用户编号(CID) / 昵称
     */
    FinanceTraceUserResult traceByUser(String keyword);

    /**
     * 订单维度资金溯源：汇总该订单的分润明细、消费/退款流水、角色入账等全链路
     *
     * @param orderKeyword 订单号 或 订单ID
     */
    FinanceTraceOrderResult traceByOrder(String orderKeyword);
}
