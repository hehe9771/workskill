/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.clientmethod.service;

import vip.ql.pay.modular.clientmethod.param.PayClientMethodSwitchSaveItem;
import vip.ql.pay.modular.clientmethod.result.PayClientMethodMatrixResult;
import vip.ql.pay.modular.clientmethod.result.PayClientMethodsResult;

import java.math.BigDecimal;
import java.util.List;

/**
 * C端支付方式场景开关服务。
 *
 * @author lyq
 */
public interface PayClientMethodSwitchService {

    PayClientMethodMatrixResult matrix();

    void save(List<PayClientMethodSwitchSaveItem> items);

    PayClientMethodsResult listForClient(String scene);

    /** 传入剩余现金时，通道支付方式必须能轮询到商户才返回。 */
    PayClientMethodsResult listForClient(String scene, BigDecimal cashAmount);

    void validate(String scene, String payMethod);

    void validateCombined(String scene, String payMethod, boolean useBalance);
}
