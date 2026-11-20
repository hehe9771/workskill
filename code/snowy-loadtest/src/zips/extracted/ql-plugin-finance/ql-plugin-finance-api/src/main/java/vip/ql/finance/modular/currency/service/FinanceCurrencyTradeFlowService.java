/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.finance.modular.currency.entity.FinanceCurrencyTradeFlow;
import vip.ql.finance.modular.currency.param.FinanceCurrencyFlowPageParam;

import java.math.BigDecimal;

/**
 * 财务CurrencyTrade流水服务
 *
 * @author lyq
 */
public interface FinanceCurrencyTradeFlowService extends IService<FinanceCurrencyTradeFlow> {

    void appendFlow(Long userId, String currencyCode, BigDecimal changeAmount, BigDecimal balanceAfter,
                    String bizType, String bizId, String remark);

    Page<FinanceCurrencyTradeFlow> adminPage(FinanceCurrencyFlowPageParam pageParam);
}
