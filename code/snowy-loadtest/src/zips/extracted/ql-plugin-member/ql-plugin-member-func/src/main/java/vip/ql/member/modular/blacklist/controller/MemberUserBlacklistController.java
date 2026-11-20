/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.blacklist.controller;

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
import vip.ql.auth.core.util.StpLoginUserUtil;
import vip.ql.member.modular.blacklist.entity.MemberUserBlacklist;
import vip.ql.member.modular.blacklist.param.*;
import vip.ql.member.modular.blacklist.service.MemberUserBlacklistService;

import java.util.List;
import cn.hutool.core.util.StrUtil;

/**
 * 会员黑名单控制器
 *
 * @author lyq
 */
@Tag(name = "会员黑名单控制器")
@RestController
@Validated
public class MemberUserBlacklistController {

    @Resource
    private MemberUserBlacklistService memberUserBlacklistService;

    @Operation(summary = "会员黑名单分页")
    @SaCheckPermission("/member/blacklist/page")
    @GetMapping("/member/blacklist/page")
    public CommonResult<Page<MemberUserBlacklist>> page(MemberUserBlacklistPageParam pageParam) {
        return CommonResult.data(memberUserBlacklistService.page(pageParam));
    }

    @Operation(summary = "新增会员黑名单")
    @CommonLog("新增会员黑名单")
    @SaCheckPermission("/member/blacklist/add")
    @PostMapping("/member/blacklist/add")
    public CommonResult<String> add(@RequestBody @Valid MemberUserBlacklistAddParam addParam) {
        String operatorName = StpLoginUserUtil.getLoginUser().getName();
        addParam.setOperatorName(StrUtil.blankToDefault(operatorName, StpLoginUserUtil.getLoginUser().getAccount()));
        memberUserBlacklistService.add(addParam);
        return CommonResult.ok();
    }

    @Operation(summary = "编辑会员黑名单")
    @CommonLog("编辑会员黑名单")
    @SaCheckPermission("/member/blacklist/edit")
    @PostMapping("/member/blacklist/edit")
    public CommonResult<String> edit(@RequestBody @Valid MemberUserBlacklistEditParam editParam) {
        memberUserBlacklistService.edit(editParam);
        return CommonResult.ok();
    }

    @Operation(summary = "删除会员黑名单")
    @CommonLog("删除会员黑名单")
    @SaCheckPermission("/member/blacklist/delete")
    @PostMapping("/member/blacklist/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                               List<MemberUserBlacklistIdParam> idParamList) {
        memberUserBlacklistService.delete(idParamList);
        return CommonResult.ok();
    }

    @Operation(summary = "会员黑名单详情")
    @SaCheckPermission("/member/blacklist/detail")
    @GetMapping("/member/blacklist/detail")
    public CommonResult<MemberUserBlacklist> detail(@Valid MemberUserBlacklistIdParam idParam) {
        return CommonResult.data(memberUserBlacklistService.detail(idParam));
    }
}
