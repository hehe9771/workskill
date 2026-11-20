/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.points.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.member.modular.points.entity.MemberPointsLog;
import vip.ql.member.modular.points.param.MemberPointsLogPageParam;
import vip.ql.member.modular.points.service.MemberPointsLogService;

import java.io.IOException;

/**
 * 会员积分流水控制器
 *
 * @author lyq
 */
@Tag(name = "会员积分流水控制器")
@RestController
@Validated
public class MemberPointsLogController {

    @Resource
    private MemberPointsLogService memberPointsLogService;

    @Operation(summary = "积分流水分页")
    @SaCheckPermission("/member/pointsLog/page")
    @GetMapping("/member/pointsLog/page")
    public CommonResult<Page<MemberPointsLog>> page(MemberPointsLogPageParam pageParam) {
        return CommonResult.data(memberPointsLogService.page(pageParam));
    }

    @Operation(summary = "导出积分流水")
    @CommonLog("导出积分流水")
    @SaCheckPermission("/member/pointsLog/export")
    @PostMapping(value = "/member/pointsLog/export", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void export(@RequestBody MemberPointsLogPageParam pageParam, HttpServletResponse response) throws IOException {
        memberPointsLogService.export(pageParam, response);
    }
}
