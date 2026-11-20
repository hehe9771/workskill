/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.modular.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.multipart.MultipartFile;
import vip.ql.auth.core.pojo.ClientLoginUser;
import vip.ql.client.modular.user.entity.ClientUser;
import vip.ql.client.modular.user.entity.ClientUserExt;
import vip.ql.client.modular.user.param.*;
import vip.ql.client.modular.user.result.ClientUserPicValidCodeResult;

import java.util.List;

/**
 * 用户Service接口
 *
 * @author xuyuxiang
 **/
public interface ClientUserService extends IService<ClientUser> {

    /**
     * 根据id获取用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/8/15 13:36
     */
    ClientLoginUser getUserById(String id);

    /**
     * 根据账户获取用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/8/29 9:06
     */
    ClientLoginUser getUserByAccount(String account);

    /**
     * 根据手机号获取用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/6/30 18:45
     */
    ClientLoginUser getUserByPhone(String phone);

    /**
     * 根据邮箱获取用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/8/12 13:06
     */
    ClientLoginUser getUserByEmail(String email);

    /**
     * 获取用户分页
     *
     * @author xuyuxiang
     * @date 2026/8/21 10:54
     */
    Page<ClientUser> page(ClientUserPageParam clientUserPageParam);

    /**
     * 添加用户
     *
     * @author xuyuxiang
     * @date 2026/8/3 9:24
     */
    ClientUser add(ClientUserAddParam clientUserAddParam, String sourceFromType);

    /**
     * 编辑用户
     *
     * @author xuyuxiang
     * @date 2026/7/13 14:15
     */
    void edit(ClientUserEditParam clientUserEditParam);

    /**
     * 删除用户
     *
     * @author xuyuxiang
     * @date 2026/8/19 14:21
     */
    void delete(List<ClientUserIdParam> clientUserIdParamList);

    /**
     * 获取用户详情
     *
     * @author xuyuxiang
     * @date 2026/8/15 11:21
     */
    ClientUser detail(ClientUserIdParam clientUserIdParam);

    /**
     * 禁用用户
     *
     * @author yubaoshan
     * @date 2026/7/15 16:00
     */
    void disableUser(ClientUserIdParam clientUserIdParam);

    /**
     * 启用用户
     *
     * @author yubaoshan
     * @date 2026/7/1 9:12
     */
    void enableUser(ClientUserIdParam clientUserIdParam);

    /**
     * 获取用户详情
     *
     * @author xuyuxiang
     * @date 2026/8/11 18:24
     */
    ClientUser queryEntity(Long id);

    /**
     * 获取图片验证码
     *
     * @author xuyuxiang
     * @date 2026/8/11 13:45
     **/
    ClientUserPicValidCodeResult getPicCaptcha();

    /**
     * 找回密码获取手机验证码
     *
     * @author xuyuxiang
     * @date 2026/6/5 10:18
     **/
    String findPasswordGetPhoneValidCode(ClientUserGetPhoneValidCodeParam clientUserGetPhoneValidCodeParam);

    /**
     * 找回密码获取邮箱验证码
     *
     * @author xuyuxiang
     * @date 2026/6/11 12:15
     **/
    String findPasswordGetEmailValidCode(ClientUserGetEmailValidCodeParam clientUserGetEmailValidCodeParam);

    /**
     * 通过手机号找回用户密码
     *
     * @author xuyuxiang
     * @date 2026/6/14 16:45
     **/
    void findPasswordByPhone(ClientUserFindPwdByPhoneParam clientUserFindPwdByPhoneParam);

    /**
     * 通过邮箱找回用户密码
     *
     * @author xuyuxiang
     * @date 2026/8/9 14:54
     **/
    void findPasswordByEmail(ClientUserFindPwdByEmailParam clientUserFindPwdByEmailParam);

    /**
     * 修改密码获取手机验证码
     *
     * @author xuyuxiang
     * @date 2026/8/12 12:00
     **/
    String updatePasswordGetPhoneValidCode(ClientUserGetPhoneValidCodeParam clientUserGetPhoneValidCodeParam);

    /**
     * 修改密码获取邮箱验证码
     *
     * @author xuyuxiang
     * @date 2026/7/10 18:36
     **/
    String updatePasswordGetEmailValidCode(ClientUserGetEmailValidCodeParam clientUserGetEmailValidCodeParam);

    /**
     * 通过验证旧密码修改用户密码
     *
     * @author xuyuxiang
     * @date 2026/6/20 14:18
     **/
    void updatePasswordByOld(ClientUserUpdatePwdByOldParam clientUserUpdatePwdByOldParam);

    /**
     * 通过验证手机号修改用户密码
     *
     * @author xuyuxiang
     * @date 2026/7/10 14:15
     **/
    void updatePasswordByPhone(ClientUserUpdatePwdByPhoneParam clientUserUpdatePwdByPhoneParam);

    /**
     * 通过验证邮箱修改用户密码
     *
     * @author xuyuxiang
     * @date 2026/6/18 16:45
     **/
    void updatePasswordByEmail(ClientUserUpdatePwdByEmailParam clientUserUpdatePwdByEmailParam);

    /**
     * 绑定手机号获取手机验证码
     *
     * @author xuyuxiang
     * @date 2026/7/28 10:36
     **/
    String bindPhoneGetPhoneValidCode(String phone);

    /**
     * 修改绑定手机号获取手机验证码
     *
     * @author xuyuxiang
     * @date 2026/8/23 17:54
     **/
    String updateBindPhoneGetPhoneValidCode(String phone);

    /**
     * 绑定手机号
     *
     * @author xuyuxiang
     * @date 2026/6/29 9:15
     **/
    void bindPhone(ClientUserBindPhoneParam clientUserBindPhoneParam);

