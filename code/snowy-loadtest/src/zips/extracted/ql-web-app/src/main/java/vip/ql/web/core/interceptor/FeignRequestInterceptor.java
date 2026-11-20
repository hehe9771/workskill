/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.web.core.interceptor;

import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import vip.ql.common.auth.InnerFeignAuthSupport;
import vip.ql.common.consts.AppConstant;
import vip.ql.common.util.CommonTraceIdUtil;
import vip.ql.dbs.api.DbsApi;
import vip.ql.ten.api.TenApi;

import java.util.Enumeration;
import java.util.Optional;

/**
 * Feign 出站拦截器：把当前请求头、租户、链路 ID、内部调用令牌带到下游，
 * 避免微服务之间丢登录态和租户上下文。
 *
 * @author dongxiayu
 */
@Slf4j
@Configuration
public class FeignRequestInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate requestTemplate) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            // 有 HTTP 请求上下文时，原样转发请求头
            HttpServletRequest request = attributes.getRequest();
            Enumeration<String> headerNames = request.getHeaderNames();
            Optional.ofNullable(headerNames).ifPresent(headers -> {
                while (headers.hasMoreElements()) {
                    String name = headers.nextElement();
                    String value = request.getHeader(name);

                    // 跳过 content-length，内部令牌由下方统一覆盖写入
                    if (name.equals("content-length")
                            || AppConstant.INNER_FEIGN_TOKEN_HEADER.equalsIgnoreCase(name)){
                        continue;
                    }

                    requestTemplate.header(name, value);
                    log.info(">>> feign header set key:{}, value:{}", name, value);
                }
            });
        }else{
            // 定时任务、MQ 等无请求上下文时，手动带上租户和数据源
            String dbsName = SpringUtil.getBean(DbsApi.class).getCurrentDataSourceName();
            String currentTenCode = SpringUtil.getBean(TenApi.class).getCurrentTenCode();
            requestTemplate.header("TenCode",currentTenCode);
            SpringUtil.getBean(DbsApi.class).changeDataSource(dbsName);
            log.info(">>> feign header set key:{}, value:{}", "tenCode", currentTenCode);
        }

        // 透传链路追踪 ID，方便跨服务查日志
        String traceId = CommonTraceIdUtil.getTraceId();
        if(StrUtil.isNotBlank(traceId)){
            requestTemplate.header(AppConstant.TRACE_ID_STRING, traceId);
            log.info(">>> feign header traceId set key:{}, value:{}", AppConstant.TRACE_ID_STRING, traceId);
        }
        // 写入内部 Feign 令牌，下游用它校验是否为本系统调用
        InnerFeignAuthSupport.applyHeader(requestTemplate::removeHeader,
                (k, v) -> requestTemplate.header(k, v));
    }
}
