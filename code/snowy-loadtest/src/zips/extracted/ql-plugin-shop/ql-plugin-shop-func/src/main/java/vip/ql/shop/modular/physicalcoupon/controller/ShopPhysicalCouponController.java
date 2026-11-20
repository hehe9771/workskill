/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.physicalcoupon.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.shop.modular.physicalcoupon.entity.ShopPhysicalCouponHolding;
import vip.ql.shop.modular.physicalcoupon.entity.ShopPhysicalCouponRedeem;
import vip.ql.shop.modular.physicalcoupon.entity.ShopPhysicalCouponTemplate;
import vip.ql.shop.modular.physicalcoupon.param.*;
import vip.ql.shop.modular.physicalcoupon.service.ShopPhysicalCouponService;

import java.util.List;

/**
 * 实物券管理端控制器
 * @author lyq
 */
@Tag(name = "实物券管理控制器")
@RestController
@Validated
public class ShopPhysicalCouponController {

    @Resource
    private ShopPhysicalCouponService shopPhysicalCouponService;

    @Operation(summary = "实物券模板分页")
    @SaCheckPermission("/shop/physicalcoupon/page")
    @GetMapping("/shop/physicalcoupon/page")
    public CommonResult<Page<ShopPhysicalCouponTemplate>> page(ShopPhysicalCouponTemplatePageParam param) {
        return CommonResult.data(shopPhysicalCouponService.page(param));
    }

    @Operation(summary = "新增实物券模板")
    @CommonLog("新增实物券模板")
    @SaCheckPermission("/shop/physicalcoupon/add")
    @PostMapping("/shop/physicalcoupon/add")
    public CommonResult<String> add(@RequestBody @Valid ShopPhysicalCouponTemplateAddParam param) {
        shopPhysicalCouponService.add(param);
        return CommonResult.ok();
    }

    @Operation(summary = "编辑实物券模板")
    @CommonLog("编辑实物券模板")
    @SaCheckPermission("/shop/physicalcoupon/edit")
    @PostMapping("/shop/physicalcoupon/edit")
    public CommonResult<String> edit(@RequestBody @Valid ShopPhysicalCouponTemplateEditParam param) {
        shopPhysicalCouponService.edit(param);
        return CommonResult.ok();
    }

    @Operation(summary = "删除实物券模板")
    @CommonLog("删除实物券模板")
    @SaCheckPermission("/shop/physicalcoupon/delete")
    @PostMapping("/shop/physicalcoupon/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                       List<ShopPhysicalCouponTemplateIdParam> idParamList) {
        shopPhysicalCouponService.delete(idParamList);
        return CommonResult.ok();
    }

    @Operation(summary = "实物券模板详情")
    @SaCheckPermission("/shop/physicalcoupon/detail")
    @GetMapping("/shop/physicalcoupon/detail")
    public CommonResult<ShopPhysicalCouponTemplate> detail(@Valid ShopPhysicalCouponTemplateIdParam param) {
        return CommonResult.data(shopPhysicalCouponService.detail(param));
    }

    @Operation(summary = "实物券持仓分页")
    @SaCheckPermission("/shop/physicalcoupon/holding/page")
    @GetMapping("/shop/physicalcoupon/holding/page")
    public CommonResult<Page<ShopPhysicalCouponHolding>> holdingPage(ShopPhysicalCouponHoldingPageParam param) {
        return CommonResult.data(shopPhysicalCouponService.holdingPage(param));
    }

    @Operation(summary = "实物券核销单分页")
    @SaCheckPermission("/shop/physicalcoupon/redeem/page")
    @GetMapping("/shop/physicalcoupon/redeem/page")
    public CommonResult<Page<ShopPhysicalCouponRedeem>> redeemPage(ShopPhysicalCouponRedeemPageParam param) {
        return CommonResult.data(shopPhysicalCouponService.redeemPage(param));
    }
}
