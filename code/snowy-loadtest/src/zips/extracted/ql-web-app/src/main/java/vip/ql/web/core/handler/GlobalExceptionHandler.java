/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.web.core.handler;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 全局异常处理器。Controller 内抛出的异常统一转成 CommonResult，HTTP 状态固定 500，
 * 业务码写在响应体里。过滤器里的鉴权异常进不了这里，由 SaServletFilter.setError 处理。
 *
 * @author xuyuxiang
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 按异常类型组装 CommonResult（校验失败、Sa-Token、MyBatis、Feign 等）
     *
     * @author xuyuxiang
     * @date 2026/6/6 10:15
     **/
    @ResponseBody
    @ExceptionHandler
    public ResponseEntity<Object> handleException(Exception e) {
        // 具体分类交给 GlobalExceptionUtil，这里只负责包一层 500
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(GlobalExceptionUtil.getCommonResult(e));
    }
}
