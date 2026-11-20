/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.controller;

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
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcard;
import vip.ql.marketing.modular.giftcard.param.*;
import vip.ql.marketing.modular.giftcard.service.MarketingGiftcardService;

import java.util.List;

/**
 * 礼品卡控制器
 *
 * @author lyq
 **/
@Tag(name = "礼品卡控制器")
@RestController
@Validated
public class MarketingGiftcardController {

    @Resource
    private MarketingGiftcardService marketingGiftcardService;

    @Operation(summary = "获取礼品卡分页")
    @SaCheckPermission("/marketing/giftcard/page")
    @GetMapping("/marketing/giftcard/page")
    public CommonResult<Page<MarketingGiftcard>> page(MarketingGiftcardPageParam param) {
        return CommonResult.data(marketingGiftcardService.page(param));
    }

    @Operation(summary = "添加礼品卡")
    @CommonLog("添加礼品卡")
    @SaCheckPermission("/marketing/giftcard/add")
    @PostMapping("/marketing/giftcard/add")
    public CommonResult<String> add(@RequestBody @Valid MarketingGiftcardAddParam param) {
        marketingGiftcardService.add(param);
        return CommonResult.ok();
    }

    @Operation(summary = "编辑礼品卡")
    @CommonLog("编辑礼品卡")
    @SaCheckPermission("/marketing/giftcard/edit")
    @PostMapping("/marketing/giftcard/edit")
    public CommonResult<String> edit(@RequestBody @Valid MarketingGiftcardEditParam param) {
        marketingGiftcardService.edit(param);
        return CommonResult.ok();
    }

    @Operation(summary = "删除礼品卡")
    @CommonLog("删除礼品卡")
    @SaCheckPermission("/marketing/giftcard/delete")
    @PostMapping("/marketing/giftcard/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                       List<MarketingGiftcardIdParam> paramList) {
        marketingGiftcardService.delete(paramList);
        return CommonResult.ok();
    }

    @Operation(summary = "获取礼品卡详情")
    @SaCheckPermission("/marketing/giftcard/detail")
    @GetMapping("/marketing/giftcard/detail")
    public CommonResult<MarketingGiftcard> detail(@Valid MarketingGiftcardIdParam param) {
        return CommonResult.data(marketingGiftcardService.detail(param));
    }

    @Operation(summary = "修改礼品卡状态")
    @CommonLog("修改礼品卡状态")
    @SaCheckPermission("/marketing/giftcard/changeStatus")
    @PostMapping("/marketing/giftcard/changeStatus")
    public CommonResult<String> changeStatus(@RequestBody @Valid MarketingGiftcardChangeStatusParam param) {
        marketingGiftcardService.changeStatus(param);
        return CommonResult.ok();
    }
}
