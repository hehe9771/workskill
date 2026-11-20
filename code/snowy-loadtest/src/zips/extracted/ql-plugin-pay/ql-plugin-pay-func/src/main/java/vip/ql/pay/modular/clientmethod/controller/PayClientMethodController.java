/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.clientmethod.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.pay.modular.clientmethod.param.PayClientMethodSwitchSaveItem;
import vip.ql.pay.modular.clientmethod.result.PayClientMethodMatrixResult;
import vip.ql.pay.modular.clientmethod.service.PayClientMethodSwitchService;

import java.util.List;

/**
 * C端支付方式开关管理控制器。
 *
 * @author lyq
 */
@Tag(name = "C端支付方式开关管理")
@RestController
@Validated
public class PayClientMethodController {

    @Resource
    private PayClientMethodSwitchService payClientMethodSwitchService;

    @Operation(summary = "获取C端支付方式矩阵")
    @SaCheckPermission("/pay/clientMethod/matrix")
    @GetMapping("/pay/clientMethod/matrix")
    public CommonResult<PayClientMethodMatrixResult> matrix() {
        return CommonResult.data(payClientMethodSwitchService.matrix());
    }

    @Operation(summary = "保存C端支付方式矩阵")
    @CommonLog("保存C端支付方式开关")
    @SaCheckPermission("/pay/clientMethod/save")
    @PostMapping("/pay/clientMethod/save")
    public CommonResult<String> save(@RequestBody @Valid List<PayClientMethodSwitchSaveItem> items) {
        payClientMethodSwitchService.save(items);
        return CommonResult.ok();
    }
}
