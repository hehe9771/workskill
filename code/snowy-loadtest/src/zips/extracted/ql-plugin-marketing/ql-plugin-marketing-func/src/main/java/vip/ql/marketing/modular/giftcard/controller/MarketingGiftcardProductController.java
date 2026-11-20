/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcardProduct;
import vip.ql.marketing.modular.giftcard.param.MarketingGiftcardProductSaveParam;
import vip.ql.marketing.modular.giftcard.service.MarketingGiftcardProductService;

import java.util.List;

/**
 * 兑换卡商品控制器
 *
 * @author lyq
 **/
@Tag(name = "兑换卡商品控制器")
@RestController
@Validated
public class MarketingGiftcardProductController {

    @Resource
    private MarketingGiftcardProductService marketingGiftcardProductService;

    @Operation(summary = "获取兑换卡商品列表")
    @SaCheckPermission("/marketing/giftcard/product/list")
    @GetMapping("/marketing/giftcard/product/list")
    public CommonResult<List<MarketingGiftcardProduct>> list(@RequestParam @NotNull(message = "giftcardId不能为空") Long giftcardId) {
        return CommonResult.data(marketingGiftcardProductService.listByGiftcardId(giftcardId));
    }

    @Operation(summary = "保存兑换卡商品")
    @CommonLog("保存兑换卡商品")
    @SaCheckPermission("/marketing/giftcard/product/save")
    @PostMapping("/marketing/giftcard/product/save")
    public CommonResult<String> save(@RequestBody @Valid MarketingGiftcardProductSaveParam param) {
        marketingGiftcardProductService.saveProducts(param);
        return CommonResult.ok();
    }
}
