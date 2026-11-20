/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.api;

/**
 * 给指定 C 端用户发一条可跳转的商城站内信。
 */
public interface MallMessageNotifyApi {

    /**
     * @param userId  接收用户
     * @param title   标题
     * @param summary 摘要
     * @param jumpUrl 站内页面，以 /pages/ 开头
     */
    void sendToUser(Long userId, String title, String summary, String jumpUrl);
}
