/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.modular.sso.service;

import vip.ql.auth.modular.sso.param.AuthGetSsoAuthUrlParam;
import vip.ql.auth.modular.sso.param.AuthSsoTicketLoginParam;

/**
 * 单点登录Service接口
 *
 * @author xuyuxiang
 **/
public interface AuthSsoService {

    /**
     * 获取认证中心地址
     *
     * @author xuyuxiang
     * @date 2026/7/22 13:30
     **/
    String getSsoAuthUrl(AuthGetSsoAuthUrlParam authGetSsoAuthUrlParam, String type);

    /**
     * 根据ticket执行单点登录
     *
     * @author xuyuxiang
     * @date 2026/8/15 17:06
     **/
    String doLoginByTicket(AuthSsoTicketLoginParam authSsoTicketLoginParam, String type);

    /**
     * 单点注销回调
     *
     * @author xuyuxiang
     * @date 2026/7/21 12:21
     **/
    Object logoutCall(String type);

    /**
     * 推送客户端地址
     *
     * @author xuyuxiang
     * @date 2026/8/3 9:06
     **/
    Object pushClient(String type);
}
