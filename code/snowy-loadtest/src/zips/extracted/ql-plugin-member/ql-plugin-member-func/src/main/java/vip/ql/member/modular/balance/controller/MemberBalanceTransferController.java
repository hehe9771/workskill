/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.auth.core.annotation.SaClientCheckLogin;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.common.util.ClientRequestInfoUtil;
import vip.ql.member.modular.balance.entity.MemberBalanceTransfer;
import vip.ql.member.modular.balance.param.MemberBalanceClientTransferParam;
import vip.ql.member.modular.balance.param.MemberBalanceTransferPageParam;
import vip.ql.member.modular.balance.param.MemberBalanceTransferParam;
import vip.ql.member.modular.balance.result.MemberBalanceGiftConfigResult;
import vip.ql.member.modular.balance.result.MemberBalanceLookupResult;
import vip.ql.member.modular.balance.result.MemberBalanceTransferClientResult;
import vip.ql.member.modular.balance.result.MemberBalanceTransferSummaryResult;
import vip.ql.member.modular.balance.service.MemberBalanceTransferService;
import vip.ql.member.modular.balance.service.MemberBalanceAsyncTransferService;
import vip.ql.member.modular.balance.service.MemberClientBalanceGiftService;

import java.io.IOException;
import java.util.List;

/**
 * 会员余额转账控制器
 *
 * @author lyq
 */
@Tag(name = "会员余额转账控制器")
@RestController
@Validated
public class MemberBalanceTransferController {

    @Resource
    private MemberBalanceTransferService memberBalanceTransferService;

    @Resource
    private MemberBalanceAsyncTransferService memberBalanceAsyncTransferService;

    @Resource
    private MemberClientBalanceGiftService memberClientBalanceGiftService;

    @Operation(summary = "余额转账记录分页")
    @SaCheckPermission("/member/balanceTransfer/page")
    @GetMapping("/member/balanceTransfer/page")
    public CommonResult<Page<MemberBalanceTransfer>> page(MemberBalanceTransferPageParam pageParam) {
        return CommonResult.data(memberBalanceTransferService.page(pageParam));
    }

    @Operation(summary = "余额转账记录导出")
    @CommonLog("余额转账记录导出")
    @SaCheckPermission("/member/balanceTransfer/export")
    @PostMapping(value = "/member/balanceTransfer/export", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void export(@RequestBody MemberBalanceTransferPageParam pageParam, HttpServletResponse response) throws IOException {
        memberBalanceTransferService.export(pageParam, response);
    }

    @Operation(summary = "余额转账统计")
    @SaCheckPermission("/member/balanceTransfer/summary")
    @GetMapping("/member/balanceTransfer/summary")
    public CommonResult<MemberBalanceTransferSummaryResult> summary(MemberBalanceTransferPageParam pageParam) {
        return CommonResult.data(memberBalanceTransferService.summary(pageParam));
    }

    @Operation(summary = "发起余额转账")
    @CommonLog("会员余额转账")
    @SaCheckPermission("/member/balanceTransfer/transfer")
    @PostMapping("/member/balanceTransfer/transfer")
    public CommonResult<MemberBalanceTransfer> transfer(@RequestBody @Valid MemberBalanceTransferParam param,
                                                         HttpServletRequest request) {
        fillRequestInfo(param, request);
        return CommonResult.data(memberBalanceAsyncTransferService.submitMemberWallet(param));
    }

    @Operation(summary = "批量处理待入账转账")
    @CommonLog("批量处理会员余额转账")
    @SaCheckPermission("/member/balanceTransfer/batchProcess")
    @PostMapping("/member/balanceTransfer/batchProcess")
    public CommonResult<String> batchProcess(@RequestBody List<Long> ids) {
        ids.stream().filter(java.util.Objects::nonNull).distinct()
                .forEach(id -> memberBalanceAsyncTransferService.processOne(String.valueOf(id)));
        return CommonResult.ok();
    }

    @Operation(summary = "C端余额转账记录")
    @SaClientCheckLogin
    @GetMapping("/member/client/balanceTransfer/page")
    public CommonResult<Page<MemberBalanceTransferClientResult>> clientPage(MemberBalanceTransferPageParam pageParam) {
        Long userId = Long.valueOf(StpClientUtil.getLoginIdAsString());
        Page<MemberBalanceTransfer> source = memberBalanceTransferService.clientPage(userId, pageParam);
        Page<MemberBalanceTransferClientResult> result = new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        result.setRecords(source.getRecords().stream()
                .map(item -> MemberBalanceTransferClientResult.from(item, userId)).toList());
        return CommonResult.data(result);
    }

    @Operation(summary = "C端转赠开关配置")
    @SaClientCheckLogin
    @GetMapping("/member/client/balanceTransfer/giftConfig")
    public CommonResult<MemberBalanceGiftConfigResult> giftConfig() {
        return CommonResult.data(memberClientBalanceGiftService.giftConfig());
    }

    @Operation(summary = "C端转赠收款人查询（用户编码）")
    @SaClientCheckLogin
    @GetMapping("/member/client/balanceTransfer/lookup")
    public CommonResult<MemberBalanceLookupResult> clientLookup(
            @RequestParam Long toUserId) {
        return CommonResult.data(memberBalanceAsyncTransferService.lookup(
                Long.valueOf(StpClientUtil.getLoginIdAsString()), toUserId));
    }

    @Operation(summary = "C端发起余额转账")
    @CommonLog("C端会员余额转账")
    @SaClientCheckLogin
    @PostMapping("/member/client/balanceTransfer/transfer")
    public CommonResult<MemberBalanceTransferClientResult> clientTransfer(
            @RequestBody @Valid MemberBalanceClientTransferParam param, HttpServletRequest request) {
        Long userId = Long.valueOf(StpClientUtil.getLoginIdAsString());
        MemberBalanceTransferParam transferParam = param.toTransferParam();
        fillRequestInfo(transferParam, request);
        MemberBalanceTransfer transfer = memberClientBalanceGiftService.submitPersonal(userId, transferParam);
        return CommonResult.data(MemberBalanceTransferClientResult.from(transfer, userId));
    }

    private void fillRequestInfo(MemberBalanceTransferParam param, HttpServletRequest request) {
        param.setClientIp(ClientRequestInfoUtil.clientIp(request));
        param.setDeviceId(ClientRequestInfoUtil.deviceId(request));
    }
}
