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
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillActivity;
import vip.ql.marketing.modular.seckill.param.*;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillActivityService;

import java.util.List;

/**
 * 秒杀活动控制器
 *
 * @author lyq
 **/
@Tag(name = "秒杀活动控制器")
@RestController
@Validated
public class MarketingSeckillActivityController {

    @Resource
    private MarketingSeckillActivityService marketingSeckillActivityService;

    @Operation(summary = "获取秒杀活动分页")
    @SaCheckPermission("/marketing/seckill/page")
    @GetMapping("/marketing/seckill/page")
    public CommonResult<Page<MarketingSeckillActivity>> page(MarketingSeckillActivityPageParam param) {
        return CommonResult.data(marketingSeckillActivityService.page(param));
    }

    @Operation(summary = "添加秒杀活动")
    @CommonLog("添加秒杀活动")
    @SaCheckPermission("/marketing/seckill/add")
    @PostMapping("/marketing/seckill/add")
    public CommonResult<String> add(@RequestBody @Valid MarketingSeckillActivityAddParam param) {
        marketingSeckillActivityService.add(param);
        return CommonResult.ok();
    }

    @Operation(summary = "编辑秒杀活动")
    @CommonLog("编辑秒杀活动")
    @SaCheckPermission("/marketing/seckill/edit")
    @PostMapping("/marketing/seckill/edit")
    public CommonResult<String> edit(@RequestBody @Valid MarketingSeckillActivityEditParam param) {
        marketingSeckillActivityService.edit(param);
        return CommonResult.ok();
    }

    @Operation(summary = "删除秒杀活动")
    @CommonLog("删除秒杀活动")
    @SaCheckPermission("/marketing/seckill/delete")
    @PostMapping("/marketing/seckill/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                       List<MarketingSeckillIdParam> paramList) {
        marketingSeckillActivityService.delete(paramList);
        return CommonResult.ok();
    }

    @Operation(summary = "获取秒杀活动详情")
    @SaCheckPermission("/marketing/seckill/detail")
    @GetMapping("/marketing/seckill/detail")
    public CommonResult<MarketingSeckillActivity> detail(@Valid MarketingSeckillIdParam param) {
        return CommonResult.data(marketingSeckillActivityService.detail(param));
    }

    @Operation(summary = "修改秒杀活动上架状态")
    @CommonLog("修改秒杀活动上架状态")
    @SaCheckPermission("/marketing/seckill/changeListingStatus")
    @PostMapping("/marketing/seckill/changeListingStatus")
    public CommonResult<String> changeListingStatus(@RequestBody @Valid MarketingSeckillChangeListingParam param) {
        marketingSeckillActivityService.changeListingStatus(param);
        return CommonResult.ok();
    }
}
