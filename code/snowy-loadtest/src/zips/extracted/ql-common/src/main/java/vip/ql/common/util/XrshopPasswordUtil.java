/**
 * 青蓝集团3.0系统开发 **/
/*
 * 源自 jjjshop PasswordUtil：C 端登录密码加盐 SHA-256。
 * 用于 xrshop20 迁移用户密码兼容校验。
 */
package vip.ql.common.util;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;

/**
 * xrshop20 / jjjshop 密码工具（PasswordUtil 等价实现）
 *
 * <p>算法：SHA-256 十六进制摘要，原文为 {@code password + salt}。</p>
 * <p>迁移落库格式：{@code XRSHOP20:{salt}:{hash}}，登录时优先按该格式校验，
 * 通过后可升级为平台 SM3。</p>
 *
 * @author lyq
 */
public final class XrshopPasswordUtil {

    /** 迁移密码前缀，便于与平台 SM3 哈希区分 */
    public static final String LEGACY_PREFIX = "XRSHOP20:";

    private XrshopPasswordUtil() {
    }

    /**
     * 密码加盐后 SHA-256（与源站 PasswordUtil.encrypt 一致）
     *
     * @param password 明文密码
     * @param salt     盐值
     * @return 64 位小写十六进制
     */
    public static String encrypt(String password, String salt) {
        if (StrUtil.isBlank(password)) {
            throw new IllegalArgumentException("密码不能为空");
        }
        if (StrUtil.isBlank(salt)) {
            throw new IllegalArgumentException("盐值不能为空");
        }
        return DigestUtil.sha256Hex(password + salt);
    }

    /**
     * 组装迁移落库字符串
     */
    public static String encodeLegacyStored(String salt, String passwordHash) {
        if (StrUtil.hasBlank(salt, passwordHash)) {
            return null;
        }
        return LEGACY_PREFIX + salt + ":" + passwordHash;
    }

    /**
     * 是否为 xrshop20 迁移密码格式
     */
    public static boolean isLegacyStored(String storedPassword) {
        return StrUtil.isNotBlank(storedPassword) && storedPassword.startsWith(LEGACY_PREFIX);
    }

    /**
     * 校验明文是否匹配迁移密码；非 XRSHOP20 前缀或盐/哈希缺失一律 false。
     */
    public static boolean matches(String plainPassword, String storedPassword) {
        if (StrUtil.isBlank(plainPassword) || !isLegacyStored(storedPassword)) {
            return false;
        }
        String body = storedPassword.substring(LEGACY_PREFIX.length());
        int idx = body.indexOf(':');
        if (idx <= 0 || idx >= body.length() - 1) {
            // 格式必须是 XRSHOP20:{salt}:{hash}
            return false;
        }
        String salt = body.substring(0, idx);
        String hash = body.substring(idx + 1);
        return encrypt(plainPassword, salt).equalsIgnoreCase(hash);
    }
}
