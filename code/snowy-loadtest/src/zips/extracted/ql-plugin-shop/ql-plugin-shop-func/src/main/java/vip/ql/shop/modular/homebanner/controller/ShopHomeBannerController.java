/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.homebanner.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.shop.modular.homebanner.entity.ShopHomeBanner;
import vip.ql.shop.modular.homebanner.param.ShopHomeBannerAddParam;
import vip.ql.shop.modular.homebanner.param.ShopHomeBannerEditParam;
import vip.ql.shop.modular.homebanner.param.ShopHomeBannerIdParam;
import vip.ql.shop.modular.homebanner.param.ShopHomeBannerPageParam;
import vip.ql.shop.modular.homebanner.service.ShopHomeBannerService;

import java.util.List;

/**
 * 商城首页轮播
 */
@Tag(name = "商城首页轮播")
@RestController
@Validated
public class ShopHomeBannerController {

    @Resource
    private ShopHomeBannerService shopHomeBannerService;

    @Operation(summary = "首页轮播分页")
    @SaCheckPermission("/shop/homeBanner/page")
    @GetMapping("/shop/homeBanner/page")
    public CommonResult<Page<ShopHomeBanner>> page(ShopHomeBannerPageParam pageParam) {
        return CommonResult.data(shopHomeBannerService.page(pageParam));
    }

    @Operation(summary = "新增首页轮播")
    @CommonLog("新增首页轮播")
    @SaCheckPermission("/shop/homeBanner/add")
    @PostMapping("/shop/homeBanner/add")
    public CommonResult<String> add(@RequestBody @Valid ShopHomeBannerAddParam addParam) {
        shopHomeBannerService.add(addParam);
        return CommonResult.ok();
    }

    @Operation(summary = "编辑首页轮播")
    @CommonLog("编辑首页轮播")
    @SaCheckPermission("/shop/homeBanner/edit")
    @PostMapping("/shop/homeBanner/edit")
    public CommonResult<String> edit(@RequestBody @Valid ShopHomeBannerEditParam editParam) {
        shopHomeBannerService.edit(editParam);
        return CommonResult.ok();
    }

    @Operation(summary = "删除首页轮播")
    @CommonLog("删除首页轮播")
    @SaCheckPermission("/shop/homeBanner/delete")
    @PostMapping("/shop/homeBanner/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空") List<ShopHomeBannerIdParam> idParamList) {
        shopHomeBannerService.delete(idParamList);
        return CommonResult.ok();
    }

    @Operation(summary = "首页轮播详情")
    @SaCheckPermission("/shop/homeBanner/detail")
    @GetMapping("/shop/homeBanner/detail")
    public CommonResult<ShopHomeBanner> detail(@Valid ShopHomeBannerIdParam idParam) {
        return CommonResult.data(shopHomeBannerService.detail(idParam));
    }
}
