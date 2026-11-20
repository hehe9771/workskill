/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.core.config;

import cn.dev33.satoken.config.SaTokenConfig;
import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.context.model.SaResponse;
import cn.dev33.satoken.filter.SaServletFilter;
import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpInterface;
import cn.dev33.satoken.stp.StpLogic;
import cn.dev33.satoken.strategy.SaAnnotationStrategy;
import cn.hutool.http.ContentType;
import cn.hutool.http.Header;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import vip.ql.auth.core.enums.SaClientTypeEnum;
import vip.ql.auth.core.util.SaJwtStpLogicFactory;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.auth.core.util.StpLoginUserHelper;
import vip.ql.auth.core.util.StpSupplierUtil;
import vip.ql.common.auth.InnerFeignAuthSupport;
import vip.ql.common.consts.AppConstant;
import vip.ql.common.exception.CommonException;
import vip.ql.common.pojo.CommonResult;
import vip.ql.signin.core.util.AuthExceptionUtil;

import java.util.List;

/**
 * Sa-Token 鉴权：签到 C 端接口校验 client token，/feign/** 校验内部调用令牌。
 *
 * @author lyq
 */
@Configuration
public class AuthConfigure implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注解鉴权拦截器，具体放行名单在 GlobalConfigure / 本类 Filter 里
        registry.addInterceptor(new SaInterceptor()).addPathPatterns("/**");
    }

    @PostConstruct
    public void requireInnerFeignTokenInProd() {
        InnerFeignAuthSupport.assertConfiguredIfProd();
    }

    @Bean
    public SaServletFilter innerFeignSaServletFilter() {
        return new SaServletFilter()
                .addInclude("/feign/**")
                .setAuth(r -> SaRouter.match("/feign/**")
                        .check(r1 -> InnerFeignAuthSupport.requireValid(
                                SaHolder.getRequest().getHeader(AppConstant.INNER_FEIGN_TOKEN_HEADER))))
                .setError(e -> {
                    SaResponse saResponse = SaHolder.getResponse();
                    saResponse.setHeader(Header.CONTENT_TYPE.getValue(), ContentType.JSON + ";charset=UTF-8");
                    if (e instanceof CommonException commonException) {
                        return CommonResult.get(commonException.getCode(), commonException.getMsg(), null);
                    }
                    return AuthExceptionUtil.getCommonResult((Exception) e);
                });
    }

    @Primary
    @Bean("stpLogic")
    public StpLogic getStpLogic(SaTokenConfig saTokenConfig) {
        // B 端（管理端）登录态
        return SaJwtStpLogicFactory.mixin(SaClientTypeEnum.B.getValue(), saTokenConfig);
    }

    @Bean("stpClientLogic")
    public StpLogic getStpClientLogic(SaTokenConfig saTokenConfig) {
        StpLogic stpLogic = SaJwtStpLogicFactory.mixin(SaClientTypeEnum.C.getValue(), saTokenConfig);
        StpClientUtil.setStpLogic(stpLogic);
        return stpLogic;
    }

    @Bean("stpSupplierLogic")
    public StpLogic getStpSupplierLogic(SaTokenConfig saTokenConfig) {
        StpLogic stpLogic = SaJwtStpLogicFactory.mixin(StpSupplierUtil.TYPE, saTokenConfig);
        StpSupplierUtil.setStpLogic(stpLogic);
        return stpLogic;
    }

    @SuppressWarnings("ALL")
    @Autowired
    public void rewriteSaStrategy() {
        SaAnnotationStrategy.instance.getAnnotation = AnnotatedElementUtils::getMergedAnnotation;
    }

    @Component
    public static class StpInterfaceImpl implements StpInterface {

        @Override
        public List<String> getPermissionList(Object loginId, String loginType) {
            return StpLoginUserHelper.getPermissionList(loginId, loginType);
        }

        @Override
        public List<String> getRoleList(Object loginId, String loginType) {
            return StpLoginUserHelper.getRoleList(loginId, loginType);
        }
    }
}
