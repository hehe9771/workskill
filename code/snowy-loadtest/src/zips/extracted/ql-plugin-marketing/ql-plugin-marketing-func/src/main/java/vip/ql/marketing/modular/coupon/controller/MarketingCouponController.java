/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.coupon.controller;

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
import vip.ql.marketing.modular.coupon.entity.MarketingCoupon;
import vip.ql.marketing.modular.coupon.entity.MarketingCouponUser;
import vip.ql.marketing.modular.coupon.param.*;
import vip.ql.marketing.modular.coupon.result.MarketingCouponCalcResult;
import vip.ql.marketing.modular.coupon.service.MarketingCouponService;

import java.util.List;

/**
 * 优惠券控制器
 *
 * @author lyq
 **/
@Tag(name = "优惠券控制器")
@RestController
@Validated
public class MarketingCouponController {

    @Resource
    private MarketingCouponService marketingCouponService;

    @Operation(summary = "获取优惠券分页")
    @SaCheckPermission("/marketing/coupon/page")
    @GetMapping("/marketing/coupon/page")
    public CommonResult<Page<MarketingCoupon>> page(MarketingCouponPageParam param) {
        return CommonResult.data(marketingCouponService.page(param));
    }

    @Operation(summary = "添加优惠券")
    @CommonLog("添加优惠券")
    @SaCheckPermission("/marketing/coupon/add")
    @PostMapping("/marketing/coupon/add")
    public CommonResult<String> add(@RequestBody @Valid MarketingCouponAddParam param) {
        marketingCouponService.add(param);
        return CommonResult.ok();
    }

    @Operation(summary = "编辑优惠券")
    @CommonLog("编辑优惠券")
    @SaCheckPermission("/marketing/coupon/edit")
    @PostMapping("/marketing/coupon/edit")
    public CommonResult<String> edit(@RequestBody @Valid MarketingCouponEditParam param) {
        marketingCouponService.edit(param);
        return CommonResult.ok();
    }

    @Operation(summary = "删除优惠券")
    @CommonLog("删除优惠券")
    @SaCheckPermission("/marketing/coupon/delete")
    @PostMapping("/marketing/coupon/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                       List<MarketingCouponIdParam> paramList) {
        marketingCouponService.delete(paramList);
        return CommonResult.ok();
    }

    @Operation(summary = "获取优惠券详情")
    @SaCheckPermission("/marketing/coupon/detail")
    @GetMapping("/marketing/coupon/detail")
    public CommonResult<MarketingCoupon> detail(@Valid MarketingCouponIdParam param) {
        return CommonResult.data(marketingCouponService.detail(param));
    }

    @Operation(summary = "复制优惠券")
    @CommonLog("复制优惠券")
    @SaCheckPermission("/marketing/coupon/copy")
    @PostMapping("/marketing/coupon/copy")
    public CommonResult<String> copy(@RequestBody @Valid MarketingCouponIdParam param) {
        marketingCouponService.copy(param);
        return CommonResult.ok();
    }

    @Operation(summary = "修改优惠券状态")
    @CommonLog("修改优惠券状态")
    @SaCheckPermission("/marketing/coupon/changeStatus")
    @PostMapping("/marketing/coupon/changeStatus")
    public CommonResult<String> changeStatus(@RequestBody @Valid MarketingCouponChangeStatusParam param) {
        marketingCouponService.changeStatus(param);
        return CommonResult.ok();
    }

    @Operation(summary = "领取记录分页")
    @SaCheckPermission("/marketing/coupon/receiveRecordPage")
    @GetMapping("/marketing/coupon/receiveRecordPage")
    public CommonResult<Page<MarketingCouponUser>> receiveRecordPage(@Valid MarketingCouponReceiveRecordPageParam param) {
        return CommonResult.data(marketingCouponService.receiveRecordPage(param));
    }

    @Operation(summary = "后台赠送优惠券")
    @CommonLog("后台赠送优惠券")
    @SaCheckPermission("/marketing/coupon/grant")
    @PostMapping("/marketing/coupon/grant")
    public CommonResult<String> grant(@RequestBody @Valid MarketingCouponGrantParam param) {
        marketingCouponService.grant(param);
        return CommonResult.ok();
    }

    @Operation(summary = "计算下单优惠券抵扣")
    @SaCheckPermission("/marketing/coupon/calcOrderDiscount")
    @PostMapping("/marketing/coupon/calcOrderDiscount")
    public CommonResult<MarketingCouponCalcResult> calcOrderDiscount(@RequestBody @Valid MarketingCouponCalcOrderParam param) {
        return CommonResult.data(marketingCouponService.calcOrderDiscount(param));
    }

    @Operation(summary = "使用优惠券")
    @CommonLog("使用优惠券")
    @SaCheckPermission("/marketing/coupon/useCoupon")
    @PostMapping("/marketing/coupon/useCoupon")
    public CommonResult<MarketingCouponCalcResult> useCoupon(@RequestBody @Valid MarketingCouponUseParam param) {
        return CommonResult.data(marketingCouponService.useCoupon(param));
    }
}
