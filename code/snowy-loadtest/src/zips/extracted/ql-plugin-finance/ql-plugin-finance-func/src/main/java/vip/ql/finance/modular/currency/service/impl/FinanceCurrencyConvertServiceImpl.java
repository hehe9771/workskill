/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import org.springframework.stereotype.Service;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.currency.entity.FinanceCurrencyConfig;
import vip.ql.finance.modular.currency.service.FinanceCurrencyConfigService;
import vip.ql.finance.modular.currency.service.FinanceCurrencyConvertService;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * 财务Currency换算服务实现
 *
 * @author lyq
 */
@Service
public class FinanceCurrencyConvertServiceImpl implements FinanceCurrencyConvertService {

    @Resource
    private FinanceCurrencyConfigService financeCurrencyConfigService;

    @Override
    public String normalizeCode(String currencyCode) {
        if (StrUtil.isBlank(currencyCode)) {
            return currencyCode;
        }
        String code = currencyCode.trim().toUpperCase(Locale.ROOT);
        return "CNY".equals(code) ? "BALANCE" : code;
    }

    @Override
    public FinanceCurrencyConfig requireEnabled(String currencyCode) {
        String code = normalizeCode(currencyCode);
        FinanceCurrencyConfig config = financeCurrencyConfigService.queryByCode(code);
        if (!"ENABLE".equalsIgnoreCase(config.getStatus())) {
            throw new CommonException("货币未启用：{}", code);
        }
        if (config.getConversionRate() == null
                || config.getConversionRate().compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("货币兑换比例未配置或非法：{}", code);
        }
        return config;
    }

    @Override
    public BigDecimal toRmb(String currencyCode, BigDecimal qty) {
        BigDecimal q = ObjectUtil.defaultIfNull(qty, BigDecimal.ZERO);
        if (q.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        FinanceCurrencyConfig config = requireEnabled(currencyCode);
        return q.multiply(config.getConversionRate()).setScale(2, moneyMode(currencyCode));
    }

    @Override
    public BigDecimal toCurrencyQty(String currencyCode, BigDecimal rmb) {
        BigDecimal amount = ObjectUtil.defaultIfNull(rmb, BigDecimal.ZERO);
        if (amount.compareTo(BigDecimal.ZERO) == 0) {
            FinanceCurrencyConfig config = requireEnabled(currencyCode);
            int precision = config.getDocPrecision() == null ? 2 : config.getDocPrecision();
            return BigDecimal.ZERO.setScale(precision, moneyMode(currencyCode));
        }
        FinanceCurrencyConfig config = requireEnabled(currencyCode);
        int precision = config.getDocPrecision() == null ? 2 : config.getDocPrecision();
        return amount.divide(config.getConversionRate(), precision, moneyMode(currencyCode));
    }

    /**
     * 复购券张数和人民币互化时只舍不进。
     * 1.39 张 × 0.5 是 0.695，进成 0.70 后再除回去要 1.40 张，会超过账户余额。
     */
    private RoundingMode moneyMode(String currencyCode) {
        return "VOUCHER".equals(normalizeCode(currencyCode)) ? RoundingMode.DOWN : RoundingMode.HALF_UP;
    }
}
