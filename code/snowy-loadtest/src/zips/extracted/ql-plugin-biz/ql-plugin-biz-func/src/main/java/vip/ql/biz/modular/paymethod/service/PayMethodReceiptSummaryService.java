/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.paymethod.service;

import vip.ql.biz.modular.paymethod.param.PayMethodReceiptQueryParam;
import vip.ql.biz.modular.paymethod.result.PayMethodReceiptSummaryResult;

/**
 * 支付方式收款汇总
 *
 * @author lyq
 */
public interface PayMethodReceiptSummaryService {

    /**
     * 按 FINANCE_SUMMARY 场景白名单 + rollup 汇总订单与线下收款
     */
    PayMethodReceiptSummaryResult summary(PayMethodReceiptQueryParam queryParam);
}
