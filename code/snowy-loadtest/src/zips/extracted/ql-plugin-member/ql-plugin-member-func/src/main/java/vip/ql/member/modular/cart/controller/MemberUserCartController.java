/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.cart.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.auth.core.annotation.SaClientCheckLogin;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.common.pojo.CommonResult;
import vip.ql.member.modular.cart.param.MemberUserCartAddParam;
import vip.ql.member.modular.cart.param.MemberUserCartEditParam;
import vip.ql.member.modular.cart.param.MemberUserCartIdParam;
import vip.ql.member.modular.cart.result.MemberUserCartCheckoutResult;
import vip.ql.member.modular.cart.result.MemberUserCartClientResult;
import vip.ql.member.modular.cart.service.MemberUserCartService;

import java.util.List;

/**
 * 购物车控制器（C端）
 *
 * @author lyq
 */
@Tag(name = "购物车控制器")
@RestController
@Validated
public class MemberUserCartController {

    @Resource
    private MemberUserCartService memberUserCartService;

    @Operation(summary = "C端购物车列表")
    @SaClientCheckLogin
    @GetMapping("/member/cart/list")
    public CommonResult<List<MemberUserCartClientResult>> list() {
        List<MemberUserCartClientResult> result = memberUserCartService
                .listByUser(Long.valueOf(StpClientUtil.getLoginIdAsString())).stream()
                .map(MemberUserCartClientResult::from).toList();
        return CommonResult.data(result);
    }

    @Operation(summary = "C端添加购物车")
    @SaClientCheckLogin
    @PostMapping("/member/cart/add")
    public CommonResult<String> add(@RequestBody @Valid MemberUserCartAddParam addParam) {
        memberUserCartService.add(Long.valueOf(StpClientUtil.getLoginIdAsString()), addParam);
        return CommonResult.ok();
    }

    @Operation(summary = "C端编辑购物车")
    @SaClientCheckLogin
    @PostMapping("/member/cart/edit")
    public CommonResult<String> edit(@RequestBody @Valid MemberUserCartEditParam editParam) {
        memberUserCartService.edit(Long.valueOf(StpClientUtil.getLoginIdAsString()), editParam);
        return CommonResult.ok();
    }

    @Operation(summary = "C端删除购物车")
    @SaClientCheckLogin
    @PostMapping("/member/cart/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                               List<MemberUserCartIdParam> idParamList) {
        memberUserCartService.delete(Long.valueOf(StpClientUtil.getLoginIdAsString()), idParamList);
        return CommonResult.ok();
    }

    @Operation(summary = "C端购物车结算预检")
    @SaClientCheckLogin
    @PostMapping("/member/cart/checkoutCheck")
    public CommonResult<MemberUserCartCheckoutResult> checkoutCheck(
            @RequestBody @Valid @NotEmpty(message = "集合不能为空") List<MemberUserCartIdParam> idParamList) {
        List<Long> ids = idParamList.stream().map(MemberUserCartIdParam::getId).toList();
        return CommonResult.data(memberUserCartService.checkout(
                Long.valueOf(StpClientUtil.getLoginIdAsString()), ids));
    }
}
