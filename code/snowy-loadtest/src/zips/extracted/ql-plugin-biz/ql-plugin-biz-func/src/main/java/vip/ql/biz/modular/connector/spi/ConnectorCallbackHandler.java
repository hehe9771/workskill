/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.connector.spi;

/**
 * 入站回调业务处理器。声明支持的 systemCode + callbackCode，由统一入口分发。
 * 处理器需要注册在 ql-biz-app 进程内。
 */
public interface ConnectorCallbackHandler {

    boolean supports(String systemCode, String callbackCode);

    void handle(ConnectorCallbackContext context);
}
