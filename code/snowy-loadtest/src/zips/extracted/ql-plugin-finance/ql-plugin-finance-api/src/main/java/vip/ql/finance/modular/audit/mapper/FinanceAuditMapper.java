/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.audit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import vip.ql.finance.modular.audit.param.FinanceAuditPageParam;
import vip.ql.finance.modular.audit.result.FinanceAuditSummaryResult;
import vip.ql.finance.modular.audit.result.FinanceAuditView;

/**
 * 财务审计Mapper
 */
public interface FinanceAuditMapper extends BaseMapper<FinanceAuditView> {

    Page<FinanceAuditView> selectFinanceAuditPage(Page<FinanceAuditView> page, @Param("param") FinanceAuditPageParam param);

    FinanceAuditSummaryResult selectSummary(@Param("todayStart") String todayStart, @Param("todayEnd") String todayEnd);

    FinanceAuditView selectFinanceAuditById(@Param("id") String id);
}
