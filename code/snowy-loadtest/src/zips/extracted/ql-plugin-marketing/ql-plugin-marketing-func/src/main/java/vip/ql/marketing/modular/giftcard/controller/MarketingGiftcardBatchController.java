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
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcardBatch;
import vip.ql.marketing.modular.giftcard.param.*;
import vip.ql.marketing.modular.giftcard.service.MarketingGiftcardBatchService;

import java.util.List;

/**
 * 礼品卡卡次控制器
 *
 * @author lyq
 **/
@Tag(name = "礼品卡卡次控制器")
@RestController
@Validated
public class MarketingGiftcardBatchController {

    @Resource
    private MarketingGiftcardBatchService marketingGiftcardBatchService;

    @Operation(summary = "获取礼品卡卡次分页")
    @SaCheckPermission("/marketing/giftcard/batch/page")
    @GetMapping("/marketing/giftcard/batch/page")
    public CommonResult<Page<MarketingGiftcardBatch>> page(MarketingGiftcardBatchPageParam param) {
        return CommonResult.data(marketingGiftcardBatchService.page(param));
    }

    @Operation(summary = "添加礼品卡卡次")
    @CommonLog("添加礼品卡卡次")
    @SaCheckPermission("/marketing/giftcard/batch/add")
    @PostMapping("/marketing/giftcard/batch/add")
    public CommonResult<String> add(@RequestBody @Valid MarketingGiftcardBatchAddParam param) {
        marketingGiftcardBatchService.add(param);
        return CommonResult.ok();
    }

    @Operation(summary = "编辑礼品卡卡次")
    @CommonLog("编辑礼品卡卡次")
    @SaCheckPermission("/marketing/giftcard/batch/edit")
    @PostMapping("/marketing/giftcard/batch/edit")
    public CommonResult<String> edit(@RequestBody @Valid MarketingGiftcardBatchEditParam param) {
        marketingGiftcardBatchService.edit(param);
        return CommonResult.ok();
    }

    @Operation(summary = "删除礼品卡卡次")
    @CommonLog("删除礼品卡卡次")
    @SaCheckPermission("/marketing/giftcard/batch/delete")
    @PostMapping("/marketing/giftcard/batch/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                       List<MarketingGiftcardIdParam> paramList) {
        marketingGiftcardBatchService.delete(paramList);
        return CommonResult.ok();
    }

    @Operation(summary = "获取礼品卡卡次列表")
    @SaCheckPermission("/marketing/giftcard/batch/list")
    @GetMapping("/marketing/giftcard/batch/list")
    public CommonResult<List<MarketingGiftcardBatch>> list() {
        return CommonResult.data(marketingGiftcardBatchService.listAll());
    }
}
