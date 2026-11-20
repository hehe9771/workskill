/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base32;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

/**
 * 动态口令工具类
 *
 * @author xuyuxiang
 */
@Slf4j
public class CommonOtpUtil {

    /**
     * 生成动态口令密钥
     *
     * @return 动态口令密钥
     */
    public static String generateSecretKey() {
        SecureRandom random = new SecureRandom();
        byte[] key = new byte[20]; // 必须为 20 字节（160 位）
        random.nextBytes(key);
        Base32 base32 = new Base32();
        return base32.encodeToString(key).replace("=", ""); // 移除填充符
    }

    /**
     * 获取动态口令 URI
     *
     * @param secretKey 密钥
     * @param issuer 发行者
     * @param account 账号
     * @return 动态口令 URI
     */
    public static String getTotUri(String secretKey, String issuer, String account) {
        return String.format(
                "otpauth://totp/%s:%s?secret=%s&issuer=%s&algorithm=SHA1&digits=6&period=30",
                urlEncode(issuer),
                urlEncode(account),
                secretKey,
                urlEncode(issuer)
        );
    }

    /**
     * URL 编码
     *
     * @param value 待编码的值
     * @return 编码后的值
     */
    public static String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    /**
     * 校验动态口令：当前 30 秒窗口前后各扩 timeWindow 格，任意一格匹配即通过。
     */
    public static boolean validateCode(String secretKey, String code, int timeWindow) {
        try {
            byte[] key = decodeSecretKey(secretKey);
            long time = System.currentTimeMillis() / 1000 / 30;

            for (int i = -timeWindow; i <= timeWindow; i++) {
                String calculatedCode = getOtpCode(key, time + i);
                if (calculatedCode.equals(code)) {
                    return true;
                }
            }
        } catch (Exception e) {
            log.error(">>> 校验出现异常：", e);
        }
        return false;
    }

    /**
     * 解码密钥
     *
     * @param secretKey 密钥
     * @return 解码后的密钥
     */
    public static byte[] decodeSecretKey(String secretKey) {
        Base32 base32 = new Base32();
        // 手动补全 Base32 填充符"="
        int padding = (8 - (secretKey.length() % 8)) % 8;
        return base32.decode(secretKey + "=".repeat(padding));
    }

    /**
     * TOTP 六位码：HmacSHA1 后按 RFC4226 动态截取 31 位再对 1e6 取模。
     */
    public static String getOtpCode(byte[] key, long time) {
        byte[] counter = new byte[8];
        for (int i = 7; i >= 0; i--) {
            counter[i] = (byte) (time & 0xFF);
            time >>= 8;
        }

        Mac mac;
        try {
            mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(key, "HmacSHA1"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        byte[] hash = mac.doFinal(counter);

        // 末字节低 4 位当偏移，拼 4 字节再去掉符号位
        int offset = hash[hash.length - 1] & 0xF;
        int binary = ((hash[offset] & 0x7F) << 24) |
                ((hash[offset + 1] & 0xFF) << 16) |
                ((hash[offset + 2] & 0xFF) << 8) |
                (hash[offset + 3] & 0xFF);

        int otp = binary % 1000000;
        return String.format("%06d", otp);
    }
}
