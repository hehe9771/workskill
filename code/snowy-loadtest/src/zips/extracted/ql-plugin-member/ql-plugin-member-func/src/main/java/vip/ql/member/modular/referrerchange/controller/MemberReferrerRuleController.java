/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.referrerchange.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.member.modular.referrerchange.param.MemberReferrerRuleParam;
import vip.ql.member.modular.referrerchange.service.MemberReferrerChangeService;

/**
 * 会员推荐人规则
 */
@Tag(name = "会员推荐人规则")
@RestController
@Validated
public class MemberReferrerRuleController {

    @Resource
    private MemberReferrerChangeService memberReferrerChangeService;

    @Operation(summary = "读取是否允许更改推荐人")
    @SaCheckPermission("/member/referrerRule/detail")
    @GetMapping("/member/referrerRule/detail")
    public CommonResult<Boolean> detail() {
        return CommonResult.data(memberReferrerChangeService.allowChangeReferrer());
    }

    @Operation(summary = "保存是否允许更改推荐人")
    @CommonLog("保存推荐人规则")
    @SaCheckPermission("/member/referrerRule/save")
    @PostMapping("/member/referrerRule/save")
    public CommonResult<String> save(@RequestBody @Valid MemberReferrerRuleParam param) {
        memberReferrerChangeService.saveAllowChangeReferrer(Boolean.TRUE.equals(param.getAllowChangeReferrer()));
        return CommonResult.ok();
    }
}
