/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.referrerchange.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
import vip.ql.member.modular.referrerchange.param.MemberReferrerChangeAuditParam;
import vip.ql.member.modular.referrerchange.param.MemberReferrerChangePageParam;
import vip.ql.member.modular.referrerchange.result.MemberReferrerChangeView;
import vip.ql.member.modular.referrerchange.service.MemberReferrerChangeService;

/**
 * 会员推荐人变更审核
 */
@Tag(name = "会员推荐人变更审核")
@RestController
@Validated
public class MemberReferrerChangeController {

    @Resource
    private MemberReferrerChangeService memberReferrerChangeService;

    @Operation(summary = "推荐人变更审核分页")
    @SaCheckPermission("/member/referrerChange/page")
    @GetMapping("/member/referrerChange/page")
    public CommonResult<Page<MemberReferrerChangeView>> page(MemberReferrerChangePageParam param) {
        return CommonResult.data(memberReferrerChangeService.page(param));
    }

    @Operation(summary = "推荐人变更审核通过")
    @CommonLog("推荐人变更审核通过")
    @SaCheckPermission("/member/referrerChange/pass")
    @PostMapping("/member/referrerChange/pass")
    public CommonResult<String> pass(@RequestBody @Valid MemberReferrerChangeAuditParam param) {
        memberReferrerChangeService.pass(param);
        return CommonResult.ok();
    }

    @Operation(summary = "推荐人变更审核驳回")
    @CommonLog("推荐人变更审核驳回")
    @SaCheckPermission("/member/referrerChange/reject")
    @PostMapping("/member/referrerChange/reject")
    public CommonResult<String> reject(@RequestBody @Valid MemberReferrerChangeAuditParam param) {
        memberReferrerChangeService.reject(param);
        return CommonResult.ok();
    }
}
