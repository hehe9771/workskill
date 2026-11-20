/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.param.*;
import vip.ql.member.modular.user.result.MemberUserCashPageResult;
import vip.ql.member.modular.user.result.MemberUserCommissionItemResult;
import vip.ql.member.modular.user.result.MemberUserBriefResult;
import vip.ql.member.modular.user.result.MemberUserDetailResult;
import vip.ql.member.modular.user.result.MemberUserLotteryDetailResult;
import vip.ql.member.modular.user.result.MemberUserLotteryItemResult;
import vip.ql.member.modular.user.result.MemberUserAssetStatResult;
import vip.ql.member.modular.user.result.MemberUserLotteryStatResult;
import vip.ql.member.modular.user.service.MemberUserExtService;
import vip.ql.member.modular.user.service.MemberUserService;
import vip.ql.order.modular.manage.param.ShopOrderPageParam;
import vip.ql.order.modular.manage.result.ShopOrderManagePageWrapResult;

import java.io.IOException;

/**
 * 会员控制器
 *
 * @author lyq
 */
@Tag(name = "会员控制器")
@RestController
@Validated
public class MemberUserController {

    @Resource
    private MemberUserService memberUserService;

    @Resource
    private MemberUserExtService memberUserExtService;

    @Resource
    private vip.ql.member.modular.referrer.service.MemberReferrerService memberReferrerService;

    @Resource
    private vip.ql.member.modular.team.service.MemberTeamReadService memberTeamReadService;

    @Operation(summary = "获取会员分页")
    @SaCheckPermission("/member/user/page")
    @GetMapping("/member/user/page")
    public CommonResult<Page<MemberUserExt>> page(MemberUserPageParam pageParam) {
        return CommonResult.data(memberUserService.page(pageParam));
    }

