/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.web.core.handler;

import cn.dev33.satoken.exception.SaTokenException;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpStatus;
import cn.hutool.json.JSONUtil;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.exceptions.PersistenceException;
import org.mybatis.spring.MyBatisSystemException;
import org.springframework.http.HttpMethod;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import vip.ql.auth.core.util.AuthExceptionUtil;
import vip.ql.common.exception.CommonException;
import vip.ql.common.pojo.CommonResult;
import vip.ql.common.util.CommonExceptionDetailUtil;
import vip.ql.common.util.CommonServletUtil;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.List;
import java.util.Set;

/**
 * 全局异常处理工具类，把各类异常转成前端熟悉的 CommonResult。
 * ControllerAdvice 和 Sa-Token 过滤器共用这一套分类逻辑。
 *
 * @author xuyuxiang
 */
@Slf4j
public class GlobalExceptionUtil {

    /**
     * 根据错误类型获取对应的CommonResult
     *
     * @author xuyuxiang
     * @date 2026/8/2 15:15
     **/
    public static CommonResult<String> getCommonResult(Exception e) {
        CommonResult<String> commonResult;
        if (e instanceof HttpRequestMethodNotSupportedException) {

            // 如果是请求方法异常 405
            String method = CommonServletUtil.getRequest().getMethod();
            if (HttpMethod.GET.toString().equals(method)) {
                commonResult = CommonResult.get(HttpStatus.HTTP_BAD_METHOD, "请求方法应为POST", null);
            } else if(HttpMethod.POST.toString().equals(method)) {
                commonResult = CommonResult.get(HttpStatus.HTTP_BAD_METHOD, "请求方法应为GET", null);
            } else {
                commonResult = CommonResult.get(HttpStatus.HTTP_BAD_METHOD, "请求方法仅支持GET或POST", null);
            }
        } else if (e instanceof HttpMessageNotReadableException) {
            log.error(">>> 参数传递格式异常：", e);
            // 如果是参数传递格式不支持异常 415
            if (e.getMessage().contains("JSON parse error")) {
                //JSON格式转换错误特殊提示
                commonResult = CommonResult.get(HttpStatus.HTTP_UNSUPPORTED_TYPE, "参数格式错误", null);
            } else {
                commonResult = CommonResult.get(HttpStatus.HTTP_UNSUPPORTED_TYPE, "请使用JSON方式传参", null);
            }
        } else if (e instanceof HttpMediaTypeNotSupportedException) {
            log.error(">>> 参数传递格式异常：", e);
            // 如果是JSON参数格式错误异常 415
            commonResult = CommonResult.get(HttpStatus.HTTP_UNSUPPORTED_TYPE, "参数格式错误", null);
        } else if (e instanceof MethodArgumentNotValidException methodArgumentNotValidException) {

            // 如果是参数校验异常（MethodArgumentNotValidException） 415
            commonResult = CommonResult.get(HttpStatus.HTTP_UNSUPPORTED_TYPE, getArgNotValidMessage(methodArgumentNotValidException.getBindingResult()), null);
        } else if (e instanceof BindException bindException) {

            // 如果是参数校验异常（BindException） 415
            commonResult = CommonResult.get(HttpStatus.HTTP_UNSUPPORTED_TYPE, getArgNotValidMessage(bindException.getBindingResult()), null);
        } else if (e instanceof ConstraintViolationException constraintViolationException) {

            // 如果是参数校验异常（ConstraintViolationException） 415
            commonResult = CommonResult.get(HttpStatus.HTTP_UNSUPPORTED_TYPE, getArgNotValidMessage(constraintViolationException.getConstraintViolations()), null);
        } else if (e instanceof MissingServletRequestParameterException missingServletRequestParameterException) {

            // 如果是参数校验异常（MissingServletRequestParameterException） 415
            commonResult = CommonResult.get(HttpStatus.HTTP_UNSUPPORTED_TYPE, "缺少必填参数：" + missingServletRequestParameterException.getParameterName(), null);
        }
        else if (e instanceof MultipartException) {
            log.error(">>> 文件上传参数异常：", e);
            //文件上传错误特殊提示
            commonResult = CommonResult.error("请使用multipart/form-data方式上传文件");
        } else if (e instanceof MissingServletRequestPartException) {
            log.error(">>> 文件上传参数异常：", e);
            //文件上传错误特殊提示
            commonResult = CommonResult.error("请选择要上传的文件并检查文件参数名称是否正确");
        } else if (e instanceof SaTokenException) {

            // 如果是SaToken相关异常，则由AuthExceptionUtil处理
            return AuthExceptionUtil.getCommonResult(e);
        } else if(e instanceof MyBatisSystemException) {

            // 如果是MyBatisSystemException
            Throwable cause = e.getCause();
            if (cause instanceof PersistenceException) {
                Throwable secondCause = cause.getCause();
                if (secondCause instanceof CommonException commonException) {
                    commonResult = CommonResult.get(commonException.getCode(), commonException.getMsg(), null);
                } else {
                    log.error(">>> 数据操作异常：", e);
                    commonResult = CommonResult.error(CommonExceptionDetailUtil.dataErrorMsg(e));
                }
            }else {
                log.error(">>> 数据操作异常：", e);
                commonResult = CommonResult.error(CommonExceptionDetailUtil.dataErrorMsg(e));
            }
        } else if (e instanceof CommonException commonException) {

            // 通用业务异常，直接返回给前端
            log.error(">>> 通用业务异常：", e);
            commonResult = CommonResult.get(commonException.getCode(), commonException.getMsg(), null);
        } else if (e instanceof FeignException feignException) {

            // Feign异常，原文只记日志；提示带上目标服务名，并优先回显下游业务原因
            log.error(">>> Feign异常：", e);
            String target = feignException.hasRequest()
                    ? StrUtil.subBefore(StrUtil.subAfter(feignException.request().url(), "//", false), "/", false)
                    : "下游服务";
            String body = feignException.contentUTF8();
            String reason = JSONUtil.isTypeJSONObject(body)
                    ? StrUtil.blankToDefault(JSONUtil.parseObj(body).getStr("msg"), "服务调用失败，请稍后重试")
                    : "服务调用失败，请稍后重试";
            commonResult = CommonResult.error("调用服务[" + target + "]失败：" + reason);
        } else {
            // 未知异常打印详情；local/dev 将异常摘要回传前端便于联调
            log.error(">>> 服务器未知异常，请求地址：{}，具体信息：{}", CommonServletUtil.getRequest().getRequestURL(), e);
            commonResult = CommonResult.error(CommonExceptionDetailUtil.unknownErrorMsg(e));
        }
        return commonResult;
    }

