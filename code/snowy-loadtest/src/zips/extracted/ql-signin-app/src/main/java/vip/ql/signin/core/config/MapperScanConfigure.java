/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.core.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis Mapper 扫描（含 signin-api 中的 MemberFirstOrderSignMapper）。
 *
 * @author lyq
 */
@Configuration
@MapperScan(basePackages = {"vip.ql.**.mapper"})
public class MapperScanConfigure {
}
