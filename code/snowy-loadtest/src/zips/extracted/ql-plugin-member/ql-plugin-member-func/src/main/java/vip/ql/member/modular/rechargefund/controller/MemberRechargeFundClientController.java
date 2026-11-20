/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.rechargefund.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.auth.core.annotation.SaClientCheckLogin;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.member.modular.rechargefund.param.MemberRechargeFundLogPageParam;
import vip.ql.member.modular.rechargefund.param.MemberRechargeFundTransferParam;
import vip.ql.member.modular.rechargefund.result.MemberRechargeFundProfileResult;
import vip.ql.member.modular.rechargefund.result.MemberRechargeFundRecordResult;
import vip.ql.member.modular.rechargefund.service.MemberRechargeFundService;

/**
 * C端充值金控制器
 *
 * @author lyq
 */
@Tag(name = "C端充值金控制器")
@RestController
@Validated
public class MemberRechargeFundClientController {

    @Resource
    private MemberRechargeFundService memberRechargeFundService;

    @Operation(summary = "C端充值金资料")
    @SaClientCheckLogin
    @GetMapping("/member/client/rechargeFund/profile")
    public CommonResult<MemberRechargeFundProfileResult> profile() {
        return CommonResult.data(memberRechargeFundService.profile(Long.valueOf(StpClientUtil.getLoginIdAsString())));
    }

    @Operation(summary = "C端充值金流水")
    @SaClientCheckLogin
    @GetMapping("/member/client/rechargeFund/page")
    public CommonResult<Page<MemberRechargeFundRecordResult>> page(MemberRechargeFundLogPageParam pageParam) {
        return CommonResult.data(memberRechargeFundService.page(
                Long.valueOf(StpClientUtil.getLoginIdAsString()), pageParam));
    }

    @Operation(summary = "充值金互转")
    @SaClientCheckLogin
    @CommonLog("充值金互转")
    @PostMapping("/member/client/rechargeFund/transfer")
    public CommonResult<String> transfer(@RequestBody @Valid MemberRechargeFundTransferParam param) {
        memberRechargeFundService.transfer(Long.valueOf(StpClientUtil.getLoginIdAsString()), param);
        return CommonResult.ok();
    }
}
