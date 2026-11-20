/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.invite.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.auth.core.annotation.SaClientCheckLogin;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.common.pojo.CommonResult;
import vip.ql.member.modular.invite.result.MemberInvitePreviewResult;
import vip.ql.member.modular.invite.result.MemberInviteQrcodeResult;
import vip.ql.member.modular.invite.service.MemberInviteService;

/**
 * C端推广邀请码
 *
 * @author lyq
 */
@Tag(name = "C端推广邀请码")
@RestController
@Validated
public class MemberInviteClientController {

    @Resource
    private MemberInviteService memberInviteService;

    @Operation(summary = "我的推广二维码")
    @SaClientCheckLogin
    @GetMapping("/member/client/invite/qrcode")
    public CommonResult<MemberInviteQrcodeResult> qrcode() {
        return CommonResult.data(memberInviteService.qrcode(Long.valueOf(StpClientUtil.getLoginIdAsString())));
    }

    @Operation(summary = "邀请码预览（可匿名）")
    @GetMapping("/member/client/invite/preview")
    public CommonResult<MemberInvitePreviewResult> preview(@RequestParam(required = false) String inviteCode) {
        return CommonResult.data(memberInviteService.preview(inviteCode));
    }
}
