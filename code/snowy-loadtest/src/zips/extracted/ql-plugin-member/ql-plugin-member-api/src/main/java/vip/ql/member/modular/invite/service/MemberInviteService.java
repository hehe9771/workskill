/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.invite.service;

import vip.ql.member.modular.invite.result.MemberInvitePreviewResult;
import vip.ql.member.modular.invite.result.MemberInviteQrcodeResult;

/**
 * C端推广邀请码
 *
 * @author lyq
 */
public interface MemberInviteService {

    /** 当前登录用户推广码 */
    MemberInviteQrcodeResult qrcode(Long userId);

    /** 按用户名预览邀请人（可匿名） */
    MemberInvitePreviewResult preview(String inviteCode);
}
