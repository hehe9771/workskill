/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.diy.controller;

import cn.hutool.json.JSONObject;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.pojo.CommonResult;
import vip.ql.shop.modular.diy.result.ShopDiyClientDetailResult;
import vip.ql.shop.modular.diy.result.ShopDiyFixedClientResult;
import vip.ql.shop.modular.diy.service.ShopDiyPageService;

/**
 * C端装修控制器（匿名）
 * @author lyq
 */
@Tag(name = "C端装修控制器")
@RestController
@Validated
public class ShopDiyClientController {

    @Resource
    private ShopDiyPageService shopDiyPageService;

    @Operation(summary = "C端装修页面详情")
    @GetMapping("/shop/diy/clientDetail")
    public CommonResult<ShopDiyClientDetailResult> clientDetail(Long id) {
        return CommonResult.data(shopDiyPageService.clientDetail(id));
    }

    @Operation(summary = "C端装修页面版本")
    @GetMapping("/shop/diy/clientVersion")
    public CommonResult<JSONObject> clientVersion(Long id) {
        return CommonResult.data(shopDiyPageService.clientVersion(id));
    }

    @Operation(summary = "C端固定页装修详情")
    @GetMapping("/shop/diy/clientFixed")
    public CommonResult<ShopDiyFixedClientResult> clientFixed(String templateCode) {
        return CommonResult.data(shopDiyPageService.clientFixed(templateCode));
    }
}
