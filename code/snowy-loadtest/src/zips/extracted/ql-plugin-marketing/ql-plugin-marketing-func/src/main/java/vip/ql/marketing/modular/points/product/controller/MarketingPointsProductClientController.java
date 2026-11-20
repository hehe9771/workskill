/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.product.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.pojo.CommonResult;
import vip.ql.marketing.modular.points.product.param.MarketingPointsProductClientPageParam;
import vip.ql.marketing.modular.points.product.param.MarketingPointsProductIdParam;
import vip.ql.marketing.modular.points.product.result.MarketingPointsProductClientResult;
import vip.ql.marketing.modular.points.product.service.MarketingPointsProductService;

/**
 * C端积分商品
 *
 * @author lyq
 */
@Tag(name = "C端积分商品")
@RestController
@Validated
public class MarketingPointsProductClientController {

    @Resource
    private MarketingPointsProductService marketingPointsProductService;

    @Operation(summary = "C端积分商品分页")
    @GetMapping("/marketing/points/product/client/page")
    public CommonResult<Page<MarketingPointsProductClientResult>> page(MarketingPointsProductClientPageParam param) {
        return CommonResult.data(marketingPointsProductService.clientPage(param));
    }

    @Operation(summary = "C端积分商品详情")
    @GetMapping("/marketing/points/product/client/detail")
    public CommonResult<MarketingPointsProductClientResult> detail(@Valid MarketingPointsProductIdParam param) {
        return CommonResult.data(marketingPointsProductService.clientDetail(param));
    }
}
