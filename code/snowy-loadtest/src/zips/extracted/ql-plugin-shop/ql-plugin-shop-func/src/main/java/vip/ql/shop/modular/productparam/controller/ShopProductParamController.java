/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productparam.controller;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.pojo.CommonResult;
import vip.ql.shop.modular.productparam.entity.ShopProductParam;
import vip.ql.shop.modular.productparam.service.ShopProductParamService;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 商品参数控制器
 * @author lyq
 **/
@Tag(name = "商品参数控制器")
@RestController
@Validated
public class ShopProductParamController {

    @Resource
    private ShopProductParamService shopProductParamService;

    @Operation(summary = "根据商品ID获取参数列表")
    @GetMapping("/shop/productparam/list")
    public CommonResult<List<ShopProductParam>> list(@RequestParam Long productId) {
        LambdaQueryWrapper<ShopProductParam> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShopProductParam::getProductId, productId).orderByAsc(ShopProductParam::getSortCode);
        return CommonResult.data(shopProductParamService.list(wrapper));
    }
}
