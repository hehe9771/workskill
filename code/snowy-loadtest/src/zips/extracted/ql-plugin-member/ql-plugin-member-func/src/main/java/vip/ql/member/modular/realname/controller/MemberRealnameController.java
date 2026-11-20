/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.realname.controller;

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
import cn.dev33.satoken.annotation.SaCheckPermission;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.member.modular.realname.param.MemberRealnameAuditParam;
import vip.ql.member.modular.realname.param.MemberRealnamePageParam;
import vip.ql.member.modular.realname.result.MemberRealnameView;
import vip.ql.member.modular.realname.service.MemberRealnameService;

import java.util.Map;

/**
 * 会员实名审核
 *
 * @author lyq
 */
@Tag(name = "会员实名审核")
@RestController
@Validated
public class MemberRealnameController {

    @Resource
    private MemberRealnameService memberRealnameService;

    @Operation(summary = "实名审核分页")
    @SaCheckPermission("/member/realname/page")
    @GetMapping("/member/realname/page")
    public CommonResult<Page<MemberRealnameView>> page(MemberRealnamePageParam param) {
        return CommonResult.data(memberRealnameService.page(param));
    }

    @Operation(summary = "实名审核标签卡数量")
    @SaCheckPermission("/member/realname/page")
    @GetMapping("/member/realname/count")
    public CommonResult<Map<String, Long>> countForTabs() {
        return CommonResult.data(memberRealnameService.countForTabs());
    }

    @Operation(summary = "实名审核通过")
    @CommonLog("实名审核通过")
    @SaCheckPermission("/member/realname/pass")
    @PostMapping("/member/realname/pass")
    public CommonResult<String> pass(@RequestBody @Valid MemberRealnameAuditParam param) {
        memberRealnameService.pass(param);
        return CommonResult.ok();
    }

    @Operation(summary = "实名审核驳回")
    @CommonLog("实名审核驳回")
    @SaCheckPermission("/member/realname/reject")
    @PostMapping("/member/realname/reject")
    public CommonResult<String> reject(@RequestBody @Valid MemberRealnameAuditParam param) {
        memberRealnameService.reject(param);
        return CommonResult.ok();
    }
}
