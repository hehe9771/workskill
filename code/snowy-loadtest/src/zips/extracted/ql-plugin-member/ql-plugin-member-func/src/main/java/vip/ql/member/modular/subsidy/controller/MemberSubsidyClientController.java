/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.subsidy.controller;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.auth.core.annotation.SaClientCheckLogin;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.common.pojo.CommonResult;
import vip.ql.member.modular.subsidy.entity.MemberSubsidyLog;
import vip.ql.member.modular.subsidy.param.MemberSubsidyLogPageParam;
import vip.ql.member.modular.subsidy.result.MemberSubsidyLogClientResult;
import vip.ql.member.modular.subsidy.result.MemberSubsidySummaryResult;
import vip.ql.member.modular.subsidy.service.MemberSubsidyLogService;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.service.MemberUserExtService;

import java.math.BigDecimal;

/**
 * C端补贴券控制器
 *
 * @author lyq
 */
@Tag(name = "C端补贴券控制器")
@RestController
@Validated
public class MemberSubsidyClientController {

    @Resource
    private MemberUserExtService memberUserExtService;

    @Resource
    private MemberSubsidyLogService memberSubsidyLogService;

    @Operation(summary = "C端补贴券汇总")
    @SaClientCheckLogin
    @GetMapping("/member/client/subsidy/summary")
    public CommonResult<MemberSubsidySummaryResult> summary() {
        Long userId = Long.valueOf(StpClientUtil.getLoginIdAsString());
        MemberUserExt ext = memberUserExtService.ensureExt(userId, "-1");
        MemberSubsidySummaryResult result = new MemberSubsidySummaryResult();
        result.setSubsidyBalance(ObjectUtil.defaultIfNull(ext.getSubsidyBalance(), BigDecimal.ZERO));
        result.setIncomeTotal(memberSubsidyLogService.sumIncomeAmount(userId));
        result.setExpenseTotal(memberSubsidyLogService.sumExpenseAmount(userId));
        return CommonResult.data(result);
    }

    @Operation(summary = "C端补贴券流水")
    @SaClientCheckLogin
    @GetMapping("/member/client/subsidy/records")
    public CommonResult<Page<MemberSubsidyLogClientResult>> records(MemberSubsidyLogPageParam pageParam) {
        Long userId = Long.valueOf(StpClientUtil.getLoginIdAsString());
        Page<MemberSubsidyLog> source = memberSubsidyLogService.clientPage(userId, pageParam);
        Page<MemberSubsidyLogClientResult> result =
                new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        result.setRecords(source.getRecords().stream().map(MemberSubsidyLogClientResult::from).toList());
        return CommonResult.data(result);
    }
}
