/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.horn.controller;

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
import vip.ql.shop.modular.horn.entity.ShopHorn;
import vip.ql.shop.modular.horn.param.ShopHornAccountSaveParam;
import vip.ql.shop.modular.horn.param.ShopHornAddParam;
import vip.ql.shop.modular.horn.param.ShopHornEditParam;
import vip.ql.shop.modular.horn.param.ShopHornIdParam;
import vip.ql.shop.modular.horn.param.ShopHornPageParam;
import vip.ql.shop.modular.horn.result.ShopHornAccountResult;
import vip.ql.shop.modular.horn.result.ShopHornDeviceStatusResult;
import vip.ql.shop.modular.horn.service.ShopHornService;

import java.util.List;

/**
 * 云喇叭
 */
@Tag(name = "云喇叭")
@RestController
@Validated
public class ShopHornController {

    @Resource
    private ShopHornService shopHornService;

    @Operation(summary = "云喇叭分页")
    @SaCheckPermission("/shop/horn/page")
    @GetMapping("/shop/horn/page")
    public CommonResult<Page<ShopHorn>> page(ShopHornPageParam pageParam) {
        return CommonResult.data(shopHornService.page(pageParam));
    }

    @Operation(summary = "新增云喇叭")
    @CommonLog("新增云喇叭")
    @SaCheckPermission("/shop/horn/add")
    @PostMapping("/shop/horn/add")
    public CommonResult<String> add(@RequestBody @Valid ShopHornAddParam addParam) {
        shopHornService.add(addParam);
        return CommonResult.ok();
    }

    @Operation(summary = "编辑云喇叭")
    @CommonLog("编辑云喇叭")
    @SaCheckPermission("/shop/horn/edit")
    @PostMapping("/shop/horn/edit")
    public CommonResult<String> edit(@RequestBody @Valid ShopHornEditParam editParam) {
        shopHornService.edit(editParam);
        return CommonResult.ok();
    }

    @Operation(summary = "删除云喇叭")
    @CommonLog("删除云喇叭")
    @SaCheckPermission("/shop/horn/delete")
    @PostMapping("/shop/horn/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空") List<ShopHornIdParam> idParamList) {
        shopHornService.delete(idParamList);
        return CommonResult.ok();
    }

    @Operation(summary = "云喇叭详情")
    @SaCheckPermission("/shop/horn/detail")
    @GetMapping("/shop/horn/detail")
    public CommonResult<ShopHorn> detail(@Valid ShopHornIdParam idParam) {
        return CommonResult.data(shopHornService.detail(idParam));
    }

    @Operation(summary = "云喇叭厂商账号")
    @SaCheckPermission("/shop/horn/account")
    @GetMapping("/shop/horn/account")
    public CommonResult<ShopHornAccountResult> account() {
        return CommonResult.data(shopHornService.account());
    }

    @Operation(summary = "保存云喇叭厂商账号")
    @CommonLog("保存云喇叭厂商账号")
    @SaCheckPermission("/shop/horn/account/save")
    @PostMapping("/shop/horn/account/save")
    public CommonResult<String> saveAccount(@RequestBody @Valid ShopHornAccountSaveParam saveParam) {
        shopHornService.saveAccount(saveParam);
        return CommonResult.ok();
    }

    @Operation(summary = "测试云喇叭播报")
    @CommonLog("测试云喇叭播报")
    @SaCheckPermission("/shop/horn/test")
    @PostMapping("/shop/horn/test")
    public CommonResult<String> test(@RequestBody @Valid ShopHornIdParam idParam) {
        shopHornService.test(idParam);
        return CommonResult.ok();
    }

    @Operation(summary = "查询云喇叭设备状态")
    @SaCheckPermission("/shop/horn/deviceStatus")
    @GetMapping("/shop/horn/deviceStatus")
    public CommonResult<ShopHornDeviceStatusResult> deviceStatus(@Valid ShopHornIdParam idParam) {
        return CommonResult.data(shopHornService.deviceStatus(idParam));
    }
}
