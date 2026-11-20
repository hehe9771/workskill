/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.annotation;

import java.lang.annotation.*;

/**
 * 自定义日志注解
 *
 * @author xuyuxiang
 **/
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CommonLog {

    /**
     * 日志的名称，例如:"修改菜单"
     */
    String value() default "未命名";
}
