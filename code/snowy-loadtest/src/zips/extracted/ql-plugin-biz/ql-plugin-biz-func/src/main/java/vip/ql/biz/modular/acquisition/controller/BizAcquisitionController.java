/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.acquisition.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.auth.core.annotation.SaClientCheckLogin;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.common.pojo.CommonResult;
import vip.ql.order.api.OrderApi;
import vip.ql.order.modular.acquisition.result.AcquisitionBenefitView;
import vip.ql.order.modular.acquisition.result.AcquisitionSummaryResult;

import java.util.List;

/**
 * biz-app 的 C 端获客权益边界，实际数据通过 OrderApi 从 order-app 获取。
 *
 * @author lyq
 */
@Tag(name = "C端拓客权益")
@RestController
public class BizAcquisitionController {

    @Resource
    private OrderApi orderApi;

    @SaClientCheckLogin
    @GetMapping("/order/acquisition/mySummary")
    public CommonResult<AcquisitionSummaryResult> mySummary() {
        return CommonResult.data(orderApi.acquisitionSummary(Long.valueOf(StpClientUtil.getLoginIdAsString())));
    }

    @SaClientCheckLogin
    @GetMapping("/order/acquisition/myBenefitViews")
    public CommonResult<List<AcquisitionBenefitView>> myBenefitViews() {
        return CommonResult.data(orderApi.acquisitionBenefitViews(Long.valueOf(StpClientUtil.getLoginIdAsString())));
    }
}
