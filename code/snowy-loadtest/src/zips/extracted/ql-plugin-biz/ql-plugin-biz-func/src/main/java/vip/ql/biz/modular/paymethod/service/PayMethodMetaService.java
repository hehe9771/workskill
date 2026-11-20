/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.paymethod.service;

import vip.ql.biz.modular.paymethod.result.PayMethodOptionResult;
import vip.ql.biz.modular.paymethod.result.PaySceneOptionResult;

import java.util.List;

/**
 * 支付方式 / 支付场景字典元数据
 *
 * @author lyq
 */
public interface PayMethodMetaService {

    /**
     * 按支付场景返回可选支付方式
     */
    List<PayMethodOptionResult> options(String scene);

    /**
     * 汇总各支付场景 allowedMethods 中出现过的支付方式；group 非空时再按 channel/asset/offline 过滤。
     */
    List<PayMethodOptionResult> optionsUnion(String group);

    /**
     * 支付场景列表（可按 sceneType 过滤）
     */
    List<PaySceneOptionResult> sceneOptions(String sceneType);

    /**
     * 订单筛选等：PAY_METHOD code → 可能落库的 pay_type 列表
     */
    List<String> resolveStorageCodes(String payMethodCode);

    /**
     * 校验场景下支付方式是否允许
     */
    void validate(String scene, String payMethodCode);

    /**
     * 历史 code 归一为 PAY_METHOD.dictValue
     */
    String normalize(String code);

    /**
     * 财务汇总键
     */
    String resolveRollup(String payMethodCode);

    /**
     * 解析支付平台码（pay_order.pay_platform）
     */
    String resolvePlatform(String payMethodCode);

    /**
     * 字典变更后刷新缓存
     */
    void refreshCache();
}
