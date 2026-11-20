/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.audit.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.ql.finance.modular.audit.param.FinanceAuditIdParam;
import vip.ql.finance.modular.audit.param.FinanceAuditPageParam;
import vip.ql.finance.modular.audit.result.FinanceAuditSummaryResult;
import vip.ql.finance.modular.audit.result.FinanceAuditView;

/**
 * 财务审计Service
 * @author lyq
 */
public interface FinanceAuditService {

    Page<FinanceAuditView> page(FinanceAuditPageParam pageParam);

    FinanceAuditSummaryResult summary();

    FinanceAuditView detail(FinanceAuditIdParam idParam);
}
