/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.revenue.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.ql.finance.modular.revenue.enums.FinanceRevenueTypeEnum;
import vip.ql.finance.modular.revenue.service.FinanceRevenueScheduleService;
import vip.ql.finance.modular.rule.result.FinanceRevenueRulesResult;
import vip.ql.finance.modular.rule.service.FinanceRuleConfigService;

import java.util.Date;

/**
 * 财务分润Schedule服务实现
 *
 * @author lyq
 */
@Service
public class FinanceRevenueScheduleServiceImpl implements FinanceRevenueScheduleService {

    @Resource
    private FinanceRuleConfigService financeRuleConfigService;

    /**
     * 按收益类型取冷静期天数，算出可入账时间。
     */
    @Override
    public Date calculateSettleAt(String revenueType, Date businessTime) {
        Date baseTime = ObjectUtil.defaultIfNull(businessTime, new Date());
        int days = coolingDays(revenueType);
        return days <= 0 ? baseTime : DateUtil.offsetDay(baseTime, days);
    }

    /**
     * 冷静期：配送订单/招商订单/推广佣金/配送费各走配置，其余按商城订单天数。
     */
    @Override
    public int coolingDays(String revenueType) {
        FinanceRevenueRulesResult rules = financeRuleConfigService.getRevenueRules();
        if (FinanceRevenueTypeEnum.DELIVERY_ORDER.getValue().equals(revenueType)) {
            return ObjectUtil.defaultIfNull(rules.getDeliveryOrderDays(), 3);
        }
        if (FinanceRevenueTypeEnum.BUSINESS_ORDER.getValue().equals(revenueType)) {
            return ObjectUtil.defaultIfNull(rules.getBusinessOrderDays(), 5);
        }
        if (FinanceRevenueTypeEnum.PROMOTION_COMMISSION.getValue().equals(revenueType)) {
            return ObjectUtil.defaultIfNull(rules.getPromotionCommissionDays(), 7);
        }
        if (FinanceRevenueTypeEnum.DELIVERY_FEE.getValue().equals(revenueType)) {
            return ObjectUtil.defaultIfNull(rules.getDeliveryFeeDays(), 1);
        }
        return ObjectUtil.defaultIfNull(rules.getShopOrderDays(), 7);
    }
}
