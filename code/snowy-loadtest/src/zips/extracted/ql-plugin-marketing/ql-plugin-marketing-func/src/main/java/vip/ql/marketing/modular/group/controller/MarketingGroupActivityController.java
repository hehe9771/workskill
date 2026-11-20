/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.group.controller;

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
import vip.ql.marketing.modular.group.entity.MarketingGroupActivity;
import vip.ql.marketing.modular.group.entity.MarketingGroupParticipant;
import vip.ql.marketing.modular.group.entity.MarketingGroupRecord;
import vip.ql.marketing.modular.group.param.*;
import vip.ql.marketing.modular.group.result.MarketingGroupStatisticsResult;
import vip.ql.marketing.modular.group.service.MarketingGroupActivityService;

import java.util.List;

/**
 * 拼团活动控制器
 *
 * @author lyq
 */
@Tag(name = "拼团活动控制器")
@RestController
@Validated
public class MarketingGroupActivityController {

    @Resource
    private MarketingGroupActivityService marketingGroupActivityService;

    @Operation(summary = "获取拼团活动分页")
    @SaCheckPermission("/marketing/group/page")
    @GetMapping("/marketing/group/page")
    public CommonResult<Page<MarketingGroupActivity>> page(MarketingGroupActivityPageParam param) {
        return CommonResult.data(marketingGroupActivityService.page(param));
    }

    @Operation(summary = "添加拼团活动")
    @CommonLog("添加拼团活动")
    @SaCheckPermission("/marketing/group/add")
    @PostMapping("/marketing/group/add")
    public CommonResult<String> add(@RequestBody @Valid MarketingGroupActivityAddParam param) {
        marketingGroupActivityService.add(param);
        return CommonResult.ok();
    }

    @Operation(summary = "编辑拼团活动")
    @CommonLog("编辑拼团活动")
    @SaCheckPermission("/marketing/group/edit")
    @PostMapping("/marketing/group/edit")
    public CommonResult<String> edit(@RequestBody @Valid MarketingGroupActivityEditParam param) {
        marketingGroupActivityService.edit(param);
        return CommonResult.ok();
    }

    @Operation(summary = "删除拼团活动")
    @CommonLog("删除拼团活动")
    @SaCheckPermission("/marketing/group/delete")
    @PostMapping("/marketing/group/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                       List<MarketingGroupActivityIdParam> paramList) {
        marketingGroupActivityService.delete(paramList);
        return CommonResult.ok();
    }

    @Operation(summary = "获取拼团活动详情")
    @SaCheckPermission("/marketing/group/detail")
    @GetMapping("/marketing/group/detail")
    public CommonResult<MarketingGroupActivity> detail(@Valid MarketingGroupActivityIdParam param) {
        return CommonResult.data(marketingGroupActivityService.detail(param));
    }

    @Operation(summary = "复制拼团活动")
    @CommonLog("复制拼团活动")
    @SaCheckPermission("/marketing/group/copy")
    @PostMapping("/marketing/group/copy")
    public CommonResult<String> copy(@RequestBody @Valid MarketingGroupActivityIdParam param) {
        marketingGroupActivityService.copy(param);
        return CommonResult.ok();
    }

    @Operation(summary = "修改拼团上架状态")
    @CommonLog("修改拼团上架状态")
    @SaCheckPermission("/marketing/group/changeListingStatus")
    @PostMapping("/marketing/group/changeListingStatus")
    public CommonResult<String> changeListingStatus(@RequestBody @Valid MarketingGroupChangeListingParam param) {
        marketingGroupActivityService.changeListingStatus(param);
        return CommonResult.ok();
    }

    @Operation(summary = "拼团统计")
    @SaCheckPermission("/marketing/group/statistics")
    @GetMapping("/marketing/group/statistics")
    public CommonResult<MarketingGroupStatisticsResult> statistics(@Valid MarketingGroupActivityIdParam param) {
        return CommonResult.data(marketingGroupActivityService.statistics(param));
    }

    @Operation(summary = "拼团开团记录分页")
    @SaCheckPermission("/marketing/group/recordPage")
    @GetMapping("/marketing/group/recordPage")
    public CommonResult<Page<MarketingGroupRecord>> recordPage(@Valid MarketingGroupRecordPageParam param) {
        return CommonResult.data(marketingGroupActivityService.recordPage(param));
    }

    @Operation(summary = "拼团参与人分页")
    @SaCheckPermission("/marketing/group/participantPage")
    @GetMapping("/marketing/group/participantPage")
    public CommonResult<Page<MarketingGroupParticipant>> participantPage(@Valid MarketingGroupParticipantPageParam param) {
        return CommonResult.data(marketingGroupActivityService.participantPage(param));
    }
}
