/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.controller;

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
import vip.ql.member.modular.balance.entity.MemberBalanceLog;
import vip.ql.member.modular.balance.param.MemberBalanceLogPageParam;
import vip.ql.member.modular.balance.service.MemberBalanceLogService;

import java.io.IOException;

/**
 * 会员余额流水控制器
 *
 * @author lyq
 */
@Tag(name = "会员余额流水控制器")
@RestController
@Validated
public class MemberBalanceLogController {

    @Resource
    private MemberBalanceLogService memberBalanceLogService;

    @Operation(summary = "余额流水分页")
    @SaCheckPermission("/member/balanceLog/page")
    @GetMapping("/member/balanceLog/page")
    public CommonResult<Page<MemberBalanceLog>> page(MemberBalanceLogPageParam pageParam) {
        return CommonResult.data(memberBalanceLogService.page(pageParam));
    }

    @Operation(summary = "导出余额流水")
    @CommonLog("导出余额流水")
    @SaCheckPermission("/member/balanceLog/export")
    @PostMapping(value = "/member/balanceLog/export", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void export(@RequestBody MemberBalanceLogPageParam pageParam, HttpServletResponse response) throws IOException {
        memberBalanceLogService.export(pageParam, response);
    }
}
