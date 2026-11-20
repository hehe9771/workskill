/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.risk.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import vip.ql.finance.modular.risk.entity.FinanceRiskAlert;
import vip.ql.finance.modular.risk.param.FinanceRiskAlertBatchHandleParam;
import vip.ql.finance.modular.risk.param.FinanceRiskAlertHandleParam;
import vip.ql.finance.modular.risk.param.FinanceRiskAlertPageParam;

import java.io.IOException;
import java.io.Serializable;

/**
 * 财务风控预警 Service
 * @author lyq
 */
public interface FinanceRiskAlertService extends IService<FinanceRiskAlert> {

    Page<FinanceRiskAlert> page(FinanceRiskAlertPageParam pageParam);

    void export(FinanceRiskAlertPageParam pageParam, HttpServletResponse response) throws IOException;

    void handle(String handlerId, FinanceRiskAlertHandleParam handleParam);

    void batchHandle(String handlerId, FinanceRiskAlertBatchHandleParam batchParam);

    void triggerAlert(String sourceType, Long sourceId, Long userId, String level, String title, String ruleCode);

    FinanceRiskAlert queryEntity(Serializable id);
}
