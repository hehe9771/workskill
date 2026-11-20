/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.subsidy.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.pojo.CommonResult;
import vip.ql.member.modular.subsidy.entity.MemberSubsidyLog;
import vip.ql.member.modular.subsidy.param.MemberSubsidyLogPageParam;
import vip.ql.member.modular.subsidy.service.MemberSubsidyLogService;

/**
 * 会员补贴券流水控制器
 *
 * @author lyq
 */
@Tag(name = "会员补贴券流水控制器")
@RestController
@Validated
public class MemberSubsidyLogController {

    @Resource
    private MemberSubsidyLogService memberSubsidyLogService;

    @Operation(summary = "补贴券流水分页")
    @SaCheckPermission("/member/subsidyLog/page")
    @GetMapping("/member/subsidyLog/page")
    public CommonResult<Page<MemberSubsidyLog>> page(MemberSubsidyLogPageParam pageParam) {
        return CommonResult.data(memberSubsidyLogService.page(pageParam));
    }
}
