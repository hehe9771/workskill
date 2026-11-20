/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.github.xiaoymin.knife4j.annotations.ApiSupport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.entity.PayOrderDetails;
import vip.ql.pay.modular.order.entity.PayOrderRefund;
import vip.ql.pay.modular.order.param.PayOrderIdParam;
import vip.ql.pay.modular.order.param.PayOrderPageParam;
import vip.ql.pay.modular.order.param.PayOrderRefundParam;
import vip.ql.pay.modular.order.service.PayOrderDetailsService;
import vip.ql.pay.modular.order.service.PayOrderService;

import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;

/**
 * 订单控制器
 *
 * @author xuyuxiang
 **/
@Tag(name = "订单控制器")
@RestController
@Validated
public class PayOrderController {

    @Resource
    private PayOrderService payOrderService;

    @Resource
    private PayOrderDetailsService payOrderDetailsService;

    /**
     * 获取订单分页
     *
     * @author xuyuxiang
     * @date 2026/8/13 14:00
     */
    @Operation(summary = "获取订单分页")
    @GetMapping("/pay/order/page")
    public CommonResult<Page<PayOrder>> page(PayOrderPageParam payOrderPageParam) {
        return CommonResult.data(payOrderService.page(payOrderPageParam));
    }

    /**
     * 导出支付订单
     *
     * @author lyq
     * @date 2026/10/12 10:30
     */
    @Operation(summary = "导出支付订单")
    @CommonLog("导出支付订单")
    @SaCheckPermission("/pay/order/export")
    @PostMapping(value = "/pay/order/export", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void export(@RequestBody PayOrderPageParam payOrderPageParam, HttpServletResponse response) throws IOException {
        payOrderService.export(payOrderPageParam, response);
    }

    /**
     * 获取订单明细列表
     *
     * @author xuyuxiang
     * @date 2026/7/25 9:51
     */
    @Operation(summary = "获取订单明细列表")
    @GetMapping("/pay/order/detailsList")
    public CommonResult<List<PayOrderDetails>> detailsList(@Valid PayOrderIdParam payOrderIdParam) {
        return CommonResult.data(payOrderDetailsService.orderDetailsList(payOrderIdParam.getId()));
    }

    /**
     * 获取退款列表
     *
     * @author xuyuxiang
     * @date 2026/7/12 9:36
     */
    @Operation(summary = "获取退款列表")
    @GetMapping("/pay/order/refundList")
    public CommonResult<List<PayOrderRefund>> refundList(@Valid PayOrderIdParam payOrderIdParam) {
        return CommonResult.data(payOrderService.refundList(payOrderIdParam));
    }

    /**
     * 执行退款
     *
     * @author xuyuxiang
     * @date 2026/8/9 18:12
     */
    @Operation(summary = "执行退款")
    @PostMapping("/pay/order/doRefund")
    public CommonResult<String> doRefund(@RequestBody @Valid PayOrderRefundParam payOrderRefundParam) {
        payOrderService.doRefund(payOrderRefundParam);
        return CommonResult.ok();
    }

    /**
     * 删除订单
     *
     * @author xuyuxiang
     * @date 2026/7/16 10:36
     */
    @Operation(summary = "删除订单")
    @CommonLog("删除订单")
    @PostMapping("/pay/order/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                       List<PayOrderIdParam> payOrderIdParamList) {
        payOrderService.delete(payOrderIdParamList);
        return CommonResult.ok();
    }

    /**
     * 同步订单
     *
     * @author xuyuxiang
     * @date 2026/7/23 17:24
     */
    @Operation(summary = "同步订单")
    @CommonLog("同步订单")
    @PostMapping("/pay/order/sync")
    public CommonResult<String> sync(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                     List<PayOrderIdParam> payOrderIdParamList) {
        payOrderService.sync(payOrderIdParamList);
        return CommonResult.ok();
    }

    /**
     * 关闭订单
     *
     * @author xuyuxiang
     * @date 2026/6/23 12:54
     */
    @Operation(summary = "关闭订单")
    @CommonLog("关闭订单")
    @PostMapping("/pay/order/close")
    public CommonResult<String> close(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                      List<PayOrderIdParam> payOrderIdParamList) {
        payOrderService.close(payOrderIdParamList);
        return CommonResult.ok();
    }
}
