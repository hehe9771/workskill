/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.modular.login.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.auth.api.SaBaseLoginUserApi;
import vip.ql.auth.core.enums.SaClientTypeEnum;
import vip.ql.auth.core.pojo.SaBaseClientLoginUser;
import vip.ql.auth.modular.login.enums.AuthDeviceTypeEnum;
import vip.ql.auth.modular.login.param.AuthWxMiniLoginParam;
import vip.ql.auth.modular.login.result.AuthWxMiniLoginResult;
import vip.ql.auth.modular.login.service.AuthService;
import vip.ql.auth.modular.login.service.AuthWxMiniClient;
import vip.ql.auth.modular.login.service.AuthWxMiniLoginService;
import vip.ql.auth.modular.login.service.AuthWxMiniSession;
import vip.ql.auth.modular.third.entity.AuthThirdUser;
import vip.ql.auth.modular.third.service.AuthThirdService;
import vip.ql.common.exception.CommonException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

/**
 * 微信小程序登录实现
 *
 * @author lyq
 **/
@Service
public class AuthWxMiniLoginServiceImpl implements AuthWxMiniLoginService {

    public static final String CATEGORY_WECHAT_MINI = "WECHAT_MINI";

    @Resource
    private AuthWxMiniClient wxMiniClient;

    @Resource
    private AuthThirdService authThirdService;

    @Resource
    private AuthService authService;

    @Resource(name = "clientLoginUserApi")
    private SaBaseLoginUserApi clientLoginUserApi;

    /**
     * 按微信开放平台 unionid 登录。历史用户在别的小程序里 openid 不同，不能再按本次 openid 认人。
     * 登录不要求手机号，也不发注册短信。下单和签到时再绑手机号。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public AuthWxMiniLoginResult doLogin(AuthWxMiniLoginParam param) {
        if (param == null || StrUtil.isBlank(param.getJsCode())) {
            throw new CommonException("微信登录凭证不能为空");
        }
        AuthWxMiniSession session = wxMiniClient.code2Session(param.getJsCode().trim());
        if (session == null || StrUtil.isBlank(session.getOpenid())) {
            throw new CommonException("微信登录失败，未获取到openid");
        }
        if (StrUtil.isBlank(session.getUnionid())) {
            throw new CommonException("未获取到微信unionid，请确认小程序已绑定微信开放平台");
        }
        session.setOpenid(session.getOpenid().trim());
        session.setUnionid(session.getUnionid().trim());
        String nickname = optionalNickname(param.getNickname());
        String avatar = optionalAvatar(param.getAvatar());

        List<AuthThirdUser> unionRows = listByUnionId(session.getUnionid());
        SaBaseClientLoginUser loginUser = firstLivingUser(unionRows);
        AuthThirdUser openRow = findByOpenId(session.getOpenid());
        if (loginUser == null && openRow != null) {
            loginUser = livingUser(openRow.getUserId());
        }
        if (loginUser == null) {
            loginUser = clientLoginUserApi.createClientUserForWx(session.getUnionid());
        }
        if (loginUser == null || StrUtil.isBlank(loginUser.getId())) {
            throw new CommonException("微信登录失败，未找到对应用户");
        }
        boolean authorizedNow = StrUtil.isNotBlank(nickname) && StrUtil.isNotBlank(avatar);
        boolean firstLogin = !authorizedNow && needsWxProfile(loginUser);
        if (StrUtil.isNotBlank(nickname) || StrUtil.isNotBlank(avatar)) {
            clientLoginUserApi.applyClientWxProfile(loginUser.getId(), nickname, avatar, null);
        }
        String token = authService.doLoginById(loginUser.getId(),
                AuthDeviceTypeEnum.MINI.getValue(), SaClientTypeEnum.C.getValue(), "WX_MINI");
        bindOpenId(openRow, session, loginUser.getId(), nickname, avatar);
        return success(token, firstLogin);
    }

    /** 建号时昵称和姓名都是「微信用户」。开户生成的文字头像不算授权。 */
    static boolean needsWxProfile(SaBaseClientLoginUser user) {
        if (user == null) {
            return false;
        }
        return isPlaceholderName(user.getNickname()) && isPlaceholderName(user.getName());
    }

