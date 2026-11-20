/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.physicalcoupon.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.auth.core.annotation.SaClientCheckLogin;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.shop.modular.physicalcoupon.entity.ShopPhysicalCouponHolding;
import vip.ql.shop.modular.physicalcoupon.entity.ShopPhysicalCouponRedeem;
import vip.ql.shop.modular.physicalcoupon.param.ShopPhysicalCouponRedeemParam;
import vip.ql.shop.modular.physicalcoupon.param.ShopPhysicalCouponTransferParam;
import vip.ql.shop.modular.physicalcoupon.param.ShopPhysicalCouponTransferShareAcceptParam;
import vip.ql.shop.modular.physicalcoupon.param.ShopPhysicalCouponTransferShareCancelParam;
import vip.ql.shop.modular.physicalcoupon.param.ShopPhysicalCouponTransferShareCreateParam;
import vip.ql.shop.modular.physicalcoupon.result.ShopPhysicalCouponProductResult;
import vip.ql.shop.modular.physicalcoupon.result.ShopPhysicalCouponTransferShareCreateResult;
import vip.ql.shop.modular.physicalcoupon.result.ShopPhysicalCouponTransferSharePreviewResult;
import vip.ql.shop.modular.physicalcoupon.result.ShopPhysicalCouponTransferShareQrcodeResult;
import vip.ql.shop.modular.physicalcoupon.service.ShopPhysicalCouponService;

import java.util.List;

/**
 * C端/门户实物券：持仓、转赠、核销
 * @author lyq
 */
@Tag(name = "C端实物券控制器")
@RestController
@Validated
public class ShopPhysicalCouponClientController {

    @Resource
    private ShopPhysicalCouponService shopPhysicalCouponService;

    @Operation(summary = "我的实物券持仓")
    @SaClientCheckLogin
    @GetMapping("/shop/physicalcoupon/client/myHoldings")
    public CommonResult<List<ShopPhysicalCouponHolding>> myHoldings() {
        return CommonResult.data(shopPhysicalCouponService.myHoldings(StpClientUtil.getLoginIdAsLong()));
    }

    @Operation(summary = "可购实物套餐商品")
    @SaClientCheckLogin
    @GetMapping("/shop/physicalcoupon/client/products")
    public CommonResult<List<ShopPhysicalCouponProductResult>> products() {
        return CommonResult.data(shopPhysicalCouponService.listProducts(StpClientUtil.getLoginIdAsLong()));
    }

    @Operation(summary = "转赠实物券")
    @CommonLog("转赠实物券")
    @SaClientCheckLogin
    @PostMapping("/shop/physicalcoupon/client/transfer")
    public CommonResult<String> transfer(@RequestBody @Valid ShopPhysicalCouponTransferParam param) {
        shopPhysicalCouponService.transfer(StpClientUtil.getLoginIdAsLong(), param);
        return CommonResult.ok();
    }

    @Operation(summary = "创建实物券转赠分享码")
    @CommonLog("创建实物券转赠分享码")
    @SaClientCheckLogin
    @PostMapping("/shop/physicalcoupon/client/transferShare")
    public CommonResult<ShopPhysicalCouponTransferShareCreateResult> createTransferShare(
            @RequestBody @Valid ShopPhysicalCouponTransferShareCreateParam param) {
        return CommonResult.data(shopPhysicalCouponService.createTransferShare(
                StpClientUtil.getLoginIdAsLong(), param));
    }

    @Operation(summary = "预览实物券转赠码")
    @GetMapping("/shop/physicalcoupon/client/transferShare/preview")
    public CommonResult<ShopPhysicalCouponTransferSharePreviewResult> previewTransferShare(
            @RequestParam String code) {
        return CommonResult.data(shopPhysicalCouponService.previewTransferShare(code));
    }

    @Operation(summary = "接受实物券转赠")
    @CommonLog("接受实物券转赠")
    @SaClientCheckLogin
    @PostMapping("/shop/physicalcoupon/client/transferShare/accept")
    public CommonResult<String> acceptTransferShare(
            @RequestBody @Valid ShopPhysicalCouponTransferShareAcceptParam param) {
        shopPhysicalCouponService.acceptTransferShare(StpClientUtil.getLoginIdAsLong(), param.getShareCode());
        return CommonResult.ok();
    }

    @Operation(summary = "撤销实物券转赠码")
    @CommonLog("撤销实物券转赠码")
    @SaClientCheckLogin
    @PostMapping("/shop/physicalcoupon/client/transferShare/cancel")
    public CommonResult<String> cancelTransferShare(
            @RequestBody @Valid ShopPhysicalCouponTransferShareCancelParam param) {
        shopPhysicalCouponService.cancelTransferShare(StpClientUtil.getLoginIdAsLong(), param.getShareCode());
        return CommonResult.ok();
    }

    @Operation(summary = "实物券转赠二维码")
    @SaClientCheckLogin
    @GetMapping("/shop/physicalcoupon/client/transferShare/qrcode")
    public CommonResult<ShopPhysicalCouponTransferShareQrcodeResult> qrcodeTransferShare(
            @RequestParam String shareCode) {
        return CommonResult.data(shopPhysicalCouponService.qrcodeTransferShare(
                StpClientUtil.getLoginIdAsLong(), shareCode));
    }

    @Operation(summary = "盟主/服务商核销实物券")
    @CommonLog("核销实物券")
    @SaClientCheckLogin
    @PostMapping("/shop/physicalcoupon/client/redeem")
    public CommonResult<ShopPhysicalCouponRedeem> redeem(@RequestBody @Valid ShopPhysicalCouponRedeemParam param) {
        return CommonResult.data(shopPhysicalCouponService.redeem(StpClientUtil.getLoginIdAsLong(), param));
    }
}
