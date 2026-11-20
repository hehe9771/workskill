/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.dto;

import lombok.Builder;
import lombok.Getter;
import vip.ql.pay.modular.channel.entity.PayMerchant;
import vip.ql.pay.modular.channel.entity.PayPluginConfig;

import java.math.BigDecimal;

/**
 * 路由结果：选中的商户 + 插件配置
 */
@Getter
@Builder
public class PayRouteResult {

    private PayMerchant merchant;
    private PayPluginConfig pluginConfig;
    private String pluginCode;

    /** 匹配规则上的手续费率（百分数）；无规则时为 0 */
    private BigDecimal feeRate;

    /** 命中的路由规则 id；无规则兼容路径为空 */
    private Long ruleId;

    /** 选定的通道产品码 */
    private String payPlatform;
}