    /**
     * 绑定邮箱获取邮箱验证码
     *
     * @author xuyuxiang
     * @date 2026/7/17 9:48
     **/
    String bindEmailGetEmailValidCode(ClientUserGetEmailValidCodeParam clientUserGetEmailValidCodeParam);

    /**
     * 修改绑定邮箱获取邮箱验证码
     *
     * @author xuyuxiang
     * @date 2026/8/26 16:21
     **/
    String updateBindEmailGetEmailValidCode(ClientUserGetEmailValidCodeParam clientUserGetEmailValidCodeParam);

    /**
     * 绑定邮箱
     *
     * @author xuyuxiang
     * @date 2026/8/18 16:54
     **/
    void bindEmail(ClientUserBindEmailParam clientUserBindEmailParam);

    /**
     * 修改用户头像返回base64
     *
     * @author xuyuxiang
     * @date 2026/7/14 10:00
     **/
    String updateAvatar(MultipartFile file);

    /**
     * 修改用户签名图片返回base64
     *
     * @author xuyuxiang yubaoshan
     * @date 2026/6/11 15:21
     **/
    void updateSignature(ClientUserSignatureParam clientUserSignatureParam);

    /**
     * 更新用户的登录时间和登录ip等信息
     *
     * @author xuyuxiang
     * @date 2026/7/21 14:45
     */
    void updateUserLoginInfo(Long userId, String device);

    /**
     * 更新登录信息。loginChannel 有值时不再读取请求 token。
     */
    void updateUserLoginInfo(Long userId, String device, String loginChannel);

    /**
     * 记录C端登录失败，渠道按账号密码。
     */
    void recordClientLoginFail(Long userId);

    /**
     * 记录C端登录失败。
     *
     * @param loginChannel 登录渠道，如 PASSWORD、PHONE、WX_MINI、EMAIL、OTP
     */
    void recordClientLoginFail(Long userId, String loginChannel);

    /**
     * 记录C端会话事件
     */
    void recordClientSessionEvent(Long userId, String actionType);

    /**
     * 编辑个人信息
     *
     * @author xuyuxiang
     * @date 2026/8/9 9:21
     */
    void updateUserInfo(ClientUserUpdateInfoParam clientUserUpdateInfoParam);

    /**
     * 检测用户名（账号）是否可用：与当前登录用户账号相同视为可用，被其他用户占用则不可用
     *
     * @author xuyuxiang
     * @date 2026/10/31 14:30
     */
    Boolean checkAccountUsable(String account);

    /**
     * 根据id获取头像
     *
     * @author xuyuxiang
     * @date 2026/8/21 17:51
     **/
    String getAvatarById(ClientUserIdParam clientUserIdParam);

    /**
     * 根据手机号创建用户
     *
     * @author xuyuxiang
     * @date 2026/6/21 11:27
     **/
    ClientUser createUserWithPhone(String phone);

    /**
     * 微信 unionid 建号。不写手机号，不发注册成功短信。账号已在时返回原用户。
     */
    ClientUser createUserForWx(String unionId);

    /**
     * 写入微信授权的昵称和头像。昵称同时作为姓名。phone 只在还没有手机号时补上。
     */
    void applyWxProfile(Long userId, String nickname, String avatar, String phone);

    /**
     * 根据邮箱创建用户
     *
     * @author xuyuxiang
     * @date 2026/7/12 18:24
     **/
    ClientUser createUserWithEmail(String email);

    /**
     * 根据账号密码创建用户
     *
     * @author xuyuxiang
     * @date 2026/6/3 9:30
     **/
    ClientUser createUserWithAccount(String account, String password);

    /**
     * 判断当前用户密码是否过期
     *
     * @author xuyuxiang
     * @date 2026/7/21 10:00
     **/
    Boolean isUserPasswordExpired();

    /**
     * 判断当前用户是否需要绑定手机号
     *
     * @author xuyuxiang
     * @date 2026/8/20 13:30
     **/
    Boolean isUserNeedBindPhone();

    /**
     * 判断当前用户是否已设置过登录密码：true 已设置（走修改流程），false 未设置（走首次设置流程）
     *
     * @author xuyuxiang
     * @date 2026/10/31 16:30
     **/
    Boolean isUserPasswordSet();

    /**
     * 判断当前用户是否需要绑定邮箱
     *
     * @author xuyuxiang
     * @date 2026/6/21 12:45
     **/
    Boolean isUserNeedBindEmail();

    /**
     * 通知用户密码即将到期
     *
     * @author xuyuxiang
     * @date 2026/8/28 14:18
     **/
    void noticeUserPasswordAboutToExpired();

    /**
     * 执行注册
     *
     * @author xuyuxiang
     * @date 2026/6/24 15:24
     **/
    void doRegister(String account, String password);

    /**
     * 执行注册（可带推荐人）
     *
     * @param account 账号
     * @param password 密码明文
     * @param parentUserId 推荐人用户ID，可空
     */
    void doRegister(String account, String password, Long parentUserId);

    /** 用户自行注销：只改状态，不删账号。 */
    void cancelAccount(String phone, String validCode, String validCodeReqNo);

    /** 给已登录用户发注销验证码。 */
    String cancelGetPhoneValidCode(String phone);

    /** 已注销账号恢复为正常，不新建用户。不是注销状态则不做任何事。 */
    void restoreCancelledAccount(Long userId);

    /**
     * 获取用户扩展信息，没有则创建
     *
     * @author xuyuxiang
     * @date 2026/6/16 12:42
     **/
    ClientUserExt getOrCreateClientUserExt(Long userId);
}
