/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.audit.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.finance.modular.audit.mapper.FinanceAuditMapper;
import vip.ql.finance.modular.audit.param.FinanceAuditIdParam;
import vip.ql.finance.modular.audit.param.FinanceAuditPageParam;
import vip.ql.finance.modular.audit.result.FinanceAuditSummaryResult;
import vip.ql.finance.modular.audit.result.FinanceAuditView;
import vip.ql.finance.modular.audit.service.FinanceAuditService;

import java.util.Date;

/**
 * 财务审核服务实现
 *
 * @author lyq
 */
@Service
public class FinanceAuditServiceImpl extends ServiceImpl<FinanceAuditMapper, FinanceAuditView> implements FinanceAuditService {

    @Resource
    private FinanceAuditMapper financeAuditMapper;

    @Override
    public Page<FinanceAuditView> page(FinanceAuditPageParam pageParam) {
        return financeAuditMapper.selectFinanceAuditPage(CommonPageRequest.defaultPage(), pageParam);
    }

    @Override
    public FinanceAuditSummaryResult summary() {
        Date now = new Date();
        String todayStart = DateUtil.formatDateTime(DateUtil.beginOfDay(now));
        String todayEnd = DateUtil.formatDateTime(DateUtil.endOfDay(now));
        FinanceAuditSummaryResult result = financeAuditMapper.selectSummary(todayStart, todayEnd);
        return ObjectUtil.defaultIfNull(result, new FinanceAuditSummaryResult());
    }

    @Override
    public FinanceAuditView detail(FinanceAuditIdParam idParam) {
        FinanceAuditView view = financeAuditMapper.selectFinanceAuditById(idParam.getId());
        if (view == null) {
            throw new CommonException("审计日志不存在，id值为：{}", idParam.getId());
        }
        return view;
    }
}
