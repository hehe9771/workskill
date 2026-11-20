/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.invite.support;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vip.ql.common.cache.CommonCacheOperator;
import vip.ql.common.exception.CommonException;
import vip.ql.dev.api.DevConfigApi;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import vip.ql.shopconfig.core.enums.ShopConfigSettingKeyEnum;
import vip.ql.shopconfig.modular.setting.entity.ShopConfigSetting;
import vip.ql.shopconfig.modular.setting.service.ShopConfigSettingService;
import vip.ql.shopconfig.modular.setting.support.ShopConfigSettingQuerySupport;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * 邀请海报小程序码。scene 是邀请人账号，扫码打开登录页后绑定推荐人。
 * scene 最长 32 个可见字符，只接受微信允许的字符。
 */
@Slf4j
@Component
public class MemberInviteWxacodeClient {

    static final String LOGIN_PAGE = "pages/auth/login/index";
    private static final String CACHE_PREFIX = "wx-mini-stable-token:";
    private static final String STABLE_TOKEN_URL = "https://api.weixin.qq.com/cgi-bin/stable_token";
    private static final String WXACODE_URL = "https://api.weixin.qq.com/wxa/getwxacodeunlimit?access_token=";
    private static final String APP_ID_KEY = "QL_WX_MINI_APP_ID";
    private static final String APP_SECRET_KEY = "QL_WX_MINI_APP_SECRET";

    @Resource
    private ShopConfigSettingService shopConfigSettingService;

    @Resource
    private DevConfigApi devConfigApi;

    @Resource
    private CommonCacheOperator commonCacheOperator;

    public String createInviteCode(String account) {
        String scene = inviteScene(account);
        byte[] image = requestCode(scene, false);
        return Base64.getEncoder().encodeToString(image);
    }

    /** 邀请人账号直接作为 scene，登录页据此绑定推荐人。 */
    static String inviteScene(String account) {
        String scene = StrUtil.trim(account);
        if (StrUtil.isBlank(scene) || scene.length() > 32 || !scene.matches("[0-9A-Za-z!#$&'()*+,/:;=?@\\-._~]+")) {
            throw new CommonException("邀请码无法生成小程序码");
        }
        return scene;
    }

    private byte[] requestCode(String scene, boolean refreshed) {
        String accessToken = accessToken(refreshed);
        String body = JSONUtil.createObj()
                .set("scene", scene)
                .set("page", LOGIN_PAGE)
                .set("check_path", false)
                .set("env_version", "release")
                .set("width", 430)
                .toString();
        try (HttpResponse response = HttpUtil.createPost(WXACODE_URL + accessToken)
                .body(body)
                .contentType("application/json")
                .execute()) {
            byte[] bytes = response.bodyBytes();
            String contentType = response.header("Content-Type");
            if (isJsonPayload(contentType, bytes)) {
                JSONObject json = JSONUtil.parseObj(new String(bytes, StandardCharsets.UTF_8));
                if (!refreshed && Integer.valueOf(40001).equals(json.getInt("errcode"))) {
                    evictAccessToken();
                    return requestCode(scene, true);
                }
                log.warn(">>> 邀请小程序码失败，errcode={}，errmsg={}", json.getInt("errcode"), json.getStr("errmsg"));
                throw new CommonException("小程序码生成失败");
            }
            if (bytes == null || bytes.length == 0) {
                throw new CommonException("小程序码生成失败");
            }
            return bytes;
        }
    }

    static boolean isJsonPayload(String contentType, byte[] body) {
        if (contentType != null && contentType.toLowerCase().contains("json")) {
            return true;
        }
        return body != null && body.length > 0 && body[0] == '{';
    }

    private String accessToken(boolean forceRefresh) {
        String appId = requireAppId();
        String cacheKey = CACHE_PREFIX + appId;
        if (!forceRefresh && commonCacheOperator != null) {
            Object cached = commonCacheOperator.get(cacheKey);
            if (cached != null && StrUtil.isNotBlank(String.valueOf(cached))) {
                return String.valueOf(cached);
            }
        }
        String body = JSONUtil.createObj()
                .set("grant_type", "client_credential")
                .set("appid", appId)
                .set("secret", requireAppSecret())
                .set("force_refresh", forceRefresh)
                .toString();
        JSONObject response = JSONUtil.parseObj(HttpUtil.createPost(STABLE_TOKEN_URL)
                .body(body)
                .contentType("application/json")
                .execute()
                .body());
        Integer errcode = response.getInt("errcode");
        if (errcode != null && errcode != 0) {
            log.warn(">>> 微信凭证失败，errcode={}，errmsg={}", errcode, response.getStr("errmsg"));
            throw new CommonException("小程序码生成失败");
        }
        String token = response.getStr("access_token");
        if (StrUtil.isBlank(token)) {
            throw new CommonException("小程序码生成失败");
        }
        if (commonCacheOperator != null) {
            int expiresIn = response.getInt("expires_in", 7200);
            commonCacheOperator.put(cacheKey, token, Math.max(expiresIn - 200, 60));
        }
        return token;
    }

    private void evictAccessToken() {
        if (commonCacheOperator == null) {
            return;
        }
        commonCacheOperator.remove(CACHE_PREFIX + requireAppId());
    }

    private String requireAppId() {
        String appId = first(StrUtil.trim(routine().getStr("routineAppId")), configValue(APP_ID_KEY));
        if (StrUtil.isBlank(appId)) {
            throw new CommonException("未配置微信小程序AppId");
        }
        return appId;
    }

    private String requireAppSecret() {
        String secret = first(StrUtil.trim(routine().getStr("routineAppsecret")), configValue(APP_SECRET_KEY));
        if (StrUtil.isBlank(secret)) {
            throw new CommonException("未配置微信小程序AppSecret");
        }
        return secret;
    }

    private JSONObject routine() {
        if (shopConfigSettingService == null) {
            return JSONUtil.createObj();
        }
        try {
            return ShopConfigSettingQuerySupport.chooseObjectWithField(
                    shopConfigSettingService.list(new LambdaQueryWrapper<ShopConfigSetting>()
                                    .eq(ShopConfigSetting::getSetKey, ShopConfigSettingKeyEnum.ROUTINE.getValue()))
                            .stream()
                            .map(ShopConfigSetting::getSetValue)
                            .toList(),
                    "routineAppsecret");
        } catch (Exception e) {
            log.warn(">>> 读取小程序配置失败：{}", e.getMessage());
            return JSONUtil.createObj();
        }
    }

    private String configValue(String key) {
        if (devConfigApi == null) {
            return "";
        }
        return StrUtil.trim(devConfigApi.getValueByKey(key));
    }

    private static String first(String primary, String fallback) {
        return StrUtil.isNotBlank(primary) ? primary : StrUtil.blankToDefault(fallback, "");
    }
}
