/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.diy.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.json.JSONObject;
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
import vip.ql.shop.modular.diy.entity.ShopDiyPage;
import vip.ql.shop.modular.diy.param.ShopDiyFixedDetailParam;
import vip.ql.shop.modular.diy.param.ShopDiyFixedSaveParam;
import vip.ql.shop.modular.diy.param.ShopDiyPageIdParam;
import vip.ql.shop.modular.diy.param.ShopDiyPagePageParam;
import vip.ql.shop.modular.diy.param.ShopDiyPageSaveParam;
import vip.ql.shop.modular.diy.service.ShopDiyPageService;

import java.util.List;

/**
 * 商城装修管理端控制器
 * @author lyq
 */
@Tag(name = "商城装修控制器")
@RestController
@Validated
public class ShopDiyPageController {

    @Resource
    private ShopDiyPageService shopDiyPageService;

    @Operation(summary = "装修模板分页")
    @SaCheckPermission("/shop/diy/page")
    @GetMapping("/shop/diy/page")
    public CommonResult<Page<ShopDiyPage>> page(ShopDiyPagePageParam param) {
        return CommonResult.data(shopDiyPageService.page(param));
    }

    @Operation(summary = "装修模板详情")
    @SaCheckPermission("/shop/diy/detail")
    @GetMapping("/shop/diy/detail")
    public CommonResult<ShopDiyPage> detail(@Valid ShopDiyPageIdParam param) {
        return CommonResult.data(shopDiyPageService.detail(param));
    }

    @Operation(summary = "保存装修模板")
    @CommonLog("保存装修模板")
    @SaCheckPermission("/shop/diy/save")
    @PostMapping("/shop/diy/save")
    public CommonResult<Long> save(@RequestBody @Valid ShopDiyPageSaveParam param) {
        return CommonResult.data(shopDiyPageService.savePage(param));
    }

    @Operation(summary = "删除装修模板")
    @CommonLog("删除装修模板")
    @SaCheckPermission("/shop/diy/delete")
    @PostMapping("/shop/diy/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空") List<ShopDiyPageIdParam> paramList) {
        shopDiyPageService.delete(paramList);
        return CommonResult.ok();
    }

    @Operation(summary = "设为首页")
    @CommonLog("设为装修首页")
    @SaCheckPermission("/shop/diy/setHome")
    @PostMapping("/shop/diy/setHome")
    public CommonResult<String> setHome(@RequestBody @Valid ShopDiyPageIdParam param) {
        shopDiyPageService.setHome(param);
        return CommonResult.ok();
    }

    @Operation(summary = "固定页装修详情")
    @SaCheckPermission("/shop/diy/fixedDetail")
    @GetMapping("/shop/diy/fixedDetail")
    public CommonResult<ShopDiyPage> fixedDetail(@Valid ShopDiyFixedDetailParam param) {
        return CommonResult.data(shopDiyPageService.fixedDetail(param.getTemplateCode()));
    }

    @Operation(summary = "保存固定页装修")
    @CommonLog("保存固定页装修")
    @SaCheckPermission("/shop/diy/fixedSave")
    @PostMapping("/shop/diy/fixedSave")
    public CommonResult<Long> fixedSave(@RequestBody @Valid ShopDiyFixedSaveParam param) {
        return CommonResult.data(shopDiyPageService.fixedSave(param));
    }
}
