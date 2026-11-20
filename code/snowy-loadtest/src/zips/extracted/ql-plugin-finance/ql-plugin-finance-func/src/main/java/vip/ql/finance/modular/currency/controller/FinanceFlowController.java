/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.pojo.CommonResult;
import vip.ql.finance.modular.currency.entity.FinanceCurrencyTradeFlow;
import vip.ql.finance.modular.currency.param.FinanceCurrencyFlowPageParam;
import vip.ql.finance.modular.currency.result.FinanceTraceOrderResult;
import vip.ql.finance.modular.currency.result.FinanceTraceUserResult;
import vip.ql.finance.modular.currency.service.FinanceCurrencyTradeFlowService;
import vip.ql.finance.modular.currency.service.FinanceTraceService;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.api.MemberWalletApi;
import vip.ql.member.api.result.MemberBalanceLogPageView;
import vip.ql.member.api.result.MemberBalanceLogView;
import vip.ql.member.modular.balance.param.MemberBalanceLogPageParam;
import io.swagger.v3.oas.annotations.Parameter;

/**
 * 财务流水B端控制器
 *
 * @author lyq
 */
@Tag(name = "财务流水B端控制器")
@RestController
@Validated
public class FinanceFlowController {

    @Resource
    private FinanceCurrencyTradeFlowService financeCurrencyTradeFlowService;

    @Resource
    private MemberWalletApi memberWalletApi;

    @Resource
    private MemberProfileApi memberProfileApi;

    @Resource
    private FinanceTraceService financeTraceService;

    @Operation(summary = "货币交易流水分页")
    @SaCheckPermission("/finance/currency/flow/page")
    @GetMapping("/finance/currency/flow/page")
    public CommonResult<Page<FinanceCurrencyTradeFlow>> currencyFlowPage(FinanceCurrencyFlowPageParam pageParam) {
        return CommonResult.data(financeCurrencyTradeFlowService.adminPage(pageParam));
    }

    @Operation(summary = "余额流水分页")
    @SaCheckPermission("/finance/balanceLog/page")
    @GetMapping("/finance/balanceLog/page")
    public CommonResult<Page<MemberBalanceLogView>> balanceLogPage(MemberBalanceLogPageParam pageParam) {
        if (pageParam == null) {
            pageParam = new MemberBalanceLogPageParam();
        }
        Page<?> requestPage = CommonPageRequest.defaultPage();
        pageParam.setCurrent(requestPage.getCurrent());
        pageParam.setSize(requestPage.getSize());
        MemberBalanceLogPageView source = memberWalletApi.pageBalanceLog(pageParam);
        Page<MemberBalanceLogView> result = new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        result.setRecords(source.getRecords() == null ? java.util.List.of() : source.getRecords());
        return CommonResult.data(result);
    }

    @Operation(summary = "用户维度资金溯源")
    @SaCheckPermission("/finance/trace/user")
    @GetMapping("/finance/trace/user")
    public CommonResult<FinanceTraceUserResult> traceByUser(
            @Parameter(description = "用户ID / 用户编号(CID) / 昵称") String keyword) {
        return CommonResult.data(financeTraceService.traceByUser(keyword));
    }

    @Operation(summary = "订单维度资金溯源")
    @SaCheckPermission("/finance/trace/order")
    @GetMapping("/finance/trace/order")
    public CommonResult<FinanceTraceOrderResult> traceByOrder(
            @Parameter(description = "订单号 或 订单ID") String orderKeyword) {
        return CommonResult.data(financeTraceService.traceByOrder(orderKeyword));
    }
}
