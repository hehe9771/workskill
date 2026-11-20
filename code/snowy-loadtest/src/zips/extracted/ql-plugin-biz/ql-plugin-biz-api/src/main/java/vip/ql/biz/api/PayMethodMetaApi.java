/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.api;

import java.util.List;
import java.util.Map;

/**
 * 支付方式 / 支付场景元数据 API。
 *
 * @author lyq
 */
public interface PayMethodMetaApi {

    /**
     * 同步客户端支付场景允许的支付方式。
     *
     * @param sceneToMethods scene code -> enabled PAY_METHOD codes
     */
    void syncClientSceneAllowedMethods(Map<String, List<String>> sceneToMethods);

    /**
     * 刷新支付方式元数据缓存。
     */
    void refreshCache();
}
