/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.service;

import vip.ql.pay.modular.channel.entity.PayMerchant;
import vip.ql.pay.modular.channel.entity.PayRouteRule;

/**
 * 支付通道配置保存（含额度校验与事务回滚）
 */
public interface PayChannelConfigService {

    void saveMerchant(PayMerchant merchant);

    void saveRoute(PayRouteRule rule);
}
