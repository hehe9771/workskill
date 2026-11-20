/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.address.controller;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.auth.core.annotation.SaClientCheckLogin;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.member.modular.address.entity.MemberUserAddress;
import vip.ql.member.modular.address.entity.MemberUserAddressLog;
import vip.ql.member.modular.address.param.MemberUserAddressAddParam;
import vip.ql.member.modular.address.param.MemberUserAddressEditParam;
import vip.ql.member.modular.address.param.MemberUserAddressIdParam;
import vip.ql.member.modular.address.param.MemberUserAddressPageParam;
import vip.ql.member.modular.address.result.MemberUserAddressClientResult;
import vip.ql.member.modular.address.service.MemberUserAddressLogService;
import vip.ql.member.modular.address.service.MemberUserAddressService;

import java.util.List;

/**
 * 会员收货地址控制器
 *
 * @author lyq
 */
@Tag(name = "会员收货地址控制器")
@RestController
@Validated
public class MemberUserAddressController {

    @Resource
    private MemberUserAddressService memberUserAddressService;

    @Resource
    private MemberUserAddressLogService memberUserAddressLogService;

    @Operation(summary = "获取收货地址分页")
    @SaCheckPermission("/member/address/page")
    @GetMapping("/member/address/page")
    public CommonResult<Page<MemberUserAddress>> page(MemberUserAddressPageParam pageParam) {
        return CommonResult.data(memberUserAddressService.page(pageParam));
    }

    @Operation(summary = "添加收货地址")
    @CommonLog("添加收货地址")
    @SaCheckPermission("/member/address/add")
    @PostMapping("/member/address/add")
    public CommonResult<String> add(@RequestBody @Valid MemberUserAddressAddParam addParam) {
        memberUserAddressService.add(addParam);
        return CommonResult.ok();
    }

    @Operation(summary = "编辑收货地址")
    @CommonLog("编辑收货地址")
    @SaCheckPermission("/member/address/edit")
    @PostMapping("/member/address/edit")
    public CommonResult<String> edit(@RequestBody @Valid MemberUserAddressEditParam editParam) {
        memberUserAddressService.edit(editParam);
        return CommonResult.ok();
    }

    @Operation(summary = "删除收货地址")
    @CommonLog("删除收货地址")
    @SaCheckPermission("/member/address/delete")
    @PostMapping("/member/address/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                               List<MemberUserAddressIdParam> idParamList) {
        memberUserAddressService.delete(idParamList);
        return CommonResult.ok();
    }

    @Operation(summary = "获取收货地址详情")
    @SaCheckPermission("/member/address/detail")
    @GetMapping("/member/address/detail")
    public CommonResult<MemberUserAddress> detail(@Valid MemberUserAddressIdParam idParam) {
        return CommonResult.data(memberUserAddressService.detail(idParam));
    }

    @Operation(summary = "收货地址操作记录")
    @SaCheckPermission("/member/address/logList")
    @GetMapping("/member/address/logList")
    public CommonResult<List<MemberUserAddressLog>> logList(@RequestParam("userId") Long userId) {
        return CommonResult.data(memberUserAddressLogService.listByUserId(userId));
    }

    @Operation(summary = "C端收货地址列表")
    @SaClientCheckLogin
    @GetMapping("/member/address/client/list")
    public CommonResult<List<MemberUserAddressClientResult>> clientList() {
        List<MemberUserAddressClientResult> result = memberUserAddressService
                .clientList(Long.valueOf(StpClientUtil.getLoginIdAsString())).stream()
                .map(MemberUserAddressClientResult::from).toList();
        return CommonResult.data(result);
    }

    @Operation(summary = "C端添加收货地址")
    @SaClientCheckLogin
    @PostMapping("/member/address/client/add")
    public CommonResult<String> clientAdd(@RequestBody @Valid MemberUserAddressAddParam addParam) {
        memberUserAddressService.clientAdd(Long.valueOf(StpClientUtil.getLoginIdAsString()), addParam);
        return CommonResult.ok();
    }

    @Operation(summary = "C端编辑收货地址")
    @SaClientCheckLogin
    @PostMapping("/member/address/client/edit")
    public CommonResult<String> clientEdit(@RequestBody @Valid MemberUserAddressEditParam editParam) {
        memberUserAddressService.clientEdit(Long.valueOf(StpClientUtil.getLoginIdAsString()), editParam);
        return CommonResult.ok();
    }

    @Operation(summary = "C端删除收货地址")
    @SaClientCheckLogin
    @PostMapping("/member/address/client/delete")
    public CommonResult<String> clientDelete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                                     List<MemberUserAddressIdParam> idParamList) {
        memberUserAddressService.clientDelete(Long.valueOf(StpClientUtil.getLoginIdAsString()), idParamList);
        return CommonResult.ok();
    }
}
