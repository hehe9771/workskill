/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.pojo.CommonResult;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.param.ShopProductIdParam;
import vip.ql.shop.modular.product.param.ShopProductPageParam;
import vip.ql.shop.modular.product.result.ShopProductClientResult;
import vip.ql.shop.modular.product.service.ShopProductService;

/**
 * C端商品控制器（无需登录）
 * @author lyq
 */
@Tag(name = "C端商品控制器")
@RestController
@Validated
public class ShopProductClientController {

    @Resource
    private ShopProductService shopProductService;

    @Operation(summary = "C端商品分页")
    @GetMapping("/shop/product/clientPage")
    public CommonResult<Page<ShopProductClientResult>> clientPage(ShopProductPageParam shopProductPageParam) {
        return CommonResult.data(toClientPage(shopProductService.clientPage(shopProductPageParam)));
    }

    @Operation(summary = "C端商品详情")
    @GetMapping("/shop/product/clientDetail")
    public CommonResult<ShopProductClientResult> clientDetail(@Valid ShopProductIdParam shopProductIdParam) {
        return CommonResult.data(ShopProductClientResult.from(shopProductService.clientDetail(shopProductIdParam)));
    }

    @Operation(summary = "C端热门体验专区")
    @GetMapping("/shop/product/client/hotExperience")
    public CommonResult<Page<ShopProductClientResult>> clientHotExperience(ShopProductPageParam shopProductPageParam) {
        return CommonResult.data(toClientPage(shopProductService.clientHotExperience(shopProductPageParam)));
    }

    private Page<ShopProductClientResult> toClientPage(Page<ShopProduct> source) {
        Page<ShopProductClientResult> result = new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        result.setRecords(source.getRecords().stream().map(ShopProductClientResult::from).toList());
        return result;
    }
}
