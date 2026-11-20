/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.enterprise.controller;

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
import vip.ql.member.modular.enterprise.param.MemberEnterpriseAuditParam;
import vip.ql.member.modular.enterprise.param.MemberEnterprisePageParam;
import vip.ql.member.modular.enterprise.result.MemberEnterpriseView;
import vip.ql.member.modular.enterprise.service.MemberEnterpriseService;

/**
 * 会员企业认证审核
 *
 * @author lyq
 */
@Tag(name = "会员企业认证审核")
@RestController
@Validated
public class MemberEnterpriseController {

    @Resource
    private MemberEnterpriseService memberEnterpriseService;

    @Operation(summary = "企业认证分页")
    @SaCheckPermission("/member/enterprise/page")
    @GetMapping("/member/enterprise/page")
    public CommonResult<Page<MemberEnterpriseView>> page(MemberEnterprisePageParam param) {
        return CommonResult.data(memberEnterpriseService.page(param));
    }

    @Operation(summary = "企业认证通过")
    @CommonLog("企业认证通过")
    @SaCheckPermission("/member/enterprise/pass")
    @PostMapping("/member/enterprise/pass")
    public CommonResult<String> pass(@RequestBody @Valid MemberEnterpriseAuditParam param) {
        memberEnterpriseService.pass(param);
        return CommonResult.ok();
    }

    @Operation(summary = "企业认证驳回")
    @CommonLog("企业认证驳回")
    @SaCheckPermission("/member/enterprise/reject")
    @PostMapping("/member/enterprise/reject")
    public CommonResult<String> reject(@RequestBody @Valid MemberEnterpriseAuditParam param) {
        memberEnterpriseService.reject(param);
        return CommonResult.ok();
    }
}
