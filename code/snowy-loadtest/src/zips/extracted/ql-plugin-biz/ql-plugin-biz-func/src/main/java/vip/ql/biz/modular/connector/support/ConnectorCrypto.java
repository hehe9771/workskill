/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.connector.support;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.symmetric.AES;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * 凭据 JSON 的 AES 存取。解密失败时按明文返回，兼容历史数据。
 */
@Component
public class ConnectorCrypto {

    private final AES aes;

    public ConnectorCrypto(@Value("${ql.connector.aes-key:ql-connector-aes-key-32bytes!!}") String key) {
        byte[] raw = key.getBytes(StandardCharsets.UTF_8);
        if (raw.length != 16 && raw.length != 24 && raw.length != 32) {
            raw = Arrays.copyOf(raw, 32);
        }
        this.aes = SecureUtil.aes(raw);
    }

    public String encrypt(String plain) {
        if (StrUtil.isBlank(plain)) {
            return plain;
        }
        return aes.encryptBase64(plain);
    }

    public String decrypt(String cipher) {
        if (StrUtil.isBlank(cipher)) {
            return cipher;
        }
        try {
            return aes.decryptStr(cipher);
        } catch (Exception ex) {
            return cipher;
        }
    }
}
