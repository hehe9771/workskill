/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.agentdeposit.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletResponse;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.finance.modular.agentdeposit.param.FinanceAgentDepositIdParam;
import vip.ql.finance.modular.agentdeposit.param.FinanceAgentDepositPageParam;

import java.io.IOException;

/**
 * 财务区域代理订金管理
 * @author lyq
 */
public interface FinanceAgentDepositService {

    Page<BizRole> page(FinanceAgentDepositPageParam pageParam);

    void export(FinanceAgentDepositPageParam pageParam, HttpServletResponse response) throws IOException;

    BizRole detail(FinanceAgentDepositIdParam idParam);

    void confirm(String operatorId, FinanceAgentDepositIdParam idParam);

    void refund(String operatorId, FinanceAgentDepositIdParam idParam);
}
