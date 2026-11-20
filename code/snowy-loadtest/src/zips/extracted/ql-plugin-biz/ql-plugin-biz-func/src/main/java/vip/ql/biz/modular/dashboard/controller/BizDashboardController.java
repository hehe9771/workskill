/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.dashboard.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.biz.modular.dashboard.param.BizDashboardQueryParam;
import vip.ql.biz.modular.dashboard.result.BizDashboardSummaryResult;
import vip.ql.biz.modular.dashboard.service.BizDashboardService;
import vip.ql.common.pojo.CommonResult;

/**
 * 经营驾驶舱B端控制器
 *
 * @author lyq
 **/
@Tag(name = "经营驾驶舱B端控制器")
@RestController
@Validated
public class BizDashboardController {

    @Resource
    private BizDashboardService bizDashboardService;

    /**
     * 经营驾驶舱汇总
     **/
    @Operation(summary = "经营驾驶舱汇总")
    @SaCheckLogin
    @GetMapping("/biz/dashboard/summary")
    public CommonResult<BizDashboardSummaryResult> summary(BizDashboardQueryParam queryParam) {
        return CommonResult.data(bizDashboardService.summary(queryParam));
    }
}