    /**
     * 获取请求参数不正确的提示信息，多个信息，拼接成用逗号分隔的形式
     *
     * @author xuyuxiang
     * @date 2026/8/27 15:45
     **/
    public static String getArgNotValidMessage(Set<ConstraintViolation<?>> constraintViolationSet) {
        if (ObjectUtil.isEmpty(constraintViolationSet)) {
            return "";
        }
        StringBuilder stringBuilder = StrUtil.builder();

        // 多个错误用逗号分隔
        for (ConstraintViolation<?> constraintViolation : constraintViolationSet) {
            stringBuilder.append(StrUtil.COMMA).append(constraintViolation.getMessage());
        }

        // 最终把首部的逗号去掉
        return StrUtil.removePrefix(stringBuilder.toString(), StrUtil.COMMA);
    }

    /**
     * 获取请求参数不正确的提示信息，多个信息，拼接成用逗号分隔的形式
     *
     * @author xuyuxiang
     * @date 2026/8/14 11:06
     **/
    public static String getArgNotValidMessage(BindingResult bindingResult) {
        if (ObjectUtil.isNull(bindingResult)) {
            return "";
        }
        StringBuilder stringBuilder = StrUtil.builder();

        // 多个错误用逗号分隔
        List<ObjectError> allErrorInfos = bindingResult.getAllErrors();
        for (ObjectError error : allErrorInfos) {
            stringBuilder.append(StrUtil.COMMA).append(error.getDefaultMessage());
        }

        // 最终把首部的逗号去掉
        return StrUtil.removePrefix(stringBuilder.toString(), StrUtil.COMMA);
    }
}
