/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.dashboard.service;

import vip.ql.biz.modular.dashboard.param.BizDashboardQueryParam;
import vip.ql.biz.modular.dashboard.result.BizDashboardSummaryResult;

/**
 * 经营驾驶舱Service接口
 *
 * @author lyq
 **/
public interface BizDashboardService {

    /**
     * 经营驾驶舱汇总
     **/
    BizDashboardSummaryResult summary(BizDashboardQueryParam queryParam);
}
