/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recon.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import vip.ql.finance.modular.recon.entity.FinanceReconciliationDiff;
import vip.ql.finance.modular.recon.param.FinanceReconciliationDiffHandleParam;
import vip.ql.finance.modular.recon.param.FinanceReconciliationDiffPageParam;

import java.io.IOException;
import java.io.Serializable;

/**
 * 财务对账差异明细 Service
 * @author lyq
 */
public interface FinanceReconciliationDiffService extends IService<FinanceReconciliationDiff> {

    Page<FinanceReconciliationDiff> page(FinanceReconciliationDiffPageParam pageParam);

    void export(FinanceReconciliationDiffPageParam pageParam, HttpServletResponse response) throws IOException;

    void handle(String handlerId, FinanceReconciliationDiffHandleParam handleParam);

    FinanceReconciliationDiff queryEntity(Serializable id);
}
