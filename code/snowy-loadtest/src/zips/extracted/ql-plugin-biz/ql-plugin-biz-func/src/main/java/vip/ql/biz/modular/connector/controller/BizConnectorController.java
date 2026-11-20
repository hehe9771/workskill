/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.connector.controller;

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
import vip.ql.biz.modular.connector.entity.BizConnectorCallback;
import vip.ql.biz.modular.connector.entity.BizConnectorCredential;
import vip.ql.biz.modular.connector.entity.BizConnectorEndpoint;
import vip.ql.biz.modular.connector.entity.BizConnectorInvoke;
import vip.ql.biz.modular.connector.entity.BizConnectorSystem;
import vip.ql.biz.modular.connector.model.ConnectorInvokeCmd;
import vip.ql.biz.modular.connector.model.ConnectorInvokeResult;
import vip.ql.biz.modular.connector.model.ConnectorRetryResult;
import vip.ql.biz.modular.connector.param.ConnectorConfigParam;
import vip.ql.biz.modular.connector.param.ConnectorIdParam;
import vip.ql.biz.modular.connector.param.ConnectorPageParam;
import vip.ql.biz.modular.connector.param.ConnectorRetryParam;
import vip.ql.biz.modular.connector.service.ConnectorCallbackService;
import vip.ql.biz.modular.connector.service.ConnectorConfigService;
import vip.ql.biz.modular.connector.service.ConnectorInvokeService;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;

/**
 * 外部系统集成：配置、调用记录、回调记录。
 */
@Tag(name = "外部系统集成")
@RestController
@Validated
public class BizConnectorController {

    @Resource
    private ConnectorConfigService connectorConfigService;

    @Resource
    private ConnectorInvokeService connectorInvokeService;

    @Resource
    private ConnectorCallbackService connectorCallbackService;

    @Operation(summary = "外部系统分页")
    @SaCheckPermission("/biz/connector/system/page")
    @GetMapping("/biz/connector/system/page")
    public CommonResult<Page<BizConnectorSystem>> systemPage(ConnectorPageParam param) {
        return CommonResult.data(connectorConfigService.systemPage(param));
    }

    @Operation(summary = "外部系统详情")
    @SaCheckPermission("/biz/connector/system/detail")
    @GetMapping("/biz/connector/system/detail")
    public CommonResult<BizConnectorSystem> systemDetail(@Valid ConnectorIdParam param) {
        return CommonResult.data(connectorConfigService.systemDetail(param.getId()));
    }

    @Operation(summary = "保存外部系统")
    @CommonLog("保存外部系统")
    @SaCheckPermission("/biz/connector/system/save")
    @PostMapping("/biz/connector/system/save")
    public CommonResult<String> saveSystem(@RequestBody @Valid ConnectorConfigParam param) {
        connectorConfigService.saveSystem(param);
        return CommonResult.ok();
    }

    @Operation(summary = "编辑外部系统")
    @CommonLog("编辑外部系统")
    @SaCheckPermission("/biz/connector/system/edit")
    @PostMapping("/biz/connector/system/edit")
    public CommonResult<String> editSystem(@RequestBody @Valid ConnectorConfigParam param) {
        connectorConfigService.editSystem(param);
        return CommonResult.ok();
    }

    @Operation(summary = "外部接口分页")
    @SaCheckPermission("/biz/connector/endpoint/page")
    @GetMapping("/biz/connector/endpoint/page")
    public CommonResult<Page<BizConnectorEndpoint>> endpointPage(ConnectorPageParam param) {
        return CommonResult.data(connectorConfigService.endpointPage(param));
    }

    @Operation(summary = "外部接口详情")
    @SaCheckPermission("/biz/connector/endpoint/detail")
    @GetMapping("/biz/connector/endpoint/detail")
    public CommonResult<BizConnectorEndpoint> endpointDetail(@Valid ConnectorIdParam param) {
        return CommonResult.data(connectorConfigService.endpointDetail(param.getId()));
    }

    @Operation(summary = "保存外部接口")
    @CommonLog("保存外部接口")
    @SaCheckPermission("/biz/connector/endpoint/save")
    @PostMapping("/biz/connector/endpoint/save")
    public CommonResult<String> saveEndpoint(@RequestBody @Valid ConnectorConfigParam param) {
        connectorConfigService.saveEndpoint(param);
        return CommonResult.ok();
    }

