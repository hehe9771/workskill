/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recharge.controller;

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
import vip.ql.common.exception.CommonException;
import vip.ql.common.pojo.CommonResult;
import vip.ql.finance.modular.recharge.param.FinanceRechargeClientCreateParam;
import vip.ql.finance.modular.recharge.param.FinanceRechargeOrderPageParam;
import vip.ql.finance.modular.recharge.result.FinanceRechargeClientResult;
import vip.ql.finance.modular.recharge.service.FinanceRechargeOrderService;

/**
 * C端余额充值控制器
 * @author lyq
 */
@Tag(name = "C端余额充值控制器")
@RestController
@Validated
public class FinanceRechargeClientController {

    @Resource
    private FinanceRechargeOrderService financeRechargeOrderService;

    @Operation(summary = "C端创建充值单")
    @SaClientCheckLogin
    @PostMapping("/finance/recharge/client/create")
    public CommonResult<FinanceRechargeClientResult> create(@RequestBody @Valid FinanceRechargeClientCreateParam createParam) {
        throw new CommonException("充值支付功能暂未开放");
    }

    @Operation(summary = "C端我的充值记录")
    @SaClientCheckLogin
    @GetMapping("/finance/recharge/client/myPage")
    public CommonResult<Page<FinanceRechargeClientResult>> myPage(FinanceRechargeOrderPageParam pageParam) {
        return CommonResult.data(financeRechargeOrderService.clientPage(
                Long.valueOf(StpClientUtil.getLoginIdAsString()), pageParam));
    }
}
