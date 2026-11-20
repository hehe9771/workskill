/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.refundfund.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.pojo.CommonResult;
import vip.ql.member.modular.refundfund.entity.MemberRefundFundLog;
import vip.ql.member.modular.refundfund.param.MemberRefundFundLogPageParam;
import vip.ql.member.modular.refundfund.service.MemberRefundFundLogService;

/**
 * 会员退款金流水控制器
 *
 * @author lyq
 */
@Tag(name = "会员退款金流水控制器")
@RestController
@Validated
public class MemberRefundFundLogController {

    @Resource
    private MemberRefundFundLogService memberRefundFundLogService;

    @Operation(summary = "退款金流水分页")
    @SaCheckPermission("/member/refundFund/log/page")
    @GetMapping("/member/refundFund/log/page")
    public CommonResult<Page<MemberRefundFundLog>> page(MemberRefundFundLogPageParam pageParam) {
        return CommonResult.data(memberRefundFundLogService.page(pageParam));
    }
}
