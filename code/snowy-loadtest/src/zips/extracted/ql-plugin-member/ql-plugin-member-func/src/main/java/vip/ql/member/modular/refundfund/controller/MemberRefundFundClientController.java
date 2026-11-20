/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.refundfund.controller;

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
import vip.ql.auth.core.annotation.SaClientCheckLogin;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.member.modular.refundfund.param.MemberRefundFundConvertParam;
import vip.ql.member.modular.refundfund.param.MemberRefundFundLogPageParam;
import vip.ql.member.modular.refundfund.result.MemberRefundFundProfileResult;
import vip.ql.member.modular.refundfund.result.MemberRefundFundRecordResult;
import vip.ql.member.modular.refundfund.service.MemberRefundFundService;

/**
 * C端退款金控制器
 *
 * @author lyq
 */
@Tag(name = "C端退款金控制器")
@RestController
@Validated
public class MemberRefundFundClientController {

    @Resource
    private MemberRefundFundService memberRefundFundService;

    @Operation(summary = "C端退款金资料")
    @SaClientCheckLogin
    @GetMapping("/member/client/refundFund/profile")
    public CommonResult<MemberRefundFundProfileResult> profile() {
        return CommonResult.data(memberRefundFundService.profile(Long.valueOf(StpClientUtil.getLoginIdAsString())));
    }

    @Operation(summary = "C端退款金流水")
    @SaClientCheckLogin
    @GetMapping("/member/client/refundFund/records")
    public CommonResult<Page<MemberRefundFundRecordResult>> records(MemberRefundFundLogPageParam pageParam) {
        return CommonResult.data(memberRefundFundService.clientRecords(
                Long.valueOf(StpClientUtil.getLoginIdAsString()), pageParam));
    }

    @Operation(summary = "退款金转余额")
    @SaClientCheckLogin
    @CommonLog("退款金转余额")
    @PostMapping("/member/client/refundFund/convertToBalance")
    public CommonResult<String> convertToBalance(@RequestBody @Valid MemberRefundFundConvertParam param) {
        return CommonResult.data(memberRefundFundService.convertToBalance(
                Long.valueOf(StpClientUtil.getLoginIdAsString()), param));
    }

    @Operation(summary = "退款金转充值金")
    @SaClientCheckLogin
    @CommonLog("退款金转充值金")
    @PostMapping("/member/client/refundFund/convertToRecharge")
    public CommonResult<String> convertToRecharge(@RequestBody @Valid MemberRefundFundConvertParam param) {
        return CommonResult.data(memberRefundFundService.convertToRecharge(
                Long.valueOf(StpClientUtil.getLoginIdAsString()), param));
    }
}
