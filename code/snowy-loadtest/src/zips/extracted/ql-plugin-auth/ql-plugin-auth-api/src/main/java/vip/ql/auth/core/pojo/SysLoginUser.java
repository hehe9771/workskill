/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.core.pojo;

import vip.ql.auth.core.enums.SysUserStatusEnum;

/**
 * 登录用户对象
 *
 * @author xuyuxiang
 **/
public class SysLoginUser extends SaBaseLoginUser {

    /**
     * 实现是否可以登录
     *
     * @author xuyuxiang
     * @date 2026/7/8 9:36
     **/
    @Override
    public Boolean getEnabled() {
        // 仅判断状态是否正常，可自行扩展
        return getUserStatus().equals(SysUserStatusEnum.ENABLE.getValue());
    }
}
