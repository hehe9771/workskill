/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.deposit.controller;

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
import vip.ql.member.modular.deposit.entity.MemberDepositBucket;
import vip.ql.member.modular.deposit.entity.MemberDepositReturn;
import vip.ql.member.modular.deposit.param.*;
import vip.ql.member.modular.deposit.service.MemberDepositBucketService;
import vip.ql.member.modular.deposit.service.MemberDepositReturnService;

/**
 * 押金退桶审核控制器
 *
 * @author lyq
 */
@Tag(name = "押金退桶审核控制器")
@RestController
@Validated
public class MemberDepositReturnController {

    @Resource
    private MemberDepositReturnService memberDepositReturnService;

    @Resource
    private MemberDepositBucketService memberDepositBucketService;

    @Operation(summary = "退桶申请分页")
    @SaCheckPermission("/member/deposit/return/page")
    @GetMapping("/member/deposit/return/page")
    public CommonResult<Page<MemberDepositReturn>> page(MemberDepositReturnPageParam pageParam) {
        return CommonResult.data(memberDepositReturnService.page(pageParam));
    }

    @Operation(summary = "退桶申请详情")
    @SaCheckPermission("/member/deposit/return/detail")
    @GetMapping("/member/deposit/return/detail")
    public CommonResult<MemberDepositReturn> detail(@Valid MemberDepositReturnIdParam idParam) {
        return CommonResult.data(memberDepositReturnService.detail(idParam));
    }

    @Operation(summary = "退桶申请审核")
    @CommonLog("退桶申请审核")
    @SaCheckPermission("/member/deposit/return/audit")
    @PostMapping("/member/deposit/return/audit")
    public CommonResult<String> audit(@RequestBody @Valid MemberDepositReturnAuditParam auditParam) {
        memberDepositReturnService.audit(auditParam);
        return CommonResult.ok();
    }

    @Operation(summary = "押金桶持有分页")
    @SaCheckPermission("/member/deposit/bucket/page")
    @GetMapping("/member/deposit/bucket/page")
    public CommonResult<Page<MemberDepositBucket>> bucketPage(MemberDepositBucketPageParam pageParam) {
        return CommonResult.data(memberDepositBucketService.page(pageParam));
    }
}
