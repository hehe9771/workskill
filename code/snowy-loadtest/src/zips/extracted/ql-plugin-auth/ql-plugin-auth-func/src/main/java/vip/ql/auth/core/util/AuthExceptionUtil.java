/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.core.util;

import cn.dev33.satoken.exception.*;
import cn.hutool.http.HttpStatus;
import lombok.extern.slf4j.Slf4j;
import vip.ql.common.pojo.CommonResult;
import vip.ql.common.util.CommonServletUtil;

/**
 * 认证相关异常处理工具类
 *
 * @author xuyuxiang
 **/
@Slf4j
public class AuthExceptionUtil {

    /**
     * 根据错误类型获取对应的CommonResult（只处理SaToken相关异常）
     *
     * @author xuyuxiang
     * @date 2026/6/27 18:12
     **/
    public static CommonResult<String> getCommonResult(Exception e) {
        CommonResult<String> commonResult;
        if (e instanceof NotLoginException notLoginException) {

            // 如果是未登录异常 401
            commonResult = CommonResult.get(HttpStatus.HTTP_UNAUTHORIZED, notLoginMessage(notLoginException), null);
        } else if (e instanceof NotRoleException notRoleException) {

            // 如果是角色异常 403
            commonResult = CommonResult.get(HttpStatus.HTTP_FORBIDDEN, "无此角色：" + notRoleException.getRole() +
                    "，接口地址：" + CommonServletUtil.getRequest().getServletPath(), null);
        } else if (e instanceof NotPermissionException notPermissionException) {

            // 如果是权限异常 403
            commonResult = CommonResult.get(HttpStatus.HTTP_FORBIDDEN, "无此权限：" + notPermissionException.getPermission(), null);
        } else if (e instanceof DisableServiceException disableServiceException) {

            // 如果是被封禁异常 403
            commonResult = CommonResult.get(HttpStatus.HTTP_FORBIDDEN, "账号被封禁：" + disableServiceException.getDisableTime() + "秒后解封", null);
        } else if (e instanceof SaTokenException saTokenException) {

            // 如果是SaToken异常 直接返回
            commonResult = CommonResult.error(saTokenException.getMessage());
        } else {
            // 未知异常才打印
            log.error(">>> 服务器未知异常，请求地址：{}，具体信息：", CommonServletUtil.getRequest().getRequestURL(), e);
            // 未知异常返回服务器异常（此处不可能执行进入，因为本方法处理的一定是SaToken的异常，此处仅为安全性考虑）
            commonResult = CommonResult.error();
        }
        return commonResult;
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
