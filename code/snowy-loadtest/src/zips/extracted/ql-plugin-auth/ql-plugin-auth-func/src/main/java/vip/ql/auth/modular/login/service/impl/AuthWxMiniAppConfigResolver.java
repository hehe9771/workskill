/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.modular.login.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vip.ql.auth.modular.login.mapper.AuthWxMiniRoutineConfigMapper;
import vip.ql.common.exception.CommonException;
import vip.ql.dev.api.DevConfigApi;

/**
 * 微信小程序 AppId/AppSecret：优先管理端小程序配置 ROUTINE，再回落 DEV_CONFIG。
 *
 * @author lyq
 */
@Slf4j
@Component
public class AuthWxMiniAppConfigResolver {

    static final String QL_WX_MINI_APP_ID_KEY = "QL_WX_MINI_APP_ID";
    static final String QL_WX_MINI_APP_SECRET_KEY = "QL_WX_MINI_APP_SECRET";
    static final String QL_PAY_WX_APP_ID_KEY = "QL_PAY_WX_APP_ID";
    static final String QL_PAY_WX_APP_SECRET_KEY = "QL_PAY_WX_APP_SECRET";

    @Resource
    private AuthWxMiniRoutineConfigMapper routineConfigMapper;

    @Resource
    private DevConfigApi devConfigApi;

    public String requireAppId() {
        String appId = firstValidAppId(routineAppId(),
                firstConfig(QL_WX_MINI_APP_ID_KEY, QL_PAY_WX_APP_ID_KEY));
        if (StrUtil.isBlank(appId)) {
            throw new CommonException("未配置微信小程序AppId");
        }
        return appId;
    }

    public String requireAppSecret() {
        String secret = firstValidSecret(routineAppSecret(),
                firstConfig(QL_WX_MINI_APP_SECRET_KEY, QL_PAY_WX_APP_SECRET_KEY));
        if (StrUtil.isBlank(secret)) {
            throw new CommonException("未配置微信小程序AppSecret");
        }
        return secret;
    }

    private String routineAppId() {
        return StrUtil.trim(routineJson().getStr("routineAppId"));
    }

    private String routineAppSecret() {
        return StrUtil.trim(routineJson().getStr("routineAppsecret"));
    }

    private JSONObject routineJson() {
        String json = null;
        try {
            json = routineConfigMapper.selectRoutineSetValue();
        } catch (Exception e) {
            log.warn(">>> 读取小程序配置 ROUTINE 失败：{}", e.getMessage());
        }
        if (StrUtil.isBlank(json) || !JSONUtil.isTypeJSON(json)) {
            return JSONUtil.createObj();
        }
        return JSONUtil.parseObj(json);
    }

    private String firstValidAppId(String primary, String fallback) {
        if (isValidAppId(primary)) {
            return primary;
        }
        if (isValidAppId(fallback)) {
            return fallback;
        }
        return null;
    }

    private String firstValidSecret(String primary, String fallback) {
        if (isValidSecret(primary)) {
            return primary;
        }
        if (isValidSecret(fallback)) {
            return fallback;
        }
        return null;
    }

    private String firstConfig(String primaryKey, String fallbackKey) {
        String value = StrUtil.trim(devConfigApi.getValueByKey(primaryKey));
        if (StrUtil.isNotBlank(value)) {
            return value;
        }
        return StrUtil.trim(devConfigApi.getValueByKey(fallbackKey));
    }

    private static boolean isValidAppId(String appId) {
        return StrUtil.isNotBlank(appId)
                && StrUtil.startWithIgnoreCase(appId, "wx")
                && !looksLikePlaceholder(appId);
    }

    private static boolean isValidSecret(String secret) {
        return StrUtil.isNotBlank(secret) && !looksLikePlaceholder(secret);
    }

    private static boolean looksLikePlaceholder(String value) {
        return StrUtil.contains(value, "微信") || StrUtil.containsIgnoreCase(value, "placeholder");
    }
}
