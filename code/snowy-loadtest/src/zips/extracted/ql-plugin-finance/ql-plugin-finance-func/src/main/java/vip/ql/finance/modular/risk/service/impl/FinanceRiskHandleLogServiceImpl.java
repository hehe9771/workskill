/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.risk.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import vip.ql.finance.modular.risk.entity.FinanceRiskHandleLog;
import vip.ql.finance.modular.risk.mapper.FinanceRiskHandleLogMapper;
import vip.ql.finance.modular.risk.service.FinanceRiskHandleLogService;

/**
 * 财务风控Handle日志服务实现
 *
 * @author lyq
 */
@Service
public class FinanceRiskHandleLogServiceImpl extends ServiceImpl<FinanceRiskHandleLogMapper, FinanceRiskHandleLog>
        implements FinanceRiskHandleLogService {
}
