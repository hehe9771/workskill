/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.core.util;

import cn.dev33.satoken.config.SaTokenConfig;
import cn.dev33.satoken.stp.StpLogic;

/**
 * 构造 JWT Mixin StpLogic。Token 为 JWT（支持 extra），Session 仍走 Redis。
 *
 * @author lyq
 */
public final class SaJwtStpLogicFactory {

    private SaJwtStpLogicFactory() {
    }

    public static StpLogic mixin(String loginType, SaTokenConfig config) {
        StpLogic logic = new QlStpLogicJwtMixin(loginType);
        if (config != null) {
            logic.setConfig(config);
        }
        return logic;
    }
}
