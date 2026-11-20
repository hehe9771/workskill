/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.modular.login.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import vip.ql.auth.modular.login.service.AuthWxMiniClient;
import vip.ql.auth.modular.login.service.AuthWxMiniSession;
import vip.ql.common.cache.CommonCacheOperator;
import vip.ql.common.exception.CommonException;

import java.util.HashMap;
import java.util.Map;

/**
 * 微信小程序开放接口实现
 *
 * @author lyq
 **/
@Slf4j
@Service
public class AuthWxMiniClientImpl implements AuthWxMiniClient {

    private static final String ACCESS_TOKEN_CACHE_PREFIX = "wx-mini-stable-token:";
    private static final String JSCODE2SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session";
    private static final String STABLE_TOKEN_URL = "https://api.weixin.qq.com/cgi-bin/stable_token";
    private static final String PHONE_NUMBER_URL = "https://api.weixin.qq.com/wxa/business/getuserphonenumber";

    @Resource
    private AuthWxMiniAppConfigResolver appConfigResolver;

    @Resource
    private CommonCacheOperator commonCacheOperator;

    @Override
    public AuthWxMiniSession code2Session(String jsCode) {
        String appId = appConfigResolver.requireAppId();
        Map<String, Object> query = new HashMap<>();
        query.put("appid", appId);
        query.put("secret", appConfigResolver.requireAppSecret());
        query.put("js_code", jsCode);
        query.put("grant_type", "authorization_code");
        log.info(">>> 微信小程序 code2Session 使用 AppId={}", appId);
        JSONObject response = JSONUtil.parseObj(HttpUtil.get(JSCODE2SESSION_URL, query));
        assertWeChatOk(response, "微信登录凭证无效或已过期");
        String openid = response.getStr("openid");
        if (StrUtil.isBlank(openid)) {
            log.warn(">>> 微信小程序code换取openid失败，errcode={}，errmsg={}",
                    response.getStr("errcode"), response.getStr("errmsg"));
            throw new CommonException("微信登录凭证无效或已过期");
        }
        AuthWxMiniSession session = new AuthWxMiniSession();
        session.setOpenid(openid);
        session.setUnionid(response.getStr("unionid"));
        session.setSessionKey(response.getStr("session_key"));
        return session;
    }

    @Override
    public String getPhoneNumber(String phoneCode) {
        if (StrUtil.isBlank(phoneCode)) {
            throw new CommonException("微信手机号授权码不能为空");
        }
        JSONObject response = requestPhoneNumber(phoneCode, getAccessToken(false));
        if (Integer.valueOf(40001).equals(response.getInt("errcode"))) {
            log.warn(">>> 微信手机号凭证已失效，刷新后重试");
            evictAccessToken();
            response = requestPhoneNumber(phoneCode, getAccessToken(true));
        }
        assertWeChatOk(response, "微信手机号授权失败");
        JSONObject phoneInfo = response.getJSONObject("phone_info");
        if (phoneInfo == null) {
            throw new CommonException("微信手机号授权失败");
        }
        String phone = StrUtil.blankToDefault(phoneInfo.getStr("purePhoneNumber"), phoneInfo.getStr("phoneNumber"));
        if (StrUtil.isBlank(phone)) {
            throw new CommonException("未获取到微信授权手机号");
        }
        return phone;
    }

    private JSONObject requestPhoneNumber(String phoneCode, String accessToken) {
        String url = PHONE_NUMBER_URL + "?access_token=" + accessToken;
        String body = JSONUtil.createObj().set("code", phoneCode).toString();
        return JSONUtil.parseObj(HttpUtil.createPost(url)
                .body(body)
                .contentType("application/json")
                .execute()
                .body());
    }

    /**
     * 稳定版凭证不会被其他服务刷新普通 token 时顶掉。forceRefresh 只在 40001 重试时使用。
     */
    private String getAccessToken(boolean forceRefresh) {
        String appId = appConfigResolver.requireAppId();
        String cacheKey = ACCESS_TOKEN_CACHE_PREFIX + appId;
        if (!forceRefresh) {
            Object cached = commonCacheOperator.get(cacheKey);
            if (cached != null && StrUtil.isNotBlank(String.valueOf(cached))) {
                return String.valueOf(cached);
            }
        }
        String body = JSONUtil.createObj()
                .set("grant_type", "client_credential")
                .set("appid", appId)
                .set("secret", appConfigResolver.requireAppSecret())
                .set("force_refresh", forceRefresh)
                .toString();
        JSONObject response = JSONUtil.parseObj(HttpUtil.createPost(STABLE_TOKEN_URL)
                .body(body)
                .contentType("application/json")
                .execute()
                .body());
        assertWeChatOk(response, "获取微信接口凭证失败");
        String accessToken = response.getStr("access_token");
        if (StrUtil.isBlank(accessToken)) {
            throw new CommonException("获取微信接口凭证失败");
        }
        int expiresIn = response.getInt("expires_in", 7200);
        commonCacheOperator.put(cacheKey, accessToken, Math.max(expiresIn - 200, 60));
        return accessToken;
    }

    private void evictAccessToken() {
        commonCacheOperator.remove(ACCESS_TOKEN_CACHE_PREFIX + appConfigResolver.requireAppId());
    }

    private void assertWeChatOk(JSONObject response, String defaultMessage) {
        Integer errcode = response.getInt("errcode");
        if (errcode != null && errcode != 0) {
            log.warn(">>> 微信接口失败，errcode={}，errmsg={}", errcode, response.getStr("errmsg"));
            throw new CommonException(defaultMessage);
        }
    }
}
