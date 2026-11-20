/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.group.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.pojo.CommonResult;
import vip.ql.marketing.modular.group.param.MarketingGroupActivityIdParam;
import vip.ql.marketing.modular.group.result.MarketingGroupActivityClientResult;
import vip.ql.marketing.modular.group.result.MarketingGroupRecordClientResult;
import vip.ql.marketing.modular.group.service.MarketingGroupClientService;

/**
 * C端拼团控制器
 *
 * @author lyq
 */
@Tag(name = "C端拼团控制器")
@RestController
@Validated
public class MarketingGroupClientController {

    @Resource
    private MarketingGroupClientService marketingGroupClientService;

    @Operation(summary = "C端拼团活动列表")
    @GetMapping("/marketing/group/client/activityPage")
    public CommonResult<Page<MarketingGroupActivityClientResult>> activityPage() {
        return CommonResult.data(marketingGroupClientService.activityPage());
    }

    @Operation(summary = "C端拼团活动详情")
    @GetMapping("/marketing/group/client/activityDetail")
    public CommonResult<MarketingGroupActivityClientResult> activityDetail(@Valid MarketingGroupActivityIdParam idParam) {
        return CommonResult.data(marketingGroupClientService.activityDetail(idParam.getId()));
    }

    @Operation(summary = "C端可参团列表")
    @GetMapping("/marketing/group/client/openRecordPage")
    public CommonResult<Page<MarketingGroupRecordClientResult>> openRecordPage(@Valid MarketingGroupActivityIdParam idParam) {
        return CommonResult.data(marketingGroupClientService.openRecordPage(idParam.getId()));
    }

    @Operation(summary = "C端拼团记录详情")
    @GetMapping("/marketing/group/client/recordDetail")
    public CommonResult<MarketingGroupRecordClientResult> recordDetail(@Valid MarketingGroupActivityIdParam idParam) {
        return CommonResult.data(marketingGroupClientService.recordDetail(idParam.getId()));
    }

}
