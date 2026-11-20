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
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillTimeSlot;
import vip.ql.marketing.modular.seckill.param.*;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillTimeSlotService;

import java.util.List;

/**
 * 秒杀时间段控制器
 *
 * @author lyq
 **/
@Tag(name = "秒杀时间段控制器")
@RestController
@Validated
public class MarketingSeckillTimeSlotController {

    @Resource
    private MarketingSeckillTimeSlotService marketingSeckillTimeSlotService;

    @Operation(summary = "获取秒杀时间段分页")
    @SaCheckPermission("/marketing/seckill/timeSlot/page")
    @GetMapping("/marketing/seckill/timeSlot/page")
    public CommonResult<Page<MarketingSeckillTimeSlot>> page(MarketingSeckillTimeSlotPageParam param) {
        return CommonResult.data(marketingSeckillTimeSlotService.page(param));
    }

    @Operation(summary = "添加秒杀时间段")
    @CommonLog("添加秒杀时间段")
    @SaCheckPermission("/marketing/seckill/timeSlot/add")
    @PostMapping("/marketing/seckill/timeSlot/add")
    public CommonResult<String> add(@RequestBody @Valid MarketingSeckillTimeSlotAddParam param) {
        marketingSeckillTimeSlotService.add(param);
        return CommonResult.ok();
    }

    @Operation(summary = "编辑秒杀时间段")
    @CommonLog("编辑秒杀时间段")
    @SaCheckPermission("/marketing/seckill/timeSlot/edit")
    @PostMapping("/marketing/seckill/timeSlot/edit")
    public CommonResult<String> edit(@RequestBody @Valid MarketingSeckillTimeSlotEditParam param) {
        marketingSeckillTimeSlotService.edit(param);
        return CommonResult.ok();
    }

    @Operation(summary = "删除秒杀时间段")
    @CommonLog("删除秒杀时间段")
    @SaCheckPermission("/marketing/seckill/timeSlot/delete")
    @PostMapping("/marketing/seckill/timeSlot/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                       List<MarketingSeckillIdParam> paramList) {
        marketingSeckillTimeSlotService.delete(paramList);
        return CommonResult.ok();
    }

    @Operation(summary = "获取秒杀时间段详情")
    @SaCheckPermission("/marketing/seckill/timeSlot/detail")
    @GetMapping("/marketing/seckill/timeSlot/detail")
    public CommonResult<MarketingSeckillTimeSlot> detail(@Valid MarketingSeckillIdParam param) {
        return CommonResult.data(marketingSeckillTimeSlotService.detail(param));
    }

    @Operation(summary = "获取已启用秒杀时间段列表")
    @SaCheckPermission("/marketing/seckill/timeSlot/list")
    @GetMapping("/marketing/seckill/timeSlot/list")
    public CommonResult<List<MarketingSeckillTimeSlot>> list() {
        return CommonResult.data(marketingSeckillTimeSlotService.listEnabled());
    }
}
