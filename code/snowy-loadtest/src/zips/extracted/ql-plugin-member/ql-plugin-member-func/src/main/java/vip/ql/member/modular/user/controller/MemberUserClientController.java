/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.controller;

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
import vip.ql.auth.core.annotation.SaClientCheckLogin;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.common.pojo.CommonResult;
import vip.ql.member.modular.balance.entity.MemberBalanceLog;
import vip.ql.member.modular.balance.param.MemberBalanceLogPageParam;
import vip.ql.member.modular.balance.result.MemberBalanceLogClientResult;
import vip.ql.member.modular.balance.service.MemberBalanceLogService;
import vip.ql.member.modular.log.param.MemberLogCursorParam;
import vip.ql.member.modular.log.result.MemberLogCursorResult;
import vip.ql.member.modular.points.entity.MemberPointsLog;
import vip.ql.member.modular.points.param.MemberPointsLogPageParam;
import vip.ql.member.modular.points.result.MemberPointsLogClientResult;
import vip.ql.member.modular.points.service.MemberPointsLogService;
import vip.ql.member.modular.referrerchange.param.MemberReferrerKeywordParam;
import vip.ql.member.modular.referrerchange.service.MemberReferrerChangeService;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.param.MemberUserPageParam;
import vip.ql.member.modular.user.result.MemberClientProfileResult;
import vip.ql.member.modular.user.service.MemberUserExtService;
import vip.ql.member.modular.user.service.MemberUserService;
import vip.ql.member.modular.voucher.entity.MemberVoucherLog;
import vip.ql.member.modular.voucher.param.MemberVoucherLogPageParam;
import vip.ql.member.modular.voucher.result.MemberVoucherLogClientResult;
import vip.ql.member.modular.voucher.service.MemberVoucherLogService;

/**
 * C端会员控制器
 *
 * @author lyq
 */
@Tag(name = "C端会员控制器")
@RestController
@Validated
public class MemberUserClientController {

    @Resource
    private MemberUserExtService memberUserExtService;

    @Resource
    private MemberUserService memberUserService;

    @Resource
    private MemberReferrerChangeService memberReferrerChangeService;

    @Resource
    private MemberBalanceLogService memberBalanceLogService;

    @Resource
    private MemberPointsLogService memberPointsLogService;

    @Resource
    private MemberVoucherLogService memberVoucherLogService;

    @Operation(summary = "C端我的团队")
    @SaClientCheckLogin
    @GetMapping("/member/client/team/page")
    public CommonResult<Page<MemberUserExt>> teamPage(MemberUserPageParam pageParam) {
        if (pageParam == null) {
            pageParam = new MemberUserPageParam();
        }
        pageParam.setTeamAncestorUserId(Long.valueOf(StpClientUtil.getLoginIdAsString()));
        return CommonResult.data(memberUserService.page(pageParam));
    }

    @Operation(summary = "C端会员资料")
    @SaClientCheckLogin
    @GetMapping("/member/client/profile")
    public CommonResult<MemberClientProfileResult> profile() {
        return CommonResult.data(memberUserExtService.getProfile(Long.valueOf(StpClientUtil.getLoginIdAsString())));
    }

    @Operation(summary = "C端绑定推荐人")
    @SaClientCheckLogin
    @PostMapping("/member/client/referrer/bind")
    public CommonResult<String> bindReferrer(@RequestBody @Valid MemberReferrerKeywordParam param) {
        memberReferrerChangeService.bindByKeyword(Long.valueOf(StpClientUtil.getLoginIdAsString()), param.getKeyword());
        return CommonResult.ok();
    }

    @Operation(summary = "C端提交推荐人变更审核")
    @SaClientCheckLogin
    @PostMapping("/member/client/referrer/change")
    public CommonResult<String> changeReferrer(@RequestBody @Valid MemberReferrerKeywordParam param) {
        memberReferrerChangeService.submitChange(Long.valueOf(StpClientUtil.getLoginIdAsString()), param.getKeyword());
        return CommonResult.ok();
    }

    @Operation(summary = "C端余额流水")
    @SaClientCheckLogin
    @GetMapping("/member/client/balanceLog/page")
    public CommonResult<Page<MemberBalanceLogClientResult>> balanceLogPage(MemberBalanceLogPageParam pageParam) {
        Page<MemberBalanceLog> source = memberBalanceLogService
                .clientPage(Long.valueOf(StpClientUtil.getLoginIdAsString()), pageParam);
        Page<MemberBalanceLogClientResult> result = new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        result.setRecords(source.getRecords().stream().map(MemberBalanceLogClientResult::from).toList());
        return CommonResult.data(result);
    }

    @Operation(summary = "C端余额流水游标分页")
    @SaClientCheckLogin
    @GetMapping("/member/client/balanceLog/cursor")
    public CommonResult<MemberLogCursorResult<MemberBalanceLogClientResult>> balanceLogCursor(
            @Valid MemberLogCursorParam cursorParam) {
        MemberLogCursorResult<MemberBalanceLog> source = memberBalanceLogService
                .clientCursor(Long.valueOf(StpClientUtil.getLoginIdAsString()), cursorParam);
        return CommonResult.data(new MemberLogCursorResult<>(
                source.getRecords().stream().map(MemberBalanceLogClientResult::from).toList(),
                source.getNextCursor(), source.isHasMore()));
    }

    @Operation(summary = "C端积分流水")
    @SaClientCheckLogin
    @GetMapping("/member/client/pointsLog/page")
    public CommonResult<Page<MemberPointsLogClientResult>> pointsLogPage(MemberPointsLogPageParam pageParam) {
        Page<MemberPointsLog> source = memberPointsLogService
                .clientPage(Long.valueOf(StpClientUtil.getLoginIdAsString()), pageParam);
        Page<MemberPointsLogClientResult> result = new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        result.setRecords(source.getRecords().stream().map(MemberPointsLogClientResult::from).toList());
        return CommonResult.data(result);
    }

    @Operation(summary = "C端积分流水游标分页")
    @SaClientCheckLogin
    @GetMapping("/member/client/pointsLog/cursor")
    public CommonResult<MemberLogCursorResult<MemberPointsLogClientResult>> pointsLogCursor(
            @Valid MemberLogCursorParam cursorParam) {
        MemberLogCursorResult<MemberPointsLog> source = memberPointsLogService
                .clientCursor(Long.valueOf(StpClientUtil.getLoginIdAsString()), cursorParam);
        return CommonResult.data(new MemberLogCursorResult<>(
                source.getRecords().stream().map(MemberPointsLogClientResult::from).toList(),
                source.getNextCursor(), source.isHasMore()));
    }

    @Operation(summary = "C端抵扣券流水")
    @SaClientCheckLogin
    @GetMapping("/member/client/voucher/records")
    public CommonResult<Page<MemberVoucherLogClientResult>> voucherRecords(MemberVoucherLogPageParam pageParam) {
        Page<MemberVoucherLog> source = memberVoucherLogService
                .clientPage(Long.valueOf(StpClientUtil.getLoginIdAsString()), pageParam);
        Page<MemberVoucherLogClientResult> result =
                new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        result.setRecords(source.getRecords().stream().map(MemberVoucherLogClientResult::from).toList());
        return CommonResult.data(result);
    }
}
