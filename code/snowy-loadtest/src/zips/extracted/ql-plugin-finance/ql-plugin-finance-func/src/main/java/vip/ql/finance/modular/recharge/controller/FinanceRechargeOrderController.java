/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recharge.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.finance.modular.recharge.entity.FinanceRechargeOrder;
import vip.ql.finance.modular.recharge.param.FinanceRechargeAdminCreateParam;
import vip.ql.finance.modular.recharge.param.FinanceRechargeOrderIdParam;
import vip.ql.finance.modular.recharge.param.FinanceRechargeOrderPageParam;
import vip.ql.finance.modular.recharge.service.FinanceRechargeOrderService;

import java.io.IOException;

/**
 * 余额充值单B端控制器
 * @author lyq
 */
@Tag(name = "余额充值单B端控制器")
@RestController
@Validated
public class FinanceRechargeOrderController {

    @Resource
    private FinanceRechargeOrderService financeRechargeOrderService;

    @Operation(summary = "充值记录分页")
    @SaCheckPermission("/finance/recharge/page")
    @GetMapping("/finance/recharge/page")
    public CommonResult<Page<FinanceRechargeOrder>> page(FinanceRechargeOrderPageParam pageParam) {
        return CommonResult.data(financeRechargeOrderService.page(pageParam));
    }

    @Operation(summary = "导出充值记录")
    @CommonLog("导出财务充值记录")
    @SaCheckPermission("/finance/recharge/export")
    @PostMapping(value = "/finance/recharge/export", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void export(@RequestBody FinanceRechargeOrderPageParam pageParam, HttpServletResponse response) throws IOException {
        financeRechargeOrderService.export(pageParam, response);
    }

    @Operation(summary = "充值记录详情")
    @SaCheckPermission("/finance/recharge/detail")
    @GetMapping("/finance/recharge/detail")
    public CommonResult<FinanceRechargeOrder> detail(@Valid FinanceRechargeOrderIdParam idParam) {
        return CommonResult.data(financeRechargeOrderService.detail(idParam));
    }

    @Operation(summary = "用户充值（管理员代充）")
    @CommonLog("用户充值")
    @SaCheckPermission("/finance/recharge/adminCreate")
    @PostMapping("/finance/recharge/adminCreate")
    public CommonResult<String> adminCreate(@RequestBody @Valid FinanceRechargeAdminCreateParam createParam) {
        financeRechargeOrderService.adminCreate(createParam);
        return CommonResult.ok();
    }

    @Operation(summary = "标记充值已付（模拟支付到账）")
    @CommonLog("标记充值已付")
    @SaCheckPermission("/finance/recharge/markPaid")
    @PostMapping("/finance/recharge/markPaid")
    public CommonResult<String> markPaid(@RequestBody @Valid FinanceRechargeOrderIdParam idParam) {
        financeRechargeOrderService.markPaid(idParam);
        return CommonResult.ok();
    }
}
