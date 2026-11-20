/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.service;

import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendWeightSaveParam;
import vip.ql.finance.modular.dividendpool.entity.FinanceDividendWeightConfig;
import vip.ql.order.modular.manage.entity.ShopOrder;

import java.util.Date;
import java.util.List;

/**
 * Dividend业绩Collect服务
 *
 * @author lyq
 */
public interface DividendPerfCollectService {

    /** 收货触发采集；统计归属日默认用收货时间 */
    void collectOrderReceipt(ShopOrder order);

    /**
     * 收货触发采集，但 periodMonth/statTime 使用传入的统计归属日（由分配规则 time_basis 决定）。
     * 入账触发时机仍为收货，不改变 PENDING/SETTLED。
     */
    void collectOrderReceipt(ShopOrder order, Date statTime);

    void collectBizRole(BizRole role);
}
