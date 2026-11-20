/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.horn.support;

import cn.hutool.crypto.digest.DigestUtil;

/**
 * 云喇叭取 token 的 password：MD5(secret=密钥&times=13位毫秒&username=账号) 转大写。
 */
public final class ShopHornSign {

    private ShopHornSign() {
    }

    public static String password(String username, String secret, long times) {
        String raw = "secret=" + secret + "&times=" + times + "&username=" + username;
        return DigestUtil.md5Hex(raw).toUpperCase();
    }

    /**
     * 同一业务对象、同一单号得到稳定的 32 位请求号，厂商据此去重。
     */
    public static String reqId(String modelName, String modelId, String orderNo) {
        String raw = modelName + "|" + modelId + "|" + (orderNo == null ? "" : orderNo);
        return DigestUtil.md5Hex(raw);
    }
}
