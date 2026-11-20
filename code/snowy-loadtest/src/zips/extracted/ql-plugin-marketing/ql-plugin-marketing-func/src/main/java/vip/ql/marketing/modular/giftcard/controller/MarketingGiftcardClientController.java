/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.controller;

import cn.hutool.core.util.ObjectUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.auth.core.annotation.SaClientCheckLogin;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.common.pojo.CommonResult;
import vip.ql.marketing.modular.giftcard.param.MarketingGiftcardClientReceiveParam;
import vip.ql.marketing.modular.giftcard.param.MarketingGiftcardClientVerifyParam;
import vip.ql.marketing.modular.giftcard.result.MarketingGiftcardClientReceiveResult;
import vip.ql.marketing.modular.giftcard.result.MarketingGiftcardClientVerifyResult;
import vip.ql.marketing.modular.giftcard.service.MarketingGiftcardClientService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;

/**
 * C端礼品卡控制器
 *
 * @author lyq
 **/
@Tag(name = "C端礼品卡控制器")
@RestController
@Validated
public class MarketingGiftcardClientController {

    @Resource
    private MarketingGiftcardClientService marketingGiftcardClientService;

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Operation(summary = "C端校验礼品卡")
    @SaClientCheckLogin
    @PostMapping("/marketing/giftcard/client/verify")
    public CommonResult<MarketingGiftcardClientVerifyResult> verify(@RequestBody @Valid MarketingGiftcardClientVerifyParam param) {
        return CommonResult.data(marketingGiftcardClientService.verify(param));
    }

    @Operation(summary = "C端领取礼品卡")
    @SaClientCheckLogin
    @PostMapping("/marketing/giftcard/client/receive")
    public CommonResult<MarketingGiftcardClientReceiveResult> receive(@RequestBody @Valid MarketingGiftcardClientReceiveParam param) {
        Long userId = Long.valueOf(StpClientUtil.getLoginIdAsString());
        return CommonResult.data(marketingGiftcardClientService.receive(userId, resolveUserName(userId), param));
    }

    private String resolveUserName(Long userId) {
        MemberClientUser user = memberClientUserMapper.selectById(userId);
        return user != null ? ObjectUtil.defaultIfBlank(user.getName(), user.getAccount()) : String.valueOf(userId);
    }
}
