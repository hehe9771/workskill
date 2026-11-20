/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.product.controller;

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
import vip.ql.marketing.modular.points.product.entity.MarketingPointsProduct;
import vip.ql.marketing.modular.points.product.param.MarketingPointsProductAddParam;
import vip.ql.marketing.modular.points.product.param.MarketingPointsProductChangeListingStatusParam;
import vip.ql.marketing.modular.points.product.param.MarketingPointsProductEditParam;
import vip.ql.marketing.modular.points.product.param.MarketingPointsProductIdParam;
import vip.ql.marketing.modular.points.product.param.MarketingPointsProductPageParam;
import vip.ql.marketing.modular.points.product.service.MarketingPointsProductService;

import java.util.List;

/**
 * 积分商品控制器
 *
 * @author lyq
 */
@Tag(name = "积分商品")
@RestController
@Validated
public class MarketingPointsProductController {

    @Resource
    private MarketingPointsProductService marketingPointsProductService;

    @Operation(summary = "获取积分商品分页")
    @SaCheckPermission("/marketing/points/product/page")
    @GetMapping("/marketing/points/product/page")
    public CommonResult<Page<MarketingPointsProduct>> page(MarketingPointsProductPageParam param) {
        return CommonResult.data(marketingPointsProductService.page(param));
    }

    @Operation(summary = "添加积分商品")
    @CommonLog("添加积分商品")
    @SaCheckPermission("/marketing/points/product/add")
    @PostMapping("/marketing/points/product/add")
    public CommonResult<String> add(@RequestBody @Valid MarketingPointsProductAddParam param) {
        marketingPointsProductService.add(param);
        return CommonResult.ok();
    }

    @Operation(summary = "编辑积分商品")
    @CommonLog("编辑积分商品")
    @SaCheckPermission("/marketing/points/product/edit")
    @PostMapping("/marketing/points/product/edit")
    public CommonResult<String> edit(@RequestBody @Valid MarketingPointsProductEditParam param) {
        marketingPointsProductService.edit(param);
        return CommonResult.ok();
    }

    @Operation(summary = "删除积分商品")
    @CommonLog("删除积分商品")
    @SaCheckPermission("/marketing/points/product/delete")
    @PostMapping("/marketing/points/product/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                       List<MarketingPointsProductIdParam> paramList) {
        marketingPointsProductService.delete(paramList);
        return CommonResult.ok();
    }

    @Operation(summary = "获取积分商品详情")
    @SaCheckPermission("/marketing/points/product/detail")
    @GetMapping("/marketing/points/product/detail")
    public CommonResult<MarketingPointsProduct> detail(@Valid MarketingPointsProductIdParam param) {
        return CommonResult.data(marketingPointsProductService.detail(param));
    }

    @Operation(summary = "修改积分商品上架状态")
    @CommonLog("修改积分商品上架状态")
    @SaCheckPermission("/marketing/points/product/changeListingStatus")
    @PostMapping("/marketing/points/product/changeListingStatus")
    public CommonResult<String> changeListingStatus(@RequestBody @Valid MarketingPointsProductChangeListingStatusParam param) {
        marketingPointsProductService.changeListingStatus(param);
        return CommonResult.ok();
    }
}
