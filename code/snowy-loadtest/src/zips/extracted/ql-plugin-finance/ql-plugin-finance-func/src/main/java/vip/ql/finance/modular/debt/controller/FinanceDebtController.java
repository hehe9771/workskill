/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.debt.controller;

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
import vip.ql.finance.modular.debt.entity.FinanceDebt;
import vip.ql.finance.modular.debt.param.FinanceDebtPageParam;
import vip.ql.finance.modular.debt.param.FinanceDebtWriteOffParam;
import vip.ql.finance.modular.debt.service.FinanceDebtService;

import java.io.IOException;

/**
 * 财务欠款B端控制器
 * @author lyq
 */
@Tag(name = "财务欠款B端控制器")
@RestController
@Validated
public class FinanceDebtController {

    @Resource
    private FinanceDebtService financeDebtService;

    @Operation(summary = "欠款分页")
    @SaCheckPermission("/finance/debt/page")
    @GetMapping("/finance/debt/page")
    public CommonResult<Page<FinanceDebt>> page(FinanceDebtPageParam pageParam) {
        return CommonResult.data(financeDebtService.page(pageParam));
    }

    @Operation(summary = "导出欠款记录")
    @CommonLog("导出财务欠款记录")
    @SaCheckPermission("/finance/debt/export")
    @PostMapping(value = "/finance/debt/export", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void export(@RequestBody FinanceDebtPageParam pageParam, HttpServletResponse response) throws IOException {
        financeDebtService.export(pageParam, response);
    }

    @Operation(summary = "核销欠款")
    @CommonLog("核销欠款")
    @SaCheckPermission("/finance/debt/writeOff")
    @PostMapping("/finance/debt/writeOff")
    public CommonResult<String> writeOff(@RequestBody @Valid FinanceDebtWriteOffParam param) {
        financeDebtService.writeOff(param);
        return CommonResult.ok();
    }
}
