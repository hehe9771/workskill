/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productcategory.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.pojo.CommonResult;
import vip.ql.shop.modular.productcategory.result.ShopProductCategoryClientResult;
import vip.ql.shop.modular.productcategory.service.ShopProductCategoryService;

import java.util.List;

/**
 * C端商品分类控制器（匿名浏览）。
 *
 * @author lyq
 */
@Tag(name = "C端商品分类控制器")
@RestController
@Validated
public class ShopProductCategoryClientController {

    @Resource
    private ShopProductCategoryService shopProductCategoryService;

    @Operation(summary = "C端商品分类树")
    @GetMapping("/shop/productcategory/clientTree")
    public CommonResult<List<ShopProductCategoryClientResult>> clientTree() {
        return CommonResult.data(ShopProductCategoryClientResult.fromFlatList(
                shopProductCategoryService.clientList()));
    }
}
