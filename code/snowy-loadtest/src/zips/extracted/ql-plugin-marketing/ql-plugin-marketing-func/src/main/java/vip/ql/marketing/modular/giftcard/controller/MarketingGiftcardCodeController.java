/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcardCode;
import vip.ql.marketing.modular.giftcard.param.MarketingGiftcardCodeGenerateParam;
import vip.ql.marketing.modular.giftcard.param.MarketingGiftcardCodePageParam;
import vip.ql.marketing.modular.giftcard.param.MarketingGiftcardCodeRemarkParam;
import vip.ql.marketing.modular.giftcard.service.MarketingGiftcardCodeService;

/**
 * 礼品卡卡密控制器
 *
 * @author lyq
 **/
@Tag(name = "礼品卡卡密控制器")
@RestController
@Validated
public class MarketingGiftcardCodeController {

    @Resource
    private MarketingGiftcardCodeService marketingGiftcardCodeService;

    @Operation(summary = "获取礼品卡卡密分页")
    @SaCheckPermission("/marketing/giftcard/code/page")
    @GetMapping("/marketing/giftcard/code/page")
    public CommonResult<Page<MarketingGiftcardCode>> page(MarketingGiftcardCodePageParam param) {
        return CommonResult.data(marketingGiftcardCodeService.page(param));
    }

    @Operation(summary = "批量生成礼品卡卡密")
    @CommonLog("批量生成礼品卡卡密")
    @SaCheckPermission("/marketing/giftcard/code/generate")
    @PostMapping("/marketing/giftcard/code/generate")
    public CommonResult<String> generate(@RequestBody @Valid MarketingGiftcardCodeGenerateParam param) {
        marketingGiftcardCodeService.generate(param);
        return CommonResult.ok();
    }

    @Operation(summary = "修改礼品卡卡密备注")
    @CommonLog("修改礼品卡卡密备注")
    @SaCheckPermission("/marketing/giftcard/code/remark")
    @PostMapping("/marketing/giftcard/code/remark")
    public CommonResult<String> remark(@RequestBody @Valid MarketingGiftcardCodeRemarkParam param) {
        marketingGiftcardCodeService.remark(param);
        return CommonResult.ok();
    }
}
