/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.level.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.member.modular.level.entity.MemberLevel;
import vip.ql.member.modular.level.param.MemberLevelAddParam;
import vip.ql.member.modular.level.param.MemberLevelEditParam;
import vip.ql.member.modular.level.param.MemberLevelIdParam;
import vip.ql.member.modular.level.param.MemberLevelPageParam;
import vip.ql.member.modular.level.service.MemberLevelService;

import java.util.List;

/**
 * 会员等级控制器
 *
 * @author lyq
 */
@Tag(name = "会员等级控制器")
@RestController
@Validated
public class MemberLevelController {

    @Resource
    private MemberLevelService memberLevelService;

    @Operation(summary = "会员等级分页")
    @SaCheckPermission("/member/level/page")
    @GetMapping("/member/level/page")
    public CommonResult<Page<MemberLevel>> page(MemberLevelPageParam param) {
        return CommonResult.data(memberLevelService.page(param));
    }

    @Operation(summary = "启用会员等级选择器")
    @GetMapping("/member/level/selector")
    public CommonResult<List<MemberLevel>> selector() {
        return CommonResult.data(memberLevelService.selector());
    }

    @Operation(summary = "新增会员等级")
    @CommonLog("新增会员等级")
    @SaCheckPermission("/member/level/add")
    @PostMapping("/member/level/add")
    public CommonResult<String> add(@RequestBody @Valid MemberLevelAddParam param) {
        memberLevelService.add(param);
        return CommonResult.ok();
    }

    @Operation(summary = "编辑会员等级")
    @CommonLog("编辑会员等级")
    @SaCheckPermission("/member/level/edit")
    @PostMapping("/member/level/edit")
    public CommonResult<String> edit(@RequestBody @Valid MemberLevelEditParam param) {
        memberLevelService.edit(param);
        return CommonResult.ok();
    }

    @Operation(summary = "删除会员等级")
    @CommonLog("删除会员等级")
    @SaCheckPermission("/member/level/delete")
    @PostMapping("/member/level/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty List<MemberLevelIdParam> params) {
        memberLevelService.delete(params);
        return CommonResult.ok();
    }

    @Operation(summary = "会员等级详情")
    @SaCheckPermission("/member/level/detail")
    @GetMapping("/member/level/detail")
    public CommonResult<MemberLevel> detail(@Valid MemberLevelIdParam param) {
        return CommonResult.data(memberLevelService.detail(param));
    }
}
