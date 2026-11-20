package vip.ql.finance.feign.result;

import java.math.BigDecimal;

/**
 * 货币兑人民币比例。只带兑换所需字段，完整配置里的时间和主键不会参与反序列化。
 */
public class FinanceCurrencyRateResult {

    private String currencyCode;
    private BigDecimal conversionRate;
    private String status;

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public BigDecimal getConversionRate() {
        return conversionRate;
    }

    public void setConversionRate(BigDecimal conversionRate) {
        this.conversionRate = conversionRate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