    @Operation(summary = "编辑外部接口")
    @CommonLog("编辑外部接口")
    @SaCheckPermission("/biz/connector/endpoint/edit")
    @PostMapping("/biz/connector/endpoint/edit")
    public CommonResult<String> editEndpoint(@RequestBody @Valid ConnectorConfigParam param) {
        connectorConfigService.editEndpoint(param);
        return CommonResult.ok();
    }

    @Operation(summary = "认证凭据分页")
    @SaCheckPermission("/biz/connector/credential/page")
    @GetMapping("/biz/connector/credential/page")
    public CommonResult<Page<BizConnectorCredential>> credentialPage(ConnectorPageParam param) {
        return CommonResult.data(connectorConfigService.credentialPage(param));
    }

    @Operation(summary = "认证凭据详情")
    @SaCheckPermission("/biz/connector/credential/detail")
    @GetMapping("/biz/connector/credential/detail")
    public CommonResult<BizConnectorCredential> credentialDetail(@Valid ConnectorIdParam param) {
        return CommonResult.data(connectorConfigService.credentialDetail(param.getId()));
    }

    @Operation(summary = "保存认证凭据")
    @CommonLog("保存认证凭据")
    @SaCheckPermission("/biz/connector/credential/save")
    @PostMapping("/biz/connector/credential/save")
    public CommonResult<String> saveCredential(@RequestBody @Valid ConnectorConfigParam param) {
        connectorConfigService.saveCredential(param);
        return CommonResult.ok();
    }

    @Operation(summary = "编辑认证凭据")
    @CommonLog("编辑认证凭据")
    @SaCheckPermission("/biz/connector/credential/edit")
    @PostMapping("/biz/connector/credential/edit")
    public CommonResult<String> editCredential(@RequestBody @Valid ConnectorConfigParam param) {
        connectorConfigService.editCredential(param);
        return CommonResult.ok();
    }

    @Operation(summary = "发起外部调用")
    @CommonLog("发起外部调用")
    @SaCheckPermission("/biz/connector/invoke/retry")
    @PostMapping("/biz/connector/invoke")
    public CommonResult<ConnectorInvokeResult> invoke(@RequestBody ConnectorInvokeCmd cmd) {
        return CommonResult.data(connectorInvokeService.invoke(cmd));
    }

    @Operation(summary = "调用记录分页")
    @SaCheckPermission("/biz/connector/invoke/page")
    @GetMapping("/biz/connector/invoke/page")
    public CommonResult<Page<BizConnectorInvoke>> invokePage(ConnectorPageParam param) {
        return CommonResult.data(connectorInvokeService.page(param));
    }

    @Operation(summary = "调用记录详情")
    @SaCheckPermission("/biz/connector/invoke/detail")
    @GetMapping("/biz/connector/invoke/detail")
    public CommonResult<BizConnectorInvoke> invokeDetail(@Valid ConnectorIdParam param) {
        return CommonResult.data(connectorInvokeService.detail(param.getId()));
    }

    @Operation(summary = "重试到期调用")
    @CommonLog("重试到期外部调用")
    @SaCheckPermission("/biz/connector/invoke/retry")
    @PostMapping("/biz/connector/invoke/retry")
    public CommonResult<ConnectorRetryResult> invokeRetry(@RequestBody(required = false) ConnectorRetryParam param) {
        Integer limit = param == null ? null : param.getLimit();
        return CommonResult.data(connectorInvokeService.retryDue(limit));
    }

    @Operation(summary = "回调记录分页")
    @SaCheckPermission("/biz/connector/callback/page")
    @GetMapping("/biz/connector/callback/page")
    public CommonResult<Page<BizConnectorCallback>> callbackPage(ConnectorPageParam param) {
        return CommonResult.data(connectorCallbackService.page(param));
    }

    @Operation(summary = "回调记录详情")
    @SaCheckPermission("/biz/connector/callback/detail")
    @GetMapping("/biz/connector/callback/detail")
    public CommonResult<BizConnectorCallback> callbackDetail(@Valid ConnectorIdParam param) {
        return CommonResult.data(connectorCallbackService.detail(param.getId()));
    }

    @Operation(summary = "重放失败回调")
    @CommonLog("重放失败回调")
    @SaCheckPermission("/biz/connector/callback/retry")
    @PostMapping("/biz/connector/callback/retry")
    public CommonResult<ConnectorRetryResult> callbackRetry(@RequestBody(required = false) ConnectorRetryParam param) {
        Long id = param == null ? null : param.getId();
        Integer limit = param == null ? null : param.getLimit();
        return CommonResult.data(connectorCallbackService.retryFailed(id, limit));
    }
}