    @Operation(summary = "导出会员列表")
    @CommonLog("导出会员列表")
    @SaCheckPermission("/member/user/export")
    @PostMapping(value = "/member/user/export", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void export(@RequestBody MemberUserPageParam pageParam, HttpServletResponse response) throws IOException {
        memberUserService.export(pageParam, response);
    }

    @Operation(summary = "获取会员游标分页")
    @SaCheckPermission("/member/user/page")
    @GetMapping("/member/user/cursor")
    public CommonResult<vip.ql.member.modular.user.result.MemberUserCursorResult> cursor(
            @Valid MemberUserCursorParam cursorParam) {
        return CommonResult.data(memberUserService.cursorPage(cursorParam));
    }

    @Operation(summary = "当前页会员抽奖汇总")
    @SaCheckPermission("/member/user/page")
    @PostMapping("/member/user/lotteryStats")
    public CommonResult<java.util.List<MemberUserLotteryStatResult>> lotteryStats(
            @RequestBody(required = false) java.util.List<Long> userIds) {
        return CommonResult.data(memberUserService.lotteryStats(userIds));
    }

    @Operation(summary = "当前页会员青元宝与现金收益")
    @SaCheckPermission("/member/user/page")
    @PostMapping("/member/user/assetStats")
    public CommonResult<java.util.List<MemberUserAssetStatResult>> assetStats(
            @RequestBody(required = false) java.util.List<Long> userIds) {
        return CommonResult.data(memberUserService.assetStats(userIds));
    }

    @Operation(summary = "获取会员数量（轻量，无富化）")
    @SaCheckPermission("/member/user/page")
    @GetMapping("/member/user/count")
    public CommonResult<Long> count(MemberUserPageParam pageParam) {
        return CommonResult.data(memberUserService.count(pageParam));
    }

    @Operation(summary = "调整会员余额")
    @CommonLog("调整会员余额")
    @SaCheckPermission("/member/user/adjustBalance")
    @PostMapping("/member/user/adjustBalance")
    public CommonResult<String> adjustBalance(@RequestBody @Valid MemberUserAdjustBalanceParam param) {
        memberUserExtService.adjustBalance(param);
        return CommonResult.ok();
    }

    @Operation(summary = "调整会员积分")
    @CommonLog("调整会员积分")
    @SaCheckPermission("/member/user/adjustPoints")
    @PostMapping("/member/user/adjustPoints")
    public CommonResult<String> adjustPoints(@RequestBody @Valid MemberUserAdjustPointsParam param) {
        memberUserExtService.adjustPoints(param);
        return CommonResult.ok();
    }

    @Operation(summary = "更新会员备注")
    @CommonLog("更新会员备注")
    @SaCheckPermission("/member/user/updateRemark")
    @PostMapping("/member/user/updateRemark")
    public CommonResult<String> updateRemark(@RequestBody @Valid MemberUserUpdateRemarkParam param) {
        memberUserExtService.updateRemark(param);
        return CommonResult.ok();
    }

    @Operation(summary = "批量修改会员")
    @CommonLog("批量修改会员")
    @SaCheckPermission("/member/user/batchUpdate")
    @PostMapping("/member/user/batchUpdate")
    public CommonResult<String> batchUpdate(@RequestBody @Valid MemberUserBatchUpdateParam param) {
        memberUserExtService.batchUpdate(param);
        return CommonResult.ok();
    }

    @Operation(summary = "更新会员角色与区域")
    @CommonLog("更新会员角色与区域")
    @SaCheckPermission("/member/user/updateRole")
    @PostMapping("/member/user/updateRole")
    public CommonResult<String> updateRole(@RequestBody @Valid MemberUserUpdateRoleParam param) {
        memberUserExtService.updateRole(param);
        return CommonResult.ok();
    }

    @Operation(summary = "删除会员")
    @CommonLog("删除会员")
    @SaCheckPermission("/member/user/delete")
    @PostMapping("/member/user/delete")
    public CommonResult<String> delete(@RequestBody @Valid MemberUserIdParam param) {
        memberUserExtService.softDelete(param);
        return CommonResult.ok();
    }

    @Operation(summary = "修改会员登录密码")
    @CommonLog("修改会员登录密码")
    @SaCheckPermission("/member/user/page")
    @PostMapping("/member/user/resetPassword")
    public CommonResult<String> resetPassword(@RequestBody @Valid MemberUserResetPasswordParam param) {
        memberUserExtService.resetPassword(param);
        return CommonResult.ok();
    }

    @Operation(summary = "编辑会员基础信息")
    @CommonLog("编辑会员基础信息")
    @SaCheckPermission("/member/user/editBasic")
    @PostMapping("/member/user/editBasic")
    public CommonResult<String> editBasic(@RequestBody @Valid MemberUserEditBasicParam param) {
        memberUserExtService.editBasic(param);
        return CommonResult.ok();
    }

    @Operation(summary = "绑定推荐人")
    @CommonLog("绑定推荐人")
    @SaCheckPermission("/member/user/bindReferrer")
    @PostMapping("/member/user/bindReferrer")
    public CommonResult<vip.ql.member.modular.team.result.MemberRebindResult> bindReferrer(
            @RequestBody @Valid MemberUserBindReferrerParam param) {
        return CommonResult.data(memberReferrerService.bindReferrer(param));
    }

    @Operation(summary = "获取会员详情")
    @SaCheckPermission("/member/user/detail")
    @GetMapping("/member/user/detail")
    public CommonResult<MemberUserDetailResult> detail(@Valid MemberUserIdParam param) {
        return CommonResult.data(memberUserService.detail(param.getUserId()));
    }

    @Operation(summary = "按用户编码查询会员")
    @SaCheckPermission("/member/user/detail")
    @GetMapping("/member/user/briefByCid")
    public CommonResult<MemberUserBriefResult> briefByCid(@RequestParam("cid") String cid) {
        return CommonResult.data(memberUserService.briefByCid(cid));
    }

    @Operation(summary = "会员提现记录")
    @SaCheckPermission("/member/user/detail")
    @GetMapping("/member/user/cashPage")
    public CommonResult<MemberUserCashPageResult> cashPage(@Valid MemberUserCashPageParam pageParam) {
        return CommonResult.data(memberUserService.cashPage(pageParam));
    }

    @Operation(summary = "获取会员团队统计（O(1)）")
    @SaCheckPermission("/member/user/team/stat")
    @GetMapping("/member/user/team/stat")
    public CommonResult<vip.ql.member.modular.team.result.MemberTeamStatResult> teamStat(
            @Valid MemberUserIdParam param) {
        return CommonResult.data(memberTeamReadService.teamStat(param.getUserId()));
    }

    @Operation(summary = "获取会员团队成员闭包 keyset 分页")
    @SaCheckPermission("/member/user/team/members")
    @GetMapping("/member/user/team/members")
    public CommonResult<java.util.List<vip.ql.member.modular.team.result.MemberTeamMemberItemResult>> teamMembers(
            @Valid vip.ql.member.modular.team.param.MemberTeamMembersParam param) {
        return CommonResult.data(memberTeamReadService.teamMembers(param));
    }

    @Operation(summary = "会员佣金明细分页")
    @SaCheckPermission("/member/user/detail")
    @GetMapping("/member/user/commissionPage")
    public CommonResult<Page<MemberUserCommissionItemResult>> commissionPage(@Valid MemberUserCommissionPageParam pageParam) {
        return CommonResult.data(memberUserService.commissionPage(pageParam));
    }

    @Operation(summary = "会员积分兑换订单分页")
    @SaCheckPermission("/member/user/detail")
    @GetMapping("/member/user/pointsExchangePage")
    public CommonResult<ShopOrderManagePageWrapResult> pointsExchangePage(ShopOrderPageParam pageParam) {
        return CommonResult.data(memberUserService.pointsExchangePage(pageParam));
    }

    @Operation(summary = "会员抽奖机会分页")
    @SaCheckPermission("/member/user/detail")
    @GetMapping("/member/user/lotteryPage")
    public CommonResult<Page<MemberUserLotteryItemResult>> lotteryPage(@Valid MemberUserLotteryPageParam pageParam) {
        return CommonResult.data(memberUserService.lotteryPage(pageParam));
    }

    @Operation(summary = "会员抽奖明细")
    @SaCheckPermission("/member/user/detail")
    @GetMapping("/member/user/lotteryDetail")
    public CommonResult<MemberUserLotteryDetailResult> lotteryDetail(@Valid MemberUserLotteryDetailParam param) {
        return CommonResult.data(memberUserService.lotteryDetail(param));
    }
}
