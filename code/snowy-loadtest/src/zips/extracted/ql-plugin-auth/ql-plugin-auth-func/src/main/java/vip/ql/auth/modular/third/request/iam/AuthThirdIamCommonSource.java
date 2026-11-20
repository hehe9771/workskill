/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.modular.third.request.iam;

import me.zhyd.oauth.config.AuthSource;
import me.zhyd.oauth.request.AuthDefaultRequest;

/**
 * 山信通认证源通用源
 *
 * @author xuyuxiang
 **/
public record AuthThirdIamCommonSource(String authorizeUrl, String accessTokenUrl, String userInfoUrl) implements AuthSource {

    @Override
    public String authorize() {
        return this.authorizeUrl;
    }

    @Override
    public String accessToken() {
        return this.accessTokenUrl;
    }

    @Override
    public String userInfo() {
        return this.userInfoUrl;
    }

    @Override
    public Class<? extends AuthDefaultRequest> getTargetClass() {
        return AuthThirdIamRequest.class;
    }


    @Override
    public String toString() {
        return "IAM";
    }
}
