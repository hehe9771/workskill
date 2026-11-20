/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.modular.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vip.ql.client.modular.user.param.*;
import vip.ql.client.modular.user.result.ClientUserPicValidCodeResult;
import vip.ql.client.modular.user.service.ClientUserService;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

/**
 * C端用户个人控制器
 *
 * @author xuyuxiang
 **/
@Tag(name = "C端用户个人控制器")
@RestController
@Validated
public class ClientUserCenterController {

    @Resource
    private ClientUserService clientUserService;

    /**
     * 获取图片验证码
     *
     * @author xuyuxiang
     * @date 2026/6/3 16:18
     **/
    @Operation(summary = "获取图片验证码")
    @GetMapping("/client/userCenter/getPicCaptcha")
    public CommonResult<ClientUserPicValidCodeResult> getPicCaptcha() {
        return CommonResult.data(clientUserService.getPicCaptcha());
    }

    /**
     * 找回密码获取手机验证码
     *
     * @author xuyuxiang
     * @date 2026/7/29 18:36
     **/
    @Operation(summary = "找回密码获取手机验证码")
    @GetMapping("/client/userCenter/findPasswordGetPhoneValidCode")
    public CommonResult<String> findPasswordGetPhoneValidCode(@Valid ClientUserGetPhoneValidCodeParam clientUserGetPhoneValidCodeParam) {
        return CommonResult.data(clientUserService.findPasswordGetPhoneValidCode(clientUserGetPhoneValidCodeParam));
    }

    /**
     * 找回密码获取邮箱验证码
     *
     * @author xuyuxiang
     * @date 2026/6/14 14:48
     **/
    @Operation(summary = "找回密码获取邮箱验证码")
    @GetMapping("/client/userCenter/findPasswordGetEmailValidCode")
    public CommonResult<String> findPasswordGetEmailValidCode(@Valid ClientUserGetEmailValidCodeParam clientUserGetEmailValidCodeParam) {
        return CommonResult.data(clientUserService.findPasswordGetEmailValidCode(clientUserGetEmailValidCodeParam));
    }

    /**
     * 通过手机号找回用户密码
     *
     * @author xuyuxiang
     * @date 2026/6/11 15:45
     **/
    @Operation(summary = "通过手机号找回用户密码")
    @CommonLog("通过手机号找回用户密码")
    @PostMapping("/client/userCenter/findPasswordByPhone")
    public CommonResult<String> findPasswordByPhone(@RequestBody @Valid ClientUserFindPwdByPhoneParam clientUserFindPwdByPhoneParam) {
        clientUserService.findPasswordByPhone(clientUserFindPwdByPhoneParam);
        return CommonResult.ok();
    }

    /**
     * 通过邮箱找回用户密码
     *
     * @author xuyuxiang
     * @date 2026/6/16 11:30
     **/
    @Operation(summary = "通过邮箱找回用户密码")
    @CommonLog("通过邮箱找回用户密码")
    @PostMapping("/client/userCenter/findPasswordByEmail")
    public CommonResult<String> findPasswordByEmail(@RequestBody @Valid ClientUserFindPwdByEmailParam clientUserFindPwdByEmailParam) {
        clientUserService.findPasswordByEmail(clientUserFindPwdByEmailParam);
        return CommonResult.ok();
    }

    /**
     * 修改密码获取手机验证码
     *
     * @author xuyuxiang
     * @date 2026/7/13 13:54
     **/
    @Operation(summary = "修改密码获取手机验证码")
    @GetMapping("/client/userCenter/updatePasswordGetPhoneValidCode")
    public CommonResult<String> updatePasswordGetPhoneValidCode(@Valid ClientUserGetPhoneValidCodeParam clientUserGetPhoneValidCodeParam) {
        return CommonResult.data(clientUserService.updatePasswordGetPhoneValidCode(clientUserGetPhoneValidCodeParam));
    }

    /**
     * 修改密码获取邮箱验证码
     *
     * @author xuyuxiang
     * @date 2026/7/26 15:42
     **/
    @Operation(summary = "修改密码获取邮箱验证码")
    @GetMapping("/client/userCenter/updatePasswordGetEmailValidCode")
    public CommonResult<String> updatePasswordGetEmailValidCode(@Valid ClientUserGetEmailValidCodeParam clientUserGetEmailValidCodeParam) {
        return CommonResult.data(clientUserService.updatePasswordGetEmailValidCode(clientUserGetEmailValidCodeParam));
    }

    /**
     * 通过验证旧密码修改用户密码
     *
     * @author xuyuxiang
     * @date 2026/7/17 15:06
     **/
    @Operation(summary = "通过验证旧密码修改用户密码")
    @CommonLog("通过验证旧密码修改用户密码")
    @PostMapping("/client/userCenter/updatePasswordByOld")
    public CommonResult<String> updatePasswordByOld(@RequestBody @Valid ClientUserUpdatePwdByOldParam clientUserUpdatePwdByOldParam) {
        clientUserService.updatePasswordByOld(clientUserUpdatePwdByOldParam);
        return CommonResult.ok();
    }

