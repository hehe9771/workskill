package vip.ql.pay.modular.channel.support;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Set;

/**
 * 支付插件配置里的密钥只出掩码。保存时掩码或空值沿用库里的原文。
 */
public final class PayPluginConfigMask {

    private static final Set<String> SECRET_KEYS = Set.of("key", "apikey", "appkey", "signkey", "privatekey");

    private PayPluginConfigMask() {
    }

    public static String mask(String pluginConfigJson) {
        if (StrUtil.isBlank(pluginConfigJson)) {
            return pluginConfigJson;
        }
        JSONObject object = JSONUtil.parseObj(pluginConfigJson);
        maskObject(object);
        return object.toString();
    }

    public static String mergeSecrets(String incomingJson, String storedJson) {
        if (StrUtil.isBlank(storedJson)) {
            return incomingJson;
        }
        if (StrUtil.isBlank(incomingJson)) {
            return storedJson;
        }
        JSONObject incoming = JSONUtil.parseObj(incomingJson);
        JSONObject stored = JSONUtil.parseObj(storedJson);
        mergeObject(incoming, stored);
        return incoming.toString();
    }

    static String maskValue(String value) {
        if (value == null) {
            return null;
        }
        if (value.length() < 4) {
            return "****";
        }
        return "****" + value.substring(value.length() - 4);
    }

    private static void maskObject(JSONObject object) {
        for (String key : new ArrayList<>(object.keySet())) {
            Object value = object.get(key);
            if (value instanceof JSONObject nested) {
                maskObject(nested);
            } else if (isSecretKey(key) && value instanceof CharSequence) {
                object.set(key, maskValue(value.toString()));
            }
        }
    }

    private static void mergeObject(JSONObject incoming, JSONObject stored) {
        for (String key : new ArrayList<>(stored.keySet())) {
            Object oldValue = stored.get(key);
            if (!incoming.containsKey(key)) {
                continue;
            }
            Object newValue = incoming.get(key);
            if (oldValue instanceof JSONObject oldNested && newValue instanceof JSONObject newNested) {
                mergeObject(newNested, oldNested);
            } else if (isSecretKey(key) && oldValue instanceof CharSequence) {
                String submitted = newValue == null ? "" : newValue.toString();
                if (StrUtil.isBlank(submitted) || submitted.equals(maskValue(oldValue.toString()))) {
                    incoming.set(key, oldValue.toString());
                }
            }
        }
    }

    private static boolean isSecretKey(String key) {
        if (key == null) {
            return false;
        }
        String normalized = key.replace("_", "").replace("-", "").toLowerCase(Locale.ROOT);
        return SECRET_KEYS.contains(normalized);
    }
}
