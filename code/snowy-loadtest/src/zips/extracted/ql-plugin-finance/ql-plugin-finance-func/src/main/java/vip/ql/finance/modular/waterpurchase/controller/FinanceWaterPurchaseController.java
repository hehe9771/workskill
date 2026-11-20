/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.waterpurchase.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.util.StrUtil;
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
import vip.ql.auth.core.util.StpLoginUserUtil;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.finance.modular.waterpurchase.param.FinanceWaterPurchaseBatchFillFreightParam;
import vip.ql.finance.modular.waterpurchase.param.FinanceWaterPurchaseBatchSettleParam;
import vip.ql.finance.modular.waterpurchase.param.FinanceWaterPurchaseFillFreightParam;
import vip.ql.finance.modular.waterpurchase.param.FinanceWaterPurchaseSettleParam;
import vip.ql.finance.modular.waterpurchase.service.FinanceWaterPurchaseService;
import vip.ql.logistics.modular.purchaseorder.entity.LogisticsPurchaseOrder;
import vip.ql.logistics.modular.purchaseorder.param.LogisticsPurchaseOrderPageParam;

import java.io.IOException;

/**
 * 财务水采购订单
 *
 * @author lyq
 */
@Tag(name = "财务水采购订单")
@RestController
@Validated
public class FinanceWaterPurchaseController {

    @Resource
    private FinanceWaterPurchaseService financeWaterPurchaseService;

    @Operation(summary = "财务水采购订单分页")
    @SaCheckPermission("/finance/waterPurchase/page")
    @GetMapping("/finance/waterPurchase/page")
    public CommonResult<Page<LogisticsPurchaseOrder>> page(LogisticsPurchaseOrderPageParam pageParam) {
        return CommonResult.data(financeWaterPurchaseService.page(pageParam));
    }

    @Operation(summary = "填写运费")
    @CommonLog("财务填写水采购运费")
    @SaCheckPermission("/finance/waterPurchase/fillFreight")
    @PostMapping("/finance/waterPurchase/fillFreight")
    public CommonResult<String> fillFreight(@RequestBody @Valid FinanceWaterPurchaseFillFreightParam param) {
        financeWaterPurchaseService.fillFreight(param);
        return CommonResult.ok();
    }

    @Operation(summary = "结算运费")
    @CommonLog("财务结算水采购运费")
    @SaCheckPermission("/finance/waterPurchase/settleFreight")
    @PostMapping("/finance/waterPurchase/settleFreight")
    public CommonResult<String> settleFreight(@RequestBody @Valid FinanceWaterPurchaseSettleParam param) {
        String operatorName = StpLoginUserUtil.getLoginUser().getName();
        if (StrUtil.isBlank(operatorName)) {
            operatorName = StpLoginUserUtil.getLoginUser().getAccount();
        }
        financeWaterPurchaseService.settleFreight(operatorName, param);
        return CommonResult.ok();
    }

    @Operation(summary = "批量填写运费")
    @CommonLog("财务批量填写水采购运费")
    @SaCheckPermission("/finance/waterPurchase/fillFreight")
    @PostMapping("/finance/waterPurchase/batchFillFreight")
    public CommonResult<String> batchFillFreight(@RequestBody @Valid FinanceWaterPurchaseBatchFillFreightParam param) {
        financeWaterPurchaseService.batchFillFreight(param);
        return CommonResult.ok();
    }

    @Operation(summary = "批量结算运费")
    @CommonLog("财务批量结算水采购运费")
    @SaCheckPermission("/finance/waterPurchase/settleFreight")
    @PostMapping("/finance/waterPurchase/batchSettleFreight")
    public CommonResult<String> batchSettleFreight(@RequestBody @Valid FinanceWaterPurchaseBatchSettleParam param) {
        String operatorName = StpLoginUserUtil.getLoginUser().getName();
        if (StrUtil.isBlank(operatorName)) {
            operatorName = StpLoginUserUtil.getLoginUser().getAccount();
        }
        financeWaterPurchaseService.batchSettleFreight(operatorName, param);
        return CommonResult.ok();
    }

    @Operation(summary = "导出水采购订单")
    @CommonLog("导出财务水采购订单")
    @SaCheckPermission("/finance/waterPurchase/export")
    @PostMapping(value = "/finance/waterPurchase/export", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void export(@RequestBody LogisticsPurchaseOrderPageParam pageParam, HttpServletResponse response) throws IOException {
        financeWaterPurchaseService.export(pageParam, response);
    }
}