    /**
     * 通过验证手机号修改用户密码
     *
     * @author xuyuxiang
     * @date 2026/7/26 10:00
     **/
    @Operation(summary = "通过验证手机号修改用户密码")
    @CommonLog("通过验证手机号修改用户密码")
    @PostMapping("/client/userCenter/updatePasswordByPhone")
    public CommonResult<String> updatePasswordByPhone(@RequestBody @Valid ClientUserUpdatePwdByPhoneParam clientUserUpdatePwdByPhoneParam) {
        clientUserService.updatePasswordByPhone(clientUserUpdatePwdByPhoneParam);
        return CommonResult.ok();
    }

    /**
     * 通过验证邮箱修改用户密码
     *
     * @author xuyuxiang
     * @date 2026/7/7 15:21
     **/
    @Operation(summary = "通过验证邮箱修改用户密码")
    @CommonLog("通过验证邮箱修改用户密码")
    @PostMapping("/client/userCenter/updatePasswordByEmail")
    public CommonResult<String> updatePasswordByEmail(@RequestBody @Valid ClientUserUpdatePwdByEmailParam clientUserUpdatePwdByEmailParam) {
        clientUserService.updatePasswordByEmail(clientUserUpdatePwdByEmailParam);
        return CommonResult.ok();
    }

    /**
     * 绑定手机号获取手机验证码
     *
     * @author xuyuxiang
     * @date 2026/8/4 9:27
     **/
    @Operation(summary = "绑定手机号获取手机验证码")
    @GetMapping("/client/userCenter/bindPhoneGetPhoneValidCode")
    public CommonResult<String> bindPhoneGetPhoneValidCode(@RequestParam @NotBlank(message = "phone不能为空") String phone) {
        return CommonResult.data(clientUserService.bindPhoneGetPhoneValidCode(phone));
    }

    /**
     * 修改绑定手机号获取手机验证码
     *
     * @author xuyuxiang
     * @date 2026/8/10 15:42
     **/
    @Operation(summary = "修改绑定手机号获取手机验证码")
    @GetMapping("/client/userCenter/updateBindPhoneGetPhoneValidCode")
    public CommonResult<String> updateBindPhoneGetPhoneValidCode(@RequestParam @NotBlank(message = "phone不能为空") String phone) {
        return CommonResult.data(clientUserService.updateBindPhoneGetPhoneValidCode(phone));
    }

    /**
     * 绑定手机号
     *
     * @author xuyuxiang
     * @date 2026/6/4 9:54
     **/
    @Operation(summary = "绑定手机号")
    @CommonLog("绑定手机号")
    @PostMapping("/client/userCenter/bindPhone")
    public CommonResult<String> bindPhone(@RequestBody @Valid ClientUserBindPhoneParam clientUserBindPhoneParam) {
        clientUserService.bindPhone(clientUserBindPhoneParam);
        return CommonResult.ok();
    }

    /**
     * 绑定邮箱获取邮箱验证码
     *
     * @author xuyuxiang
     * @date 2026/6/14 9:18
     **/
    @Operation(summary = "绑定邮箱获取邮箱验证码")
    @GetMapping("/client/userCenter/bindEmailGetEmailValidCode")
    public CommonResult<String> bindEmailGetEmailValidCode(@Valid ClientUserGetEmailValidCodeParam clientUserGetEmailValidCodeParam) {
        return CommonResult.data(clientUserService.bindEmailGetEmailValidCode(clientUserGetEmailValidCodeParam));
    }

    /**
     * 修改绑定邮箱获取邮箱验证码
     *
     * @author xuyuxiang
     * @date 2026/8/10 16:18
     **/
    @Operation(summary = "修改绑定邮箱获取邮箱验证码")
    @GetMapping("/client/userCenter/updateBindEmailGetEmailValidCode")
    public CommonResult<String> updateBindEmailGetEmailValidCode(@Valid ClientUserGetEmailValidCodeParam clientUserGetEmailValidCodeParam) {
        return CommonResult.data(clientUserService.updateBindEmailGetEmailValidCode(clientUserGetEmailValidCodeParam));
    }

    /**
     * 绑定邮箱
     *
     * @author xuyuxiang
     * @date 2026/6/5 15:36
     **/
    @Operation(summary = "绑定邮箱")
    @CommonLog("绑定邮箱")
    @PostMapping("/client/userCenter/bindEmail")
    public CommonResult<String> bindEmail(@RequestBody @Valid ClientUserBindEmailParam clientUserBindEmailParam) {
        clientUserService.bindEmail(clientUserBindEmailParam);
        return CommonResult.ok();
    }

