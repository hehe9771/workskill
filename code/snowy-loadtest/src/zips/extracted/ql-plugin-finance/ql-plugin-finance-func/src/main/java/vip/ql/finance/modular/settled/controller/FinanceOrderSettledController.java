/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.settled.controller;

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
import vip.ql.finance.modular.settled.entity.FinanceOrderSettled;
import vip.ql.finance.modular.settled.entity.FinanceSettleBatch;
import vip.ql.finance.modular.settled.param.FinanceOrderSettledIdParam;
import vip.ql.finance.modular.settled.param.FinanceOrderSettledPageParam;
import vip.ql.finance.modular.settled.param.FinanceSettleBatchPageParam;
import vip.ql.finance.modular.settled.result.FinanceSupplierSettleSummaryResult;
import vip.ql.finance.modular.settled.service.FinanceOrderSettledService;
import vip.ql.finance.modular.settled.service.FinanceSettleBatchService;

import java.io.IOException;

/**
 * 订单结算记录控制器
 * @author lyq
 */
@Tag(name = "订单结算记录控制器")
@RestController
@Validated
public class FinanceOrderSettledController {

    @Resource
    private FinanceOrderSettledService financeOrderSettledService;

    @Resource
    private FinanceSettleBatchService financeSettleBatchService;

    @Operation(summary = "供应商结算概览统计")
    @SaCheckPermission("/finance/settled/summary")
    @GetMapping("/finance/settled/summary")
    public CommonResult<FinanceSupplierSettleSummaryResult> summary() {
        return CommonResult.data(financeOrderSettledService.summary());
    }

    @Operation(summary = "结算批次分页")
    @SaCheckPermission("/finance/settled/batchPage")
    @GetMapping("/finance/settled/batchPage")
    public CommonResult<Page<FinanceSettleBatch>> batchPage(FinanceSettleBatchPageParam pageParam) {
        return CommonResult.data(financeSettleBatchService.page(pageParam));
    }

    @Operation(summary = "导出结算批次")
    @CommonLog("导出财务结算批次")
    @SaCheckPermission("/finance/settled/batchExport")
    @PostMapping(value = "/finance/settled/batchExport", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void batchExport(@RequestBody FinanceSettleBatchPageParam pageParam, HttpServletResponse response) throws IOException {
        financeSettleBatchService.export(pageParam, response);
    }

    @Operation(summary = "结算记录分页")
    @SaCheckPermission("/finance/settled/page")
    @GetMapping("/finance/settled/page")
    public CommonResult<Page<FinanceOrderSettled>> page(FinanceOrderSettledPageParam pageParam) {
        return CommonResult.data(financeOrderSettledService.page(pageParam));
    }

    @Operation(summary = "导出结算记录")
    @CommonLog("导出财务结算记录")
    @SaCheckPermission("/finance/settled/export")
    @PostMapping(value = "/finance/settled/export", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void export(@RequestBody FinanceOrderSettledPageParam pageParam, HttpServletResponse response) throws IOException {
        financeOrderSettledService.export(pageParam, response);
    }

    @Operation(summary = "结算记录详情")
    @SaCheckPermission("/finance/settled/detail")
    @GetMapping("/finance/settled/detail")
    public CommonResult<FinanceOrderSettled> detail(@Valid FinanceOrderSettledIdParam idParam) {
        return CommonResult.data(financeOrderSettledService.detail(idParam));
    }
}
