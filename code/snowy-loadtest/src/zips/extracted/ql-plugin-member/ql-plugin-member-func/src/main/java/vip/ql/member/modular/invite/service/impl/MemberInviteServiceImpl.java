/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.invite.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import vip.ql.common.exception.CommonException;
import vip.ql.member.modular.invite.result.MemberInvitePreviewResult;
import vip.ql.member.modular.invite.result.MemberInviteQrcodeResult;
import vip.ql.member.modular.invite.service.MemberInviteService;
import vip.ql.member.modular.invite.support.MemberInviteWxacodeClient;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * C端推广邀请码
 *
 * @author lyq
 */
@Service
public class MemberInviteServiceImpl implements MemberInviteService {

    private static final String REGISTER_PATH = "/pages/auth/register/index";

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private MemberInviteWxacodeClient memberInviteWxacodeClient;

    @Value("${ql.client.h5-origin:}")
    private String h5Origin;

    /**
     * 邀请码即账号。海报上的码是小程序码，scene 带这个账号，扫码授权后绑定推荐人。
     */
    @Override
    public MemberInviteQrcodeResult qrcode(Long userId) {
        MemberClientUser user = memberClientUserMapper.selectById(userId);
        if (ObjectUtil.isEmpty(user)) {
            throw new CommonException("用户不存在，id值为：{}", userId);
        }
        if (StrUtil.isBlank(user.getAccount())) {
            throw new CommonException("用户账号为空，无法生成邀请码");
        }
        MemberInviteQrcodeResult result = new MemberInviteQrcodeResult();
        result.setInviteCode(user.getAccount());
        result.setInviteUrl(buildInviteUrl(user.getAccount()));
        result.setImageBase64(memberInviteWxacodeClient.createInviteCode(user.getAccount()));
        result.setQrImageUrl(null);
        result.setNickname(displayName(user));
        result.setAvatar(user.getAvatar());
        return result;
    }

    /**
     * 注册页预览邀请人：账号对不上就标 invalid，不抛错。
     */
    @Override
    public MemberInvitePreviewResult preview(String inviteCode) {
        MemberInvitePreviewResult result = new MemberInvitePreviewResult();
        result.setInviteCode(StrUtil.blankToDefault(inviteCode, ""));
        if (StrUtil.isBlank(inviteCode)) {
            result.setValid(false);
            return result;
        }
        MemberClientUser user = memberClientUserMapper.selectOne(new LambdaQueryWrapper<MemberClientUser>()
                .eq(MemberClientUser::getAccount, inviteCode.trim())
                .last("LIMIT 1"));
        if (ObjectUtil.isEmpty(user)) {
            result.setValid(false);
            return result;
        }
        result.setValid(true);
        result.setNickname(displayName(user));
        result.setAvatar(user.getAvatar());
        return result;
    }

    private String buildInviteUrl(String account) {
        String origin = StrUtil.removeSuffix(StrUtil.blankToDefault(h5Origin, ""), "/");
        String encoded = URLEncoder.encode(account, StandardCharsets.UTF_8);
        return origin + REGISTER_PATH + "?invite=" + encoded;
    }

    private static String displayName(MemberClientUser user) {
        if (StrUtil.isNotBlank(user.getNickname())) {
            return user.getNickname();
        }
        if (StrUtil.isNotBlank(user.getName())) {
            return user.getName();
        }
        return user.getAccount();
    }
}
