/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.modular.sso.config;

import cn.dev33.satoken.sso.config.SaSsoClientConfig;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import vip.ql.common.prop.CommonProperties;

/**
 * 单点登录客户端配置
 *
 * @author xuyuxiang
 **/
@Configuration
public class AuthSsoConfigure {

    @Resource
    private CommonProperties commonProperties;

    /**
     * 配置SSO客户端相关参数
     */
    @Autowired
    private void configSsoClient(SaSsoClientConfig saSsoClientConfig) {
        saSsoClientConfig.setCurrSsoLogin(commonProperties.getBackendUrl() + "/auth/sso/b/doLoginByTicket");
        saSsoClientConfig.setCurrSsoLogoutCall(commonProperties.getBackendUrl() + "/auth/sso/b/logoutCall");
        saSsoClientConfig.setIsHttp(true);
        saSsoClientConfig.setIsSlo(true);
        saSsoClientConfig.setRegLogoutCall(true);
        saSsoClientConfig.setIsCheckSign(true);
    }
}
