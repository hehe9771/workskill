/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.mallmessage.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.auth.core.annotation.SaClientCheckLogin;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.biz.modular.mallmessage.entity.BizMallMessage;
import vip.ql.biz.modular.mallmessage.param.BizMallMessageClientPageParam;
import vip.ql.biz.modular.mallmessage.param.BizMallMessageIdParam;
import vip.ql.biz.modular.mallmessage.service.BizMallMessageClientService;
import vip.ql.common.pojo.CommonResult;

import java.util.List;

/**
 * C端商城消息控制器
 */
@Tag(name = "C端商城消息控制器")
@RestController
@Validated
public class BizMallMessageClientController {

    @Resource
    private BizMallMessageClientService bizMallMessageClientService;

    @Operation(summary = "C端商城消息分页")
    @SaClientCheckLogin
    @GetMapping("/biz/mallMessage/client/page")
    public CommonResult<Page<BizMallMessage>> page(BizMallMessageClientPageParam param) {
        return CommonResult.data(bizMallMessageClientService.page(StpClientUtil.getLoginIdAsLong(), param));
    }

    @Operation(summary = "C端商城消息详情")
    @SaClientCheckLogin
    @GetMapping("/biz/mallMessage/client/detail")
    public CommonResult<BizMallMessage> detail(@Valid BizMallMessageIdParam param) {
        return CommonResult.data(bizMallMessageClientService.detail(StpClientUtil.getLoginIdAsLong(), param));
    }

    @Operation(summary = "C端商城消息全部已读")
    @SaClientCheckLogin
    @PostMapping("/biz/mallMessage/client/readAll")
    public CommonResult<String> readAll(BizMallMessageClientPageParam param) {
        bizMallMessageClientService.readAll(StpClientUtil.getLoginIdAsLong(), param);
        return CommonResult.ok();
    }

    @Operation(summary = "C端商城消息首页推送")
    @SaClientCheckLogin
    @GetMapping("/biz/mallMessage/client/homePush")
    public CommonResult<List<BizMallMessage>> homePush() {
        return CommonResult.data(bizMallMessageClientService.homePush(StpClientUtil.getLoginIdAsLong()));
    }
}
