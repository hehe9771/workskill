/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.paymethod.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.util.StrUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.biz.modular.paymethod.param.PayMethodReceiptQueryParam;
import vip.ql.biz.modular.paymethod.result.PayMethodOptionResult;
import vip.ql.biz.modular.paymethod.result.PayMethodReceiptSummaryResult;
import vip.ql.biz.modular.paymethod.result.PaySceneOptionResult;
import vip.ql.biz.modular.paymethod.service.PayMethodMetaService;
import vip.ql.biz.modular.paymethod.service.PayMethodReceiptSummaryService;
import vip.ql.common.pojo.CommonResult;

import java.util.List;

/**
 * 支付方式字典
 *
 * @author lyq
 */
@Tag(name = "支付方式字典")
@RestController
@Validated
public class BizPayMethodController {

    @Resource
    private PayMethodMetaService payMethodMetaService;

    @Resource
    private PayMethodReceiptSummaryService payMethodReceiptSummaryService;

    @Operation(summary = "按支付场景或场景类型获取可选支付方式；scene 可传场景编码，也可传 client/biz；不传 scene 时汇总各场景已配置方式，可用 group 过滤")
    @GetMapping("/biz/payMethod/options")
    public CommonResult<List<PayMethodOptionResult>> options(
            @RequestParam(required = false) String scene,
            @RequestParam(required = false) String group) {
        if (StrUtil.isBlank(scene)) {
            return CommonResult.data(payMethodMetaService.optionsUnion(group));
        }
        List<PayMethodOptionResult> list = payMethodMetaService.options(scene);
        if (StrUtil.isNotBlank(group)) {
            list = list.stream()
                    .filter(item -> group.equalsIgnoreCase(item.getGroup()))
                    .toList();
        }
        return CommonResult.data(list);
    }

    @Operation(summary = "支付场景列表")
    @GetMapping("/biz/payScene/options")
    public CommonResult<List<PaySceneOptionResult>> sceneOptions(@RequestParam(required = false) String sceneType) {
        return CommonResult.data(payMethodMetaService.sceneOptions(sceneType));
    }

    @Operation(summary = "支付方式收款汇总（FINANCE_SUMMARY）")
    @SaCheckPermission("/finance/payMethod/receiptSummary")
    @GetMapping("/finance/payMethod/receiptSummary")
    public CommonResult<PayMethodReceiptSummaryResult> receiptSummary(PayMethodReceiptQueryParam queryParam) {
        return CommonResult.data(payMethodReceiptSummaryService.summary(queryParam));
    }
}
