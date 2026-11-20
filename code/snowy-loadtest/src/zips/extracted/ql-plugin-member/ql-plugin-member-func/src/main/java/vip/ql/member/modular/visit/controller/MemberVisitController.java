package vip.ql.member.modular.visit.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import cn.dev33.satoken.annotation.SaCheckPermission;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.common.exception.CommonException;
import vip.ql.common.pojo.CommonResult;
import vip.ql.member.modular.visit.param.MemberVisitPageParam;
import vip.ql.member.modular.visit.param.MemberVisitParam;
import vip.ql.member.modular.visit.result.MemberVisitResult;
import vip.ql.member.modular.visit.service.MemberVisitService;

/**
 * 访问足迹。C端可匿名上报，后台按会员子表查询。
 */
@Slf4j
@Tag(name = "访问足迹")
@RestController
@Validated
public class MemberVisitController {

    @Resource
    private MemberVisitService memberVisitService;

    @Operation(summary = "上报访问或足迹")
    @PostMapping("/member/client/visit")
    public CommonResult<String> visit(@RequestBody(required = false) MemberVisitParam param) {
        Long userId = 0L;
        try {
            if (StpClientUtil.isLogin()) {
                userId = StpClientUtil.getLoginIdAsLong();
            }
        } catch (RuntimeException ignored) {
            userId = 0L;
        }
        try {
            memberVisitService.record(userId, param);
        } catch (RuntimeException ex) {
            log.error("visit enqueue failed, userId={}", userId, ex);
        }
        return CommonResult.ok();
    }

    @Operation(summary = "会员访问足迹")
    @SaCheckPermission("/member/user/detail")
    @GetMapping("/member/user/visit/page")
    public CommonResult<Page<MemberVisitResult>> page(MemberVisitPageParam param) {
        if (param == null || param.getUserId() == null || StrUtil.hasBlank(param.getStartTime(), param.getEndTime())) {
            throw new CommonException("请指定会员和时间范围");
        }
        return CommonResult.data(memberVisitService.page(param));
    }
}
