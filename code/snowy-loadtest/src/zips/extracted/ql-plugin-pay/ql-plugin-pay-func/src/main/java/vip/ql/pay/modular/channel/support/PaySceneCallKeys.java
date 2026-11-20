/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.support;

import cn.hutool.core.util.StrUtil;
import vip.ql.common.exception.CommonException;

/**
 * 支付商户轮询的场景桶键
 */
public final class PaySceneCallKeys {

    public static final int MAX_LENGTH = 64;

    private PaySceneCallKeys() {
    }

    public static String normalize(String payScene) {
        String scene = StrUtil.trim(payScene);
        if (StrUtil.isBlank(scene)) {
            return "";
        }
        if (scene.length() > MAX_LENGTH) {
            throw new CommonException("当前支付通道暂不可用");
        }
        return scene;
    }
}
