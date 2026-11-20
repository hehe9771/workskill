/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.modular.third.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import me.zhyd.oauth.model.AuthCallback;
import vip.ql.auth.modular.third.entity.AuthThirdUser;
import vip.ql.auth.modular.third.param.AuthThirdBindAccountParam;
import vip.ql.auth.modular.third.param.AuthThirdCallbackParam;
import vip.ql.auth.modular.third.param.AuthThirdRenderParam;
import vip.ql.auth.modular.third.param.AuthThirdUserPageParam;
import vip.ql.auth.modular.third.result.AuthThirdRenderResult;

/**
 * 第三方登录Service接口
 *
 * @author xuyuxiang
 **/
public interface AuthThirdService extends IService<AuthThirdUser> {

    /**
     * 第三方登录页面渲染，返回授权结果
     *
     * @author xuyuxiang
     * @date 2026/6/13 12:18
     **/
    AuthThirdRenderResult render(AuthThirdRenderParam authThirdRenderParam);

    /**
     * 第三方登录授权回调，返回登录token
     *
     * @author xuyuxiang
     * @date 2026/8/16 15:00
     **/
    String callback(AuthThirdCallbackParam authThirdCallbackParam, AuthCallback authCallback);

    /**
     * 第三方登录绑定账号
     *
     * @author xuyuxiang
     * @date 2026/8/10 14:06
     */
    String bindAccount(AuthThirdBindAccountParam authThirdBindAccountParam);

    /**
     * 获取三方用户分页
     *
     * @author xuyuxiang
     * @date 2026/8/31 17:42
     */
    Page<AuthThirdUser> page(AuthThirdUserPageParam authThirdUserPageParam);
}
