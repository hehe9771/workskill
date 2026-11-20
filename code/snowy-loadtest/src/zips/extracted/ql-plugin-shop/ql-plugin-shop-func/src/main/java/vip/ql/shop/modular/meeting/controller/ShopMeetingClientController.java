/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.controller;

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
import vip.ql.shop.modular.meeting.result.ShopMeetingClientDetailResult;
import vip.ql.shop.modular.meeting.result.ShopMeetingClientListItem;
import vip.ql.shop.modular.meeting.result.ShopMeetingClientMemberResult;
import vip.ql.shop.modular.meeting.result.ShopMeetingSignupDetailResult;
import vip.ql.shop.modular.meeting.result.ShopMeetingSignupMineResult;
import vip.ql.shop.modular.meeting.service.ShopMeetingClientService;
import vip.ql.shop.modular.meeting.service.ShopMeetingSignupService;

import java.util.List;

/**
 * C 端培训会议。登录后可看详情，并按用户编码带出姓名。
 */
@Tag(name = "C端培训会议")
@RestController
@Validated
public class ShopMeetingClientController {

    @Resource
    private ShopMeetingClientService shopMeetingClientService;

    @Resource
    private ShopMeetingSignupService shopMeetingSignupService;

    @Operation(summary = "可报名的会议")
    @SaClientCheckLogin
    @GetMapping("/shop/meeting/client/list")
    public CommonResult<List<ShopMeetingClientListItem>> list() {
        return CommonResult.data(shopMeetingClientService.listOpen());
    }

    @Operation(summary = "会议详情")
    @SaClientCheckLogin
    @GetMapping("/shop/meeting/client/detail")
    public CommonResult<ShopMeetingClientDetailResult> detail(@RequestParam("id") Long id) {
        return CommonResult.data(shopMeetingClientService.detail(id, StpClientUtil.getLoginIdAsLong()));
    }

    @Operation(summary = "按用户编码校验参会人")
    @SaClientCheckLogin
    @GetMapping("/shop/meeting/client/member")
    public CommonResult<ShopMeetingClientMemberResult> member(@RequestParam("userCode") String userCode) {
        return CommonResult.data(shopMeetingClientService.member(userCode));
    }

    @Operation(summary = "报名详情")
    @SaClientCheckLogin
    @GetMapping("/shop/meeting/client/signupDetail")
    public CommonResult<ShopMeetingSignupDetailResult> signupDetail(@RequestParam("id") Long id) {
        return CommonResult.data(shopMeetingSignupService.signupDetail(id, StpClientUtil.getLoginIdAsLong()));
    }

    @Operation(summary = "我的报名")
    @SaClientCheckLogin
    @GetMapping("/shop/meeting/client/mine")
    public CommonResult<List<ShopMeetingSignupMineResult>> mine() {
        return CommonResult.data(shopMeetingSignupService.mine(StpClientUtil.getLoginIdAsLong()));
    }
}
