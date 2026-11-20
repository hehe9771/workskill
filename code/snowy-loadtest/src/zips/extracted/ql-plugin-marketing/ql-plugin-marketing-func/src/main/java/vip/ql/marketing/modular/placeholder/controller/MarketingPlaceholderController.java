/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.placeholder.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.pojo.CommonResult;
import vip.ql.marketing.modular.placeholder.param.MarketingPlaceholderPageParam;
import vip.ql.marketing.modular.placeholder.result.MarketingPlaceholderActivityResult;

import java.util.Collections;

/**
 * 营销待开发功能占位控制器（抽奖）
 *
 * @author lyq
 **/
@Tag(name = "营销占位功能控制器")
@RestController
@Validated
public class MarketingPlaceholderController {

    @Operation(summary = "抽奖活动分页")
    @SaCheckPermission("/marketing/lottery/page")
    @GetMapping("/marketing/lottery/page")
    public CommonResult<Page<MarketingPlaceholderActivityResult>> lotteryPage(MarketingPlaceholderPageParam pageParam) {
        return CommonResult.data(emptyPage(pageParam));
    }

    private Page<MarketingPlaceholderActivityResult> emptyPage(MarketingPlaceholderPageParam pageParam) {
        int current = pageParam != null && pageParam.getCurrent() != null ? pageParam.getCurrent() : 1;
        int size = pageParam != null && pageParam.getSize() != null ? pageParam.getSize() : 10;
        Page<MarketingPlaceholderActivityResult> page = new Page<>(current, size);
        page.setRecords(Collections.emptyList());
        page.setTotal(0);
        return page;
    }
}
