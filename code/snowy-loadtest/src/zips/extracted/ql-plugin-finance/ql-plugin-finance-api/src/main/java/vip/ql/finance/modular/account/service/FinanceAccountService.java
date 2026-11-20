/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.account.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletResponse;
import vip.ql.finance.modular.account.param.FinanceAccountPageParam;
import vip.ql.finance.modular.account.result.FinanceAccountRoleCountResult;
import vip.ql.finance.modular.account.result.FinanceAccountSummaryResult;
import vip.ql.finance.modular.account.result.FinanceAccountView;

import java.io.IOException;
import java.util.List;

/**
 * 财务账户Service
 * @author lyq
 */
public interface FinanceAccountService {

    Page<FinanceAccountView> page(FinanceAccountPageParam pageParam);

    void export(FinanceAccountPageParam pageParam, HttpServletResponse response) throws IOException;

    /**
     * 账户统计，identityTag 为空时统计全部角色
     */
    FinanceAccountSummaryResult summary(String identityTag);

    /**
     * 各角色账户数量统计（角色标签卡展示，可携带查询条件过滤）
     */
    List<FinanceAccountRoleCountResult> roleCounts(FinanceAccountPageParam pageParam);
}
