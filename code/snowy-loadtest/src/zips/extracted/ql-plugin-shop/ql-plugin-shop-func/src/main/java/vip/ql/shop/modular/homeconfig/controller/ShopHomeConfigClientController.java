/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.homeconfig.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.pojo.CommonResult;
import vip.ql.shop.modular.homeconfig.result.ShopHomeConfigClientResult;
import vip.ql.shop.modular.homeconfig.service.ShopHomeConfigClientService;

/**
 * C端首页配置（匿名）
 */
@Tag(name = "C端首页配置")
@RestController
@Validated
public class ShopHomeConfigClientController {

    @Resource
    private ShopHomeConfigClientService shopHomeConfigClientService;

    @Operation(summary = "C端首页轮播和导航")
    @GetMapping("/shop/homeConfig/client")
    public CommonResult<ShopHomeConfigClientResult> client() {
        return CommonResult.data(shopHomeConfigClientService.client());
    }
}
