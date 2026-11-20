/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.finance.modular.currency.entity.FinanceCurrencyTradeFlow;
import vip.ql.finance.modular.currency.mapper.FinanceCurrencyTradeFlowMapper;
import vip.ql.finance.modular.currency.param.FinanceCurrencyFlowPageParam;
import vip.ql.finance.modular.currency.service.FinanceCurrencyTradeFlowService;

import java.math.BigDecimal;

/**
 * 财务CurrencyTrade流水服务实现
 *
 * @author lyq
 */
@Service
public class FinanceCurrencyTradeFlowServiceImpl extends ServiceImpl<FinanceCurrencyTradeFlowMapper, FinanceCurrencyTradeFlow>
        implements FinanceCurrencyTradeFlowService {

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void appendFlow(Long userId, String currencyCode, BigDecimal changeAmount, BigDecimal balanceAfter,
                           String bizType, String bizId, String remark) {
        FinanceCurrencyTradeFlow flow = new FinanceCurrencyTradeFlow();
        flow.setId(IdWorker.getId());
        flow.setUserId(userId);
        flow.setCurrencyCode(currencyCode);
        flow.setChangeAmount(changeAmount);
        flow.setBalanceAfter(balanceAfter);
        flow.setBizType(bizType);
        flow.setBizId(bizId);
        flow.setTradeStatus("SUCCESS");
        flow.setRemark(remark);
        this.save(flow);
    }

    @Override
    public Page<FinanceCurrencyTradeFlow> adminPage(FinanceCurrencyFlowPageParam pageParam) {
        LambdaQueryWrapper<FinanceCurrencyTradeFlow> wrapper = new LambdaQueryWrapper<>();
        if (pageParam.getUserId() != null) {
            wrapper.eq(FinanceCurrencyTradeFlow::getUserId, pageParam.getUserId());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getCurrencyCode())) {
            wrapper.eq(FinanceCurrencyTradeFlow::getCurrencyCode, pageParam.getCurrencyCode());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getBizType())) {
            wrapper.eq(FinanceCurrencyTradeFlow::getBizType, pageParam.getBizType());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getTradeStatus())) {
            wrapper.eq(FinanceCurrencyTradeFlow::getTradeStatus, pageParam.getTradeStatus());
        }
        wrapper.orderByDesc(FinanceCurrencyTradeFlow::getCreateTime);
        return this.page(CommonPageRequest.defaultPage(), wrapper);
    }
}
