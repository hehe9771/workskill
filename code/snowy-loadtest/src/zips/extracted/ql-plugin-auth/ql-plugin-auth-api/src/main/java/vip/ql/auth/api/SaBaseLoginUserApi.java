/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.api;

import cn.hutool.json.JSONObject;
import vip.ql.auth.core.pojo.SaBaseClientLoginUser;
import vip.ql.auth.core.pojo.SaBaseLoginUser;

import java.util.List;

/**
 * 登录用户API，由其他模块实现
 *
 * @author xuyuxiang
 */
public interface SaBaseLoginUserApi {

    /**
     * 根据id获取B端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/7/1 11:30
     **/
    SaBaseLoginUser getUserById(String id);

    /**
     * 根据id获取C端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/6/5 9:18
     **/
    SaBaseClientLoginUser getClientUserById(String id);

    /**
     * 根据账号获取B端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/8/3 15:30
     **/
    SaBaseLoginUser getUserByAccount(String account);

    /**
     * 根据账号获取C端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/7/6 16:51
     **/
    SaBaseClientLoginUser getClientUserByAccount(String account);

    /**
     * 根据手机号获取B端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/7/14 12:54
     **/
    SaBaseLoginUser getUserByPhone(String phone);

    /**
     * 根据邮箱获取B端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/8/25 16:15
     **/
    SaBaseLoginUser getUserByEmail(String email);

    /**
     * 根据手机号获取C端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/6/22 17:27
     **/
    SaBaseClientLoginUser getClientUserByPhone(String phone);

    /**
     * 根据邮箱获取C端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/8/14 11:42
     **/
    SaBaseClientLoginUser getClientUserByEmail(String email);

    /**
     * 根据用户id获取用户集合
     *
     * @author xuyuxiang
     * @date 2026/6/27 14:51
     */
    List<JSONObject> listUserByUserIdList(List<String> userIdList);

    /**
     * 根据用户id获取角色集合
     *
     * @author xuyuxiang
     * @date 2026/6/14 16:27
     */
    List<JSONObject> getRoleListByUserId(String userId);

    /**
     * 根据角色id和用户id集合获取按钮码集合
     *
     * @author xuyuxiang
     * @date 2026/6/6 15:36
     */
    List<String> getButtonCodeListListByUserAndRoleIdList(List<String> userAndRoleIdList);

    /**
     * 根据角色id和用户id集合获取移动端按钮码集合
     *
     * @author xuyuxiang
     * @date 2026/8/29 11:24
     */
    List<String> getMobileButtonCodeListListByUserIdAndRoleIdList(List<String> userAndRoleIdList);

    /**
     * 根据角色id和用户id集合获取权限集合
     *
     * @author xuyuxiang
     * @date 2026/7/8 15:45
     */
    List<JSONObject> getPermissionListByUserIdAndRoleIdList(List<String> userAndRoleIdList, String orgId);

    /**
     * 更新用户的登录时间和登录ip等信息
     *
     * @author xuyuxiang
     * @date 2026/8/18 16:30
     */
    void updateUserLoginInfo(String userId, String device);

    /**
     * 更新登录信息。渠道由登录方传入。
     * 下游若再读请求 token，浏览器里的后台 JWT 会被 C 端逻辑解析，登录直接失败。
     */
    default void updateUserLoginInfo(String userId, String device, String loginChannel) {
        updateUserLoginInfo(userId, device);
    }

    /**
     * 记录C端登录失败。未传渠道时按账号密码失败处理。
     *
     * @param userId 用户ID
     */
    default void recordClientLoginFail(String userId) {
        recordClientLoginFail(userId, "PASSWORD");
    }

    /**
     * 记录C端登录失败。
     *
     * @param userId 用户ID
     * @param loginChannel 登录渠道，如 PASSWORD、PHONE、WX_MINI、EMAIL、OTP
     */
    default void recordClientLoginFail(String userId, String loginChannel) {
    }

    /**
     * 记录C端会话事件
     *
     * @param userId 用户ID
     * @param actionType 动作类型
     */
    default void recordClientSessionEvent(String userId, String actionType) {
    }

    /**
     * 使用手机号创建B端用户
     *
     * @author xuyuxiang
     * @date 2026/7/8 17:24
     **/
    SaBaseLoginUser createUserWithPhone(String phone);

    /**
     * 使用手机号创建C端用户
     *
     * @author xuyuxiang
     * @date 2026/7/31 12:18
     **/
    SaBaseClientLoginUser createClientUserWithPhone(String phone);

    /**
     * 微信 unionid 建号。不写手机号，也不发注册成功短信。
     * 账号已存在时返回原用户。B 端实现不支持。
     */
    default SaBaseClientLoginUser createClientUserForWx(String unionId) {
        throw new UnsupportedOperationException("当前登录用户接口不支持微信建号");
    }

    /**
     * 把微信授权的昵称和头像写到 C 端用户。B 端实现忽略。
     */
    default void applyClientWxProfile(String userId, String nickname, String avatar) {
        applyClientWxProfile(userId, nickname, avatar, null);
    }

    /**
     * 写入微信头像、昵称。phone 只在用户还没有手机号时补上，已有手机号不覆盖。
     */
    default void applyClientWxProfile(String userId, String nickname, String avatar, String phone) {
    }

    /**
     * 使用邮箱创建B端用户
     *
     * @author xuyuxiang
     * @date 2026/7/1 9:21
     **/
    SaBaseLoginUser createUserWithEmail(String email);

    /**
     * 使用邮箱创建C端用户
     *
     * @author xuyuxiang
     * @date 2026/8/3 13:06
     **/
    SaBaseClientLoginUser createClientUserWithEmail(String email);

    /**
     * 执行注册
     *
     * @author xuyuxiang
     * @date 2026/8/9 13:36
     **/
    void doRegister(String account, String password);

    /**
     * 执行注册（可带推荐人；B 端可忽略 parentUserId）
     *
     * @param account 账号
     * @param password 密码明文
     * @param parentUserId 推荐人用户ID，可空
     */
    default void doRegister(String account, String password, String parentUserId) {
        doRegister(account, password);
    }

    /**
     * 已注销的 C 端用户用手机号或微信再次验证通过后，恢复原账号。B 端实现可空操作。
     */
    default void restoreCancelledClientUser(String userId) {
    }

    /**
     * 刷新用户数据范围预计算表
     *
     * @param userId 用户ID
     * @param dataScopeList 用户的数据范围集合（per-API维度）
     * @author yubaoshan
     * @date 2026/7/10 9:27
     */
    void refreshUserDataScope(String userId, List<SaBaseLoginUser.DataScope> dataScopeList);

    /**
     * 刷新在线用户的权限缓存（Session），权限变更后调用，确保实时生效。
     * 如果用户不在线则跳过。
     *
     * @param userId 用户ID
     * @author xuyuxiang
     * @date 2026/6/16 9:30
     */
    void refreshOnlineUserPermission(String userId);
}
