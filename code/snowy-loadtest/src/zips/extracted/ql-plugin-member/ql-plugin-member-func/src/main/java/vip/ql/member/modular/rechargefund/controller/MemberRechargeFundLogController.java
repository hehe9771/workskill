package vip.ql.member.modular.rechargefund.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.pojo.CommonResult;
import vip.ql.member.modular.rechargefund.entity.MemberRechargeFundLog;
import vip.ql.member.modular.rechargefund.param.MemberRechargeFundLogPageParam;
import vip.ql.member.modular.rechargefund.service.MemberRechargeFundLogService;

/**
 * 会员充值金流水
 */
@Tag(name = "会员充值金流水")
@RestController
@Validated
public class MemberRechargeFundLogController {

    @Resource
    private MemberRechargeFundLogService memberRechargeFundLogService;

    @Operation(summary = "充值金流水分页")
    @SaCheckPermission("/member/user/page")
    @GetMapping("/member/rechargeFundLog/page")
    public CommonResult<Page<MemberRechargeFundLog>> page(MemberRechargeFundLogPageParam pageParam) {
        return CommonResult.data(memberRechargeFundLogService.page(pageParam));
    }
}
