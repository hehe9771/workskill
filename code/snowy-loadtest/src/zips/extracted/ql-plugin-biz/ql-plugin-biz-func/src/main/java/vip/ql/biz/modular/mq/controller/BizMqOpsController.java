/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.mq.controller;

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
import vip.ql.mq.ops.QlMqOpsService;
import vip.ql.mq.ops.param.QlMqOutboxIdParam;
import vip.ql.mq.ops.param.QlMqOutboxPageParam;
import vip.ql.mq.ops.result.QlMqOutboxPageResult;
import vip.ql.mq.ops.result.QlMqOutboxRetryResult;
import vip.ql.mq.ops.result.QlMqOverviewResult;

/**
 * 消息队列运维控制器
 */
@Tag(name = "消息队列运维控制器")
@RestController
@Validated
public class BizMqOpsController {

    @Resource
    private QlMqOpsService qlMqOpsService;

    @Operation(summary = "消息队列概况")
    @SaCheckPermission("/biz/mq/overview")
    @GetMapping("/biz/mq/overview")
    public CommonResult<QlMqOverviewResult> overview() {
        return CommonResult.data(qlMqOpsService.overview());
    }

    @Operation(summary = "消息发件箱分页")
    @SaCheckPermission("/biz/mq/outbox/page")
    @GetMapping("/biz/mq/outbox/page")
    public CommonResult<QlMqOutboxPageResult> page(QlMqOutboxPageParam param) {
        return CommonResult.data(qlMqOpsService.page(param));
    }

    @Operation(summary = "重试消息发件箱")
    @CommonLog("重试消息发件箱")
    @SaCheckPermission("/biz/mq/outbox/retry")
    @PostMapping("/biz/mq/outbox/retry")
    public CommonResult<QlMqOutboxRetryResult> retry(@RequestBody @Valid QlMqOutboxIdParam param) {
        return CommonResult.data(qlMqOpsService.retry(param.getId()));
    }
}
