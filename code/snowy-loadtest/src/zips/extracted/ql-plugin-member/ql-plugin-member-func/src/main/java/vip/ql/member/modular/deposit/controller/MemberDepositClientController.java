/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.deposit.controller;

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
import vip.ql.common.pojo.CommonResult;
import vip.ql.member.modular.deposit.param.MemberDepositReturnApplyParam;
import vip.ql.member.modular.deposit.result.MemberDepositBucketClientResult;
import vip.ql.member.modular.deposit.service.MemberDepositBucketService;
import vip.ql.member.modular.deposit.service.MemberDepositReturnService;

import java.util.List;

/**
 * C端押金控制器
 *
 * @author lyq
 */
@Tag(name = "C端押金控制器")
@RestController
@Validated
public class MemberDepositClientController {

    @Resource
    private MemberDepositBucketService memberDepositBucketService;

    @Resource
    private MemberDepositReturnService memberDepositReturnService;

    @Operation(summary = "C端押金桶持有列表")
    @SaClientCheckLogin
    @GetMapping("/member/deposit/client/bucket/list")
    public CommonResult<List<MemberDepositBucketClientResult>> bucketList() {
        Long userId = Long.valueOf(StpClientUtil.getLoginIdAsString());
        return CommonResult.data(memberDepositBucketService.listByUser(userId).stream()
                .map(MemberDepositBucketClientResult::from)
                .toList());
    }

    @Operation(summary = "C端退桶申请")
    @SaClientCheckLogin
    @PostMapping("/member/deposit/client/return/apply")
    public CommonResult<String> applyReturn(@RequestBody @Valid MemberDepositReturnApplyParam applyParam) {
        Long userId = Long.valueOf(StpClientUtil.getLoginIdAsString());
        memberDepositReturnService.apply(userId, applyParam);
        return CommonResult.ok();
    }
}
