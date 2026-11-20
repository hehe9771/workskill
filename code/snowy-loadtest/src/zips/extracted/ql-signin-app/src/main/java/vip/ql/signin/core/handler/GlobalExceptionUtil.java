/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.core.handler;

import cn.dev33.satoken.exception.SaTokenException;
import lombok.extern.slf4j.Slf4j;
import vip.ql.common.exception.CommonException;
import vip.ql.common.pojo.CommonResult;
import vip.ql.common.util.CommonExceptionDetailUtil;
import vip.ql.signin.core.util.AuthExceptionUtil;

/**
 * 把各类异常转成 CommonResult。Sa-Token 交给 AuthExceptionUtil，业务异常带 code/msg，其余记日志后给通用错误。
 *
 * @author lyq
 */
@Slf4j
public class GlobalExceptionUtil {

    public static CommonResult<String> getCommonResult(Exception e) {
        if (e instanceof SaTokenException) {
            return AuthExceptionUtil.getCommonResult(e);
        }
        if (e instanceof CommonException commonException) {
            log.error(">>> 通用业务异常：", e);
            return CommonResult.get(commonException.getCode(), commonException.getMsg(), null);
        }
        // 未知异常打印详情；local/dev 可将摘要回传前端
        log.error(">>> 服务器未知异常：", e);
        return CommonResult.error(CommonExceptionDetailUtil.unknownErrorMsg(e));
    }
}
