/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.mallmessage.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.biz.modular.mallmessage.entity.BizMallMessage;
import vip.ql.biz.modular.mallmessage.param.BizMallMessageIdParam;
import vip.ql.biz.modular.mallmessage.param.BizMallMessagePageParam;
import vip.ql.biz.modular.mallmessage.param.BizMallMessageSaveParam;
import vip.ql.biz.modular.mallmessage.result.BizMallMessageStatsResult;
import vip.ql.biz.modular.mallmessage.service.BizMallMessageService;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;

/**
 * 商城消息控制器
 */
@Tag(name = "商城消息控制器")
@RestController
@Validated
public class BizMallMessageController {

    @Resource
    private BizMallMessageService bizMallMessageService;

    @Operation(summary = "获取商城消息分页")
    @SaCheckPermission("/biz/mallMessage/page")
    @GetMapping("/biz/mallMessage/page")
    public CommonResult<Page<BizMallMessage>> page(BizMallMessagePageParam param) {
        return CommonResult.data(bizMallMessageService.page(param));
    }

    @Operation(summary = "获取商城消息统计")
    @SaCheckPermission("/biz/mallMessage/stats")
    @GetMapping("/biz/mallMessage/stats")
    public CommonResult<BizMallMessageStatsResult> stats() {
        return CommonResult.data(bizMallMessageService.stats());
    }

    @Operation(summary = "获取商城消息详情")
    @SaCheckPermission("/biz/mallMessage/detail")
    @GetMapping("/biz/mallMessage/detail")
    public CommonResult<BizMallMessage> detail(@Valid BizMallMessageIdParam param) {
        return CommonResult.data(bizMallMessageService.detail(param));
    }

    @Operation(summary = "保存商城消息草稿")
    @CommonLog("保存商城消息草稿")
    @SaCheckPermission("/biz/mallMessage/draft")
    @PostMapping("/biz/mallMessage/draft")
    public CommonResult<String> draft(@RequestBody @Valid BizMallMessageSaveParam param) {
        bizMallMessageService.draft(param);
        return CommonResult.ok();
    }

    @Operation(summary = "发布商城消息")
    @CommonLog("发布商城消息")
    @SaCheckPermission("/biz/mallMessage/publish")
    @PostMapping("/biz/mallMessage/publish")
    public CommonResult<String> publish(@RequestBody @Valid BizMallMessageSaveParam param) {
        bizMallMessageService.publish(param);
        return CommonResult.ok();
    }

    @Operation(summary = "撤回商城消息")
    @CommonLog("撤回商城消息")
    @SaCheckPermission("/biz/mallMessage/withdraw")
    @PostMapping("/biz/mallMessage/withdraw")
    public CommonResult<String> withdraw(@RequestBody @Valid BizMallMessageIdParam param) {
        bizMallMessageService.withdraw(param);
        return CommonResult.ok();
    }
}
