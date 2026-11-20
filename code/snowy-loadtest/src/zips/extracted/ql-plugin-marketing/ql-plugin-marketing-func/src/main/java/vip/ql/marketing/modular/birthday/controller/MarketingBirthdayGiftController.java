/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.birthday.controller;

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
import vip.ql.marketing.modular.birthday.entity.MarketingBirthdayGift;
import vip.ql.marketing.modular.birthday.param.*;
import vip.ql.marketing.modular.birthday.service.MarketingBirthdayGiftService;

import java.util.List;

/**
 * 生日有礼控制器
 *
 * @author lyq
 **/
@Tag(name = "生日有礼控制器")
@RestController
@Validated
public class MarketingBirthdayGiftController {

    @Resource
    private MarketingBirthdayGiftService marketingBirthdayGiftService;

    @Operation(summary = "获取生日有礼分页")
    @SaCheckPermission("/marketing/birthday/page")
    @GetMapping("/marketing/birthday/page")
    public CommonResult<Page<MarketingBirthdayGift>> page(MarketingBirthdayGiftPageParam param) {
        return CommonResult.data(marketingBirthdayGiftService.page(param));
    }

    @Operation(summary = "添加生日有礼")
    @CommonLog("添加生日有礼")
    @SaCheckPermission("/marketing/birthday/add")
    @PostMapping("/marketing/birthday/add")
    public CommonResult<String> add(@RequestBody @Valid MarketingBirthdayGiftAddParam param) {
        marketingBirthdayGiftService.add(param);
        return CommonResult.ok();
    }

    @Operation(summary = "编辑生日有礼")
    @CommonLog("编辑生日有礼")
    @SaCheckPermission("/marketing/birthday/edit")
    @PostMapping("/marketing/birthday/edit")
    public CommonResult<String> edit(@RequestBody @Valid MarketingBirthdayGiftEditParam param) {
        marketingBirthdayGiftService.edit(param);
        return CommonResult.ok();
    }

    @Operation(summary = "删除生日有礼")
    @CommonLog("删除生日有礼")
    @SaCheckPermission("/marketing/birthday/delete")
    @PostMapping("/marketing/birthday/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                       List<MarketingBirthdayGiftIdParam> paramList) {
        marketingBirthdayGiftService.delete(paramList);
        return CommonResult.ok();
    }

    @Operation(summary = "获取生日有礼详情")
    @SaCheckPermission("/marketing/birthday/detail")
    @GetMapping("/marketing/birthday/detail")
    public CommonResult<MarketingBirthdayGift> detail(@Valid MarketingBirthdayGiftIdParam param) {
        return CommonResult.data(marketingBirthdayGiftService.detail(param));
    }

    @Operation(summary = "修改生日有礼状态")
    @CommonLog("修改生日有礼状态")
    @SaCheckPermission("/marketing/birthday/changeStatus")
    @PostMapping("/marketing/birthday/changeStatus")
    public CommonResult<String> changeStatus(@RequestBody @Valid MarketingBirthdayGiftChangeStatusParam param) {
        marketingBirthdayGiftService.changeStatus(param);
        return CommonResult.ok();
    }
}
