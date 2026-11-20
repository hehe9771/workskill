/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.homenav.controller;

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
import vip.ql.shop.modular.homenav.entity.ShopHomeNav;
import vip.ql.shop.modular.homenav.param.ShopHomeNavAddParam;
import vip.ql.shop.modular.homenav.param.ShopHomeNavEditParam;
import vip.ql.shop.modular.homenav.param.ShopHomeNavIdParam;
import vip.ql.shop.modular.homenav.param.ShopHomeNavPageParam;
import vip.ql.shop.modular.homenav.service.ShopHomeNavService;

import java.util.List;

/**
 * 商城首页导航
 */
@Tag(name = "商城首页导航")
@RestController
@Validated
public class ShopHomeNavController {

    @Resource
    private ShopHomeNavService shopHomeNavService;

    @Operation(summary = "首页导航分页")
    @SaCheckPermission("/shop/homeNav/page")
    @GetMapping("/shop/homeNav/page")
    public CommonResult<Page<ShopHomeNav>> page(ShopHomeNavPageParam pageParam) {
        return CommonResult.data(shopHomeNavService.page(pageParam));
    }

    @Operation(summary = "新增首页导航")
    @CommonLog("新增首页导航")
    @SaCheckPermission("/shop/homeNav/add")
    @PostMapping("/shop/homeNav/add")
    public CommonResult<String> add(@RequestBody @Valid ShopHomeNavAddParam addParam) {
        shopHomeNavService.add(addParam);
        return CommonResult.ok();
    }

    @Operation(summary = "编辑首页导航")
    @CommonLog("编辑首页导航")
    @SaCheckPermission("/shop/homeNav/edit")
    @PostMapping("/shop/homeNav/edit")
    public CommonResult<String> edit(@RequestBody @Valid ShopHomeNavEditParam editParam) {
        shopHomeNavService.edit(editParam);
        return CommonResult.ok();
    }

    @Operation(summary = "删除首页导航")
    @CommonLog("删除首页导航")
    @SaCheckPermission("/shop/homeNav/delete")
    @PostMapping("/shop/homeNav/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空") List<ShopHomeNavIdParam> idParamList) {
        shopHomeNavService.delete(idParamList);
        return CommonResult.ok();
    }

    @Operation(summary = "首页导航详情")
    @SaCheckPermission("/shop/homeNav/detail")
    @GetMapping("/shop/homeNav/detail")
    public CommonResult<ShopHomeNav> detail(@Valid ShopHomeNavIdParam idParam) {
        return CommonResult.data(shopHomeNavService.detail(idParam));
    }
}
