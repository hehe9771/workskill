package vip.ql.member.modular.voucher.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.pojo.CommonResult;
import vip.ql.member.modular.voucher.entity.MemberVoucherLog;
import vip.ql.member.modular.voucher.param.MemberVoucherLogPageParam;
import vip.ql.member.modular.voucher.service.MemberVoucherLogService;

/**
 * 会员复购券流水
 */
@Tag(name = "会员复购券流水")
@RestController
@Validated
public class MemberVoucherLogController {

    @Resource
    private MemberVoucherLogService memberVoucherLogService;

    @Operation(summary = "复购券流水分页")
    @SaCheckPermission("/member/user/page")
    @GetMapping("/member/voucherLog/page")
    public CommonResult<Page<MemberVoucherLog>> page(MemberVoucherLogPageParam pageParam) {
        return CommonResult.data(memberVoucherLogService.page(pageParam));
    }
}
