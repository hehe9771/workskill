/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.shop.modular.meeting.entity.ShopMeeting;
import vip.ql.shop.modular.meeting.param.ShopMeetingAddParam;
import vip.ql.shop.modular.meeting.param.ShopMeetingAttendeePageParam;
import vip.ql.shop.modular.meeting.param.ShopMeetingEditParam;
import vip.ql.shop.modular.meeting.param.ShopMeetingIdParam;
import vip.ql.shop.modular.meeting.param.ShopMeetingPageParam;
import vip.ql.shop.modular.meeting.result.ShopMeetingAttendeeRow;
import vip.ql.shop.modular.meeting.service.ShopMeetingAttendeeService;
import vip.ql.shop.modular.meeting.service.ShopMeetingService;
import vip.ql.shop.modular.meeting.service.ShopMeetingSignupService;

import java.io.IOException;
import java.util.List;

/**
 * 会议管理控制器
 **/
@Tag(name = "会议管理控制器")
@RestController
@Validated
public class ShopMeetingController {

    @Resource
    private ShopMeetingService shopMeetingService;

    @Resource
    private ShopMeetingAttendeeService shopMeetingAttendeeService;

    @Resource
    private ShopMeetingSignupService shopMeetingSignupService;

    /**
     * 获取会议分页
     */
    @Operation(summary = "获取会议分页")
    @SaCheckPermission("/shop/meeting/page")
    @GetMapping("/shop/meeting/page")
    public CommonResult<Page<ShopMeeting>> page(ShopMeetingPageParam shopMeetingPageParam) {
        return CommonResult.data(shopMeetingService.page(shopMeetingPageParam));
    }

    /**
     * 添加会议
     */
    @Operation(summary = "添加会议")
    @CommonLog("添加会议")
    @SaCheckPermission("/shop/meeting/add")
    @PostMapping("/shop/meeting/add")
    public CommonResult<String> add(@RequestBody @Valid ShopMeetingAddParam shopMeetingAddParam) {
        shopMeetingService.add(shopMeetingAddParam);
        return CommonResult.ok();
    }

    /**
     * 编辑会议
     */
    @Operation(summary = "编辑会议")
    @CommonLog("编辑会议")
    @SaCheckPermission("/shop/meeting/edit")
    @PostMapping("/shop/meeting/edit")
    public CommonResult<String> edit(@RequestBody @Valid ShopMeetingEditParam shopMeetingEditParam) {
        shopMeetingService.edit(shopMeetingEditParam);
        return CommonResult.ok();
    }

    /**
     * 删除会议
     */
    @Operation(summary = "删除会议")
    @CommonLog("删除会议")
    @SaCheckPermission("/shop/meeting/delete")
    @PostMapping("/shop/meeting/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                                   List<ShopMeetingIdParam> shopMeetingIdParamList) {
        shopMeetingService.delete(shopMeetingIdParamList);
        return CommonResult.ok();
    }

    /**
     * 获取会议详情
     */
    @Operation(summary = "获取会议详情")
    @SaCheckPermission("/shop/meeting/detail")
    @GetMapping("/shop/meeting/detail")
    public CommonResult<ShopMeeting> detail(@Valid ShopMeetingIdParam shopMeetingIdParam) {
        return CommonResult.data(shopMeetingService.detail(shopMeetingIdParam));
    }

    /**
     * 获取已确认且仍占用名额的参会人
     */
    @Operation(summary = "获取参会人分页")
    @SaCheckPermission("/shop/meeting/attendee/page")
    @GetMapping("/shop/meeting/attendee/page")
    public CommonResult<Page<ShopMeetingAttendeeRow>> attendeePage(ShopMeetingAttendeePageParam pageParam) {
        return CommonResult.data(shopMeetingAttendeeService.page(pageParam));
    }

    /**
     * 导出当前会议已确认且仍占用名额的参会人
     */
    @Operation(summary = "导出参会人")
    @SaCheckPermission("/shop/meeting/attendee/export")
    @GetMapping(value = "/shop/meeting/attendee/export", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void attendeeExport(@RequestParam("meetingId") Long meetingId, HttpServletResponse response) throws IOException {
        shopMeetingAttendeeService.export(meetingId, response);
    }

    /**
     * 取消报名。入参是报名 id。
     */
    @Operation(summary = "取消报名")
    @CommonLog("取消报名")
    @SaCheckPermission("/shop/meeting/cancel")
    @PostMapping("/shop/meeting/cancel")
    public CommonResult<String> cancel(@RequestBody @Valid ShopMeetingIdParam shopMeetingIdParam) {
        shopMeetingSignupService.cancel(shopMeetingIdParam.getId());
        return CommonResult.ok();
    }
}
