/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.payeechange.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.ql.finance.modular.payeechange.entity.FinancePayeeChange;
import vip.ql.finance.modular.payeechange.param.FinancePayeeChangePageParam;
import vip.ql.finance.modular.payeechange.param.FinancePayeeChangeSubmitParam;

/**
 * 收款账户变更审核
 */
public interface FinancePayeeChangeService {

    void submit(FinancePayeeChangeSubmitParam param);

    FinancePayeeChange findPending(Long userId, String payeeId);

    Page<FinancePayeeChange> page(FinancePayeeChangePageParam pageParam);

    FinancePayeeChange requirePending(Long id);

    void markApproved(Long id, String auditUserId);

    void markRejected(Long id, String auditUserId, String reason);

    void applyJsonAccount(FinancePayeeChange change);

    void clearJsonPending(FinancePayeeChange change);
}
