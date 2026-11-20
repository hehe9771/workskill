/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.core.util;

import cn.dev33.satoken.exception.DisableServiceException;
import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import cn.dev33.satoken.exception.SaTokenException;
import cn.hutool.http.HttpStatus;
import lombok.extern.slf4j.Slf4j;
import vip.ql.common.pojo.CommonResult;
import vip.ql.common.util.CommonServletUtil;

/**
 * Sa-Token 异常转 CommonResult：未登录 401，无角色/无权限/封禁 403。
 *
 * @author xuyuxiang
 */
@Slf4j
public class AuthExceptionUtil {

    public static CommonResult<String> getCommonResult(Exception e) {
        if (e instanceof NotLoginException notLoginException) {
            return CommonResult.get(HttpStatus.HTTP_UNAUTHORIZED, notLoginMessage(notLoginException), null);
        }
        if (e instanceof NotRoleException notRoleException) {
            return CommonResult.get(HttpStatus.HTTP_FORBIDDEN, "无此角色：" + notRoleException.getRole()
                    + "，接口地址：" + CommonServletUtil.getRequest().getServletPath(), null);
        }
        if (e instanceof NotPermissionException notPermissionException) {
            return CommonResult.get(HttpStatus.HTTP_FORBIDDEN, "无此权限：" + notPermissionException.getPermission(), null);
        }
        if (e instanceof DisableServiceException disableServiceException) {
            return CommonResult.get(HttpStatus.HTTP_FORBIDDEN,
                    "账号被封禁：" + disableServiceException.getDisableTime() + "秒后解封", null);
        }
        if (e instanceof SaTokenException saTokenException) {
            return CommonResult.error(saTokenException.getMessage());
        }
        log.error(">>> 服务器未知异常，请求地址：{}，具体信息：", CommonServletUtil.getRequest().getRequestURL(), e);
        return CommonResult.error();
    }

    /** 无效 token 的原文会带上 token 内容，页面只提示没有登录。 */
    private static String notLoginMessage(NotLoginException exception) {
        String raw = exception.getMessage();
        if (raw != null && (raw.startsWith("token 无效") || raw.contains("未能读取到有效")
                || raw.contains("未按照指定前缀") || raw.contains("jwt"))) {
            return "没有登录";
        }
        return "登录已过期";
    }
}