    private static boolean isPlaceholderName(String value) {
        return StrUtil.isBlank(value) || "微信用户".equals(value.trim());
    }

    /** 同一个 unionid 可能挂着多个小程序的 openid，取最早一条还在的用户。 */
    private List<AuthThirdUser> listByUnionId(String unionid) {
        return authThirdService.list(new LambdaQueryWrapper<AuthThirdUser>()
                .eq(AuthThirdUser::getUnionId, unionid));
    }

    private AuthThirdUser findByOpenId(String openid) {
        return authThirdService.getOne(new LambdaQueryWrapper<AuthThirdUser>()
                .eq(AuthThirdUser::getThirdId, openid)
                .eq(AuthThirdUser::getCategory, CATEGORY_WECHAT_MINI)
                .last("LIMIT 1"));
    }

    private SaBaseClientLoginUser firstLivingUser(List<AuthThirdUser> rows) {
        if (rows == null || rows.isEmpty()) {
            return null;
        }
        List<AuthThirdUser> ordered = new ArrayList<>(rows);
        ordered.sort(Comparator.comparing(AuthWxMiniLoginServiceImpl::createdAt,
                Comparator.nullsLast(Date::compareTo)));
        for (AuthThirdUser row : ordered) {
            SaBaseClientLoginUser user = livingUser(row.getUserId());
            if (user != null) {
                return user;
            }
        }
        return null;
    }

    private SaBaseClientLoginUser livingUser(String userId) {
        if (StrUtil.isBlank(userId)) {
            return null;
        }
        SaBaseClientLoginUser user = clientLoginUserApi.getClientUserById(userId);
        if (user == null || StrUtil.isBlank(user.getId())) {
            return null;
        }
        return user;
    }

    private static Date createdAt(AuthThirdUser row) {
        return row == null ? null : row.getCreateTime();
    }

    /** 无记录则新建；已有记录改绑到 unionid 对上的用户，并写入本次 openid。 */
    private void bindOpenId(AuthThirdUser existing, AuthWxMiniSession session, String userId,
                            String nickname, String avatar) {
        if (existing == null) {
            AuthThirdUser row = new AuthThirdUser();
            row.setThirdId(session.getOpenid());
            row.setUserId(userId);
            row.setName(nickname);
            row.setNickname(nickname);
            row.setAvatar(avatar);
            row.setCategory(CATEGORY_WECHAT_MINI);
            writeUnionId(row, session.getUnionid());
            authThirdService.save(row);
            return;
        }
        existing.setUserId(userId);
        if (StrUtil.isNotBlank(nickname)) {
            existing.setName(nickname);
            existing.setNickname(nickname);
        }
        if (StrUtil.isNotBlank(avatar)) {
            existing.setAvatar(avatar);
        }
        writeUnionId(existing, session.getUnionid());
        authThirdService.updateById(existing);
    }

    /** unionid 单独落列。微信没返回时保留原来的值。 */
    private void writeUnionId(AuthThirdUser row, String unionid) {
        if (StrUtil.isBlank(unionid)) {
            return;
        }
        row.setUnionId(unionid.trim());
        row.setExtJson(JSONUtil.createObj().set("unionid", unionid.trim()).toString());
    }

    private String optionalNickname(String nickname) {
        if (StrUtil.isBlank(nickname)) {
            return null;
        }
        String value = nickname.trim();
        return value.length() > 32 ? value.substring(0, 32) : value;
    }

    private String optionalAvatar(String avatar) {
        if (StrUtil.isBlank(avatar)) {
            return null;
        }
        String value = avatar.trim();
        if (!value.startsWith("data:image/")) {
            throw new CommonException("请授权微信头像");
        }
        if (value.length() > 1_500_000) {
            throw new CommonException("头像过大，请重新选择");
        }
        return value;
    }

    private AuthWxMiniLoginResult success(String token, boolean firstLogin) {
        AuthWxMiniLoginResult result = new AuthWxMiniLoginResult();
        result.setToken(token);
        result.setNeedPhone(false);
        result.setFirstLogin(firstLogin);
        return result;
    }
}
