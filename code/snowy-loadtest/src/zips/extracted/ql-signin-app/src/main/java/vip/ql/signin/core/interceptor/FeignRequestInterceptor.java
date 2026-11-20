/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.core.interceptor;

import cn.hutool.core.util.StrUtil;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import vip.ql.common.auth.InnerFeignAuthSupport;
import vip.ql.common.consts.AppConstant;
import vip.ql.common.util.CommonTraceIdUtil;

import java.util.Enumeration;
import java.util.Optional;

/**
 * 签到服务出站 Feign：转发入站请求头，并写入链路 ID 与内部调用令牌。
 *
 * @author lyq
 */
@Slf4j
@Configuration
public class FeignRequestInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate requestTemplate) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            Enumeration<String> headerNames = request.getHeaderNames();
            Optional.ofNullable(headerNames).ifPresent(headers -> {
                while (headers.hasMoreElements()) {
                    String name = headers.nextElement();
                    String value = request.getHeader(name);
                    if ("content-length".equals(name)
                            || AppConstant.INNER_FEIGN_TOKEN_HEADER.equalsIgnoreCase(name)) {
                        continue;
                    }
                    requestTemplate.header(name, value);
                }
            });
        }
        String traceId = CommonTraceIdUtil.getTraceId();
        if (StrUtil.isNotBlank(traceId)) {
            requestTemplate.header(AppConstant.TRACE_ID_STRING, traceId);
        }
        InnerFeignAuthSupport.applyHeader(requestTemplate::removeHeader,
                (k, v) -> requestTemplate.header(k, v));
    }
}
