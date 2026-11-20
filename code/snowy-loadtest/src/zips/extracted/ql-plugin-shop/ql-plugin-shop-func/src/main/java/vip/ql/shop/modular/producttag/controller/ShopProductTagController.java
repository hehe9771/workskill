/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.producttag.controller;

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
import vip.ql.shop.modular.producttag.entity.ShopProductTag;
import vip.ql.shop.modular.producttag.param.ShopProductTagAddParam;
import vip.ql.shop.modular.producttag.param.ShopProductTagEditParam;
import vip.ql.shop.modular.producttag.param.ShopProductTagIdParam;
import vip.ql.shop.modular.producttag.param.ShopProductTagPageParam;
import vip.ql.shop.modular.producttag.service.ShopProductTagService;

import java.util.List;

/**
 * 商品功能标签控制器
 **/
@Tag(name = "商品功能标签控制器")
@RestController
@Validated
public class ShopProductTagController {

    @Resource
    private ShopProductTagService shopProductTagService;

    @Operation(summary = "获取商品功能标签分页")
    @SaCheckPermission("/shop/productTag/page")
    @GetMapping("/shop/productTag/page")
    public CommonResult<Page<ShopProductTag>> page(ShopProductTagPageParam pageParam) {
        return CommonResult.data(shopProductTagService.page(pageParam));
    }

    @Operation(summary = "添加商品功能标签")
    @CommonLog("添加商品功能标签")
    @SaCheckPermission("/shop/productTag/add")
    @PostMapping("/shop/productTag/add")
    public CommonResult<String> add(@RequestBody @Valid ShopProductTagAddParam addParam) {
        shopProductTagService.add(addParam);
        return CommonResult.ok();
    }

    @Operation(summary = "编辑商品功能标签")
    @CommonLog("编辑商品功能标签")
    @SaCheckPermission("/shop/productTag/edit")
    @PostMapping("/shop/productTag/edit")
    public CommonResult<String> edit(@RequestBody @Valid ShopProductTagEditParam editParam) {
        shopProductTagService.edit(editParam);
        return CommonResult.ok();
    }

    @Operation(summary = "删除商品功能标签")
    @CommonLog("删除商品功能标签")
    @SaCheckPermission("/shop/productTag/delete")
    @PostMapping("/shop/productTag/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                               List<ShopProductTagIdParam> idParamList) {
        shopProductTagService.delete(idParamList);
        return CommonResult.ok();
    }

    @Operation(summary = "获取商品功能标签详情")
    @SaCheckPermission("/shop/productTag/detail")
    @GetMapping("/shop/productTag/detail")
    public CommonResult<ShopProductTag> detail(@Valid ShopProductTagIdParam idParam) {
        return CommonResult.data(shopProductTagService.detail(idParam));
    }
}
