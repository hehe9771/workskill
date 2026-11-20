/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.modular.third.request.iam;

import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import me.zhyd.oauth.config.AuthConfig;
import me.zhyd.oauth.enums.AuthUserGender;
import me.zhyd.oauth.enums.scope.AuthGiteeScope;
import me.zhyd.oauth.exception.AuthException;
import me.zhyd.oauth.model.AuthCallback;
import me.zhyd.oauth.model.AuthToken;
import me.zhyd.oauth.model.AuthUser;
import me.zhyd.oauth.request.AuthDefaultRequest;
import me.zhyd.oauth.utils.AuthScopeUtils;
import me.zhyd.oauth.utils.UrlBuilder;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

import java.security.Security;
import java.util.Map;

/**
 * 山信通认证源通用请求
 *
 * @author xuyuxiang
 **/
@Getter
public class AuthThirdIamRequest extends AuthDefaultRequest {

    static {
        Security.addProvider(new BouncyCastleProvider());
    }

    public AuthThirdIamRequest(AuthConfig config, Map<String, String> authSourceOidcBaseJson) {
        super(config, new AuthThirdIamCommonSource(authSourceOidcBaseJson.get("authorizeUrl"),
                authSourceOidcBaseJson.get("accessTokenUrl"),
                authSourceOidcBaseJson.get("userInfoUrl")));
    }

    @Override
    public AuthToken getAccessToken(AuthCallback authCallback) {
        String response = this.doPostAuthorizationCode(authCallback.getCode());
        com.alibaba.fastjson.JSONObject accessTokenObject = com.alibaba.fastjson.JSONObject.parseObject(response);
        this.checkResponse(accessTokenObject);
        return AuthToken.builder()
                .accessToken(accessTokenObject.getString("access_token"))
                .refreshToken(accessTokenObject.getString("refresh_token"))
                .scope(accessTokenObject.getString("scope"))
                .tokenType(accessTokenObject.getString("token_type"))
                .expireIn(accessTokenObject.getIntValue("expires_in"))
                .build();
    }

    @Override
    public AuthUser getUserInfo(AuthToken authToken) {
        String userInfo = this.doGetUserInfo(authToken);
        com.alibaba.fastjson.JSONObject userInfoObject = com.alibaba.fastjson.JSONObject.parseObject(userInfo);
        this.checkResponse(userInfoObject);
        return AuthUser.builder().rawUserInfo(userInfoObject)
                .uuid(userInfoObject.getString("sub"))
                .nickname(userInfoObject.getString("name"))
                .username(userInfoObject.getString("account"))
                .avatar(userInfoObject.getString("picture"))
                .email(userInfoObject.getString("email"))
                .gender(AuthUserGender.UNKNOWN)
                .token(authToken)
                .source(this.source.toString()).build();
    }

    private void checkResponse(JSONObject object) {
        if (object.getIntValue("code") != 200) {
            throw new AuthException(object.getString("msg"));
        }
    }

    @Override
    public String authorize(String state) {
        return UrlBuilder.fromBaseUrl(super.authorize(state)).queryParam("scope", this.getScopes(" ", true, AuthScopeUtils.getDefaultScopes(AuthGiteeScope.values()))).build();
    }
}
