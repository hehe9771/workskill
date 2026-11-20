/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.userdraw.service;

import java.time.LocalDateTime;

/**
 * 按用户设定时钟自动抽完当日三区剩余次数。
 */
public interface SignInAutoDrawService {

    void runDue(LocalDateTime now);
}
