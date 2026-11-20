/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillProduct;
import vip.ql.marketing.modular.seckill.param.*;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillProductService;

import java.util.List;

/**
 * 秒杀商品控制器
 *
 * @author lyq
 **/
@Tag(name = "秒杀商品控制器")
@RestController
@Validated
public class MarketingSeckillProductController {

    @Resource
    private MarketingSeckillProductService marketingSeckillProductService;

    @Operation(summary = "获取秒杀商品分页")
    @SaCheckPermission("/marketing/seckill/product/page")
    @GetMapping("/marketing/seckill/product/page")
    public CommonResult<Page<MarketingSeckillProduct>> page(MarketingSeckillProductPageParam param) {
        return CommonResult.data(marketingSeckillProductService.page(param));
    }

    @Operation(summary = "添加秒杀商品")
    @CommonLog("添加秒杀商品")
    @SaCheckPermission("/marketing/seckill/product/add")
    @PostMapping("/marketing/seckill/product/add")
    public CommonResult<String> add(@RequestBody @Valid MarketingSeckillProductAddParam param) {
        marketingSeckillProductService.add(param);
        return CommonResult.ok();
    }

    @Operation(summary = "编辑秒杀商品")
    @CommonLog("编辑秒杀商品")
    @SaCheckPermission("/marketing/seckill/product/edit")
    @PostMapping("/marketing/seckill/product/edit")
    public CommonResult<String> edit(@RequestBody @Valid MarketingSeckillProductEditParam param) {
        marketingSeckillProductService.edit(param);
        return CommonResult.ok();
    }

    @Operation(summary = "删除秒杀商品")
    @CommonLog("删除秒杀商品")
    @SaCheckPermission("/marketing/seckill/product/delete")
    @PostMapping("/marketing/seckill/product/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                       List<MarketingSeckillIdParam> paramList) {
        marketingSeckillProductService.delete(paramList);
        return CommonResult.ok();
    }

    @Operation(summary = "获取秒杀商品详情")
    @SaCheckPermission("/marketing/seckill/product/detail")
    @GetMapping("/marketing/seckill/product/detail")
    public CommonResult<MarketingSeckillProduct> detail(@Valid MarketingSeckillIdParam param) {
        return CommonResult.data(marketingSeckillProductService.detail(param));
    }

    @Operation(summary = "修改秒杀商品上架状态")
    @CommonLog("修改秒杀商品上架状态")
    @SaCheckPermission("/marketing/seckill/product/changeListingStatus")
    @PostMapping("/marketing/seckill/product/changeListingStatus")
    public CommonResult<String> changeListingStatus(@RequestBody @Valid MarketingSeckillChangeListingParam param) {
        marketingSeckillProductService.changeListingStatus(param);
        return CommonResult.ok();
    }
}