    /**
     * 修改用户头像
     *
     * @author xuyuxiang
     * @date 2026/6/27 12:06
     **/
    @Operation(summary = "修改用户头像")
    @CommonLog("修改用户头像")
    @PostMapping("/client/userCenter/updateAvatar")
    public CommonResult<String> updateAvatar(@RequestPart("file") MultipartFile file) {
        return CommonResult.data(clientUserService.updateAvatar(file));
    }

    /**
     * 修改用户签名图片
     *
     * @author xuyuxiang
     * @date 2026/6/21 10:27
     **/
    @Operation(summary = "修改用户签名图片")
    @CommonLog("修改用户签名图片")
    @PostMapping("/client/userCenter/updateSignature")
    public CommonResult<String> updateSignature(@RequestBody @Valid ClientUserSignatureParam clientUserSignatureParam) {
        clientUserService.updateSignature(clientUserSignatureParam);
        return CommonResult.ok();
    }

    /**
     * 编辑个人信息
     *
     * @author xuyuxiang
     * @date 2026/7/11 13:24
     */
    @Operation(summary = "编辑个人信息")
    @CommonLog("编辑个人信息")
    @PostMapping("/client/userCenter/updateUserInfo")
    public CommonResult<String> updateUserInfo(@RequestBody @Valid ClientUserUpdateInfoParam clientUserUpdateInfoParam) {
        clientUserService.updateUserInfo(clientUserUpdateInfoParam);
        return CommonResult.ok();
    }

    /**
     * 检测用户名（账号）是否可用
     *
     * @author xuyuxiang
     * @date 2026/10/31 14:30
     */
    @Operation(summary = "检测用户名（账号）是否可用")
    @GetMapping("/client/userCenter/checkAccount")
    public CommonResult<Boolean> checkAccount(@RequestParam @NotBlank(message = "account不能为空") String account) {
        return CommonResult.data(clientUserService.checkAccountUsable(account));
    }

    /**
     * 判断当前用户是否已设置过登录密码
     *
     * @author xuyuxiang
     * @date 2026/10/31 16:30
     */
    @Operation(summary = "判断当前用户是否已设置过登录密码")
    @GetMapping("/client/userCenter/isUserPasswordSet")
    public CommonResult<Boolean> isUserPasswordSet() {
        return CommonResult.data(clientUserService.isUserPasswordSet());
    }

    /**
     * 根据id获取头像
     *
     * @author xuyuxiang
     * @date 2026/6/17 18:42
     */
    @Operation(summary = "根据id获取头像")
    @GetMapping("/client/userCenter/getAvatarById")
    public CommonResult<String> getAvatarById(@Valid ClientUserIdParam clientUserIdParam) {
        return CommonResult.data(clientUserService.getAvatarById(clientUserIdParam));
    }

    /**
     * 判断当前用户是否需要绑定手机号
     *
     * @author xuyuxiang
     * @date 2026/6/2 9:51
     */
    @Operation(summary = "判断当前用户是否需要绑定手机号")
    @GetMapping("/client/userCenter/isUserNeedBindPhone")
    public CommonResult<Boolean> isUserNeedBindPhone() {
        return CommonResult.data(clientUserService.isUserNeedBindPhone());
    }

    /**
     * 判断当前用户是否需要绑定邮箱
     *
     * @author xuyuxiang
     * @date 2026/7/6 11:42
     */
    @Operation(summary = "判断当前用户是否需要绑定邮箱")
    @GetMapping("/client/userCenter/isUserNeedBindEmail")
    public CommonResult<Boolean> isUserNeedBindEmail() {
        return CommonResult.data(clientUserService.isUserNeedBindEmail());
    }

    /**
     * 判断当前用户密码是否过期
     *
     * @author xuyuxiang
     * @date 2026/6/20 14:18
     */
    @Operation(summary = "判断当前用户密码是否过期")
    @GetMapping("/client/userCenter/isUserPasswordExpired")
    public CommonResult<Boolean> isUserPasswordExpired() {
        return CommonResult.data(clientUserService.isUserPasswordExpired());
    }

    @Operation(summary = "注销账号获取短信验证码")
    @GetMapping("/client/userCenter/cancelGetPhoneValidCode")
    public CommonResult<String> cancelGetPhoneValidCode(@RequestParam String phone) {
        return CommonResult.data(clientUserService.cancelGetPhoneValidCode(phone));
    }

    @Operation(summary = "注销账号")
    @CommonLog("C端用户注销账号")
    @PostMapping("/client/userCenter/cancelAccount")
    public CommonResult<String> cancelAccount(@RequestBody @Valid ClientUserCancelParam param) {
        clientUserService.cancelAccount(param.getPhone(), param.getValidCode(), param.getValidCodeReqNo());
        return CommonResult.ok();
    }
}
