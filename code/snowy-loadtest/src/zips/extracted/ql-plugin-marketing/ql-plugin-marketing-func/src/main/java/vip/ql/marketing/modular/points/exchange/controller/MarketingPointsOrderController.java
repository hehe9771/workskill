/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.exchange.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.exception.CommonException;
import vip.ql.common.pojo.CommonResult;
import vip.ql.order.api.OrderApi;
import vip.ql.order.modular.manage.param.ShopOrderIdParam;
import vip.ql.order.modular.manage.param.ShopOrderPageParam;
import vip.ql.order.modular.manage.param.ShopOrderShipParam;
import vip.ql.order.modular.manage.result.ShopOrderManageDetailResult;
import vip.ql.order.modular.manage.result.ShopOrderManagePageWrapResult;

/**
 * 积分兑换订单（营销后台入口，固定 orderSource=20）
 *
 * @author lyq
 */
@Tag(name = "积分兑换订单")
@RestController
@Validated
public class MarketingPointsOrderController {

    @Resource
    private OrderApi orderApi;

    @Operation(summary = "积分兑换订单分页", description = "固定筛选 orderSource=20（isPointsOrder=Y），经 OrderApi.managePage")
    @SaCheckPermission("/marketing/points/order/page")
    @GetMapping("/marketing/points/order/page")
    public CommonResult<ShopOrderManagePageWrapResult> page(ShopOrderPageParam pageParam) {
        if (pageParam == null) {
            pageParam = new ShopOrderPageParam();
        }
        pageParam.setIsPointsOrder("Y");
        return CommonResult.data(orderApi.managePage(pageParam));
    }

    @Operation(summary = "积分兑换订单详情", description = "经 OrderApi.manageDetail")
    @SaCheckPermission("/marketing/points/order/detail")
    @GetMapping("/marketing/points/order/detail")
    public CommonResult<ShopOrderManageDetailResult> detail(@Valid ShopOrderIdParam idParam) {
        ShopOrderManageDetailResult detail = orderApi.manageDetail(idParam);
        assertPointsOrder(detail);
        return CommonResult.data(detail);
    }

    @Operation(summary = "积分兑换订单发货", description = "经 OrderApi.manageShip")
    @CommonLog("积分兑换订单发货")
    @SaCheckPermission("/marketing/points/order/deliver")
    @PostMapping("/marketing/points/order/deliver")
    public CommonResult<String> deliver(@RequestBody @Valid ShopOrderShipParam shipParam) {
        ShopOrderIdParam idParam = new ShopOrderIdParam();
        idParam.setId(shipParam.getId());
        assertPointsOrder(orderApi.manageDetail(idParam));
        orderApi.manageShip(shipParam);
        return CommonResult.ok();
    }

    private void assertPointsOrder(ShopOrderManageDetailResult detail) {
        if (detail == null || detail.getOrder() == null || !"20".equals(detail.getOrder().getOrderSource())) {
            throw new CommonException("非积分兑换订单");
        }
    }
}
