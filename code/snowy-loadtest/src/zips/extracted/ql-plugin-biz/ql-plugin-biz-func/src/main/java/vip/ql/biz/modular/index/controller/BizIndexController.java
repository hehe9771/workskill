/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.index.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.biz.modular.index.param.BizIndexNoticeIdParam;
import vip.ql.biz.modular.index.param.BizIndexNoticeListParam;
import vip.ql.biz.modular.index.param.BizIndexSlideshowListParam;
import vip.ql.biz.modular.index.result.BizIndexNoticeListResult;
import vip.ql.biz.modular.index.result.BizIndexSlideshowDetailResult;
import vip.ql.biz.modular.index.result.BizIndexSlideshowListResult;
import vip.ql.biz.modular.index.service.BizIndexService;
import vip.ql.biz.modular.notice.entity.BizNotice;
import vip.ql.common.pojo.CommonResult;

import java.util.List;

/**
 * 业务首页控制器
 *
 * @author yubaoshan
 */
@Tag(name = "业务首页控制器")
@RestController
@Validated
public class BizIndexController {

    @Resource
    private BizIndexService bizIndexService;

    /**
     * 获取轮播图列表
     *
     * @author yubaoshan
     * @date 2026/7/30 14:18
     */
    @Operation(summary = "获取轮播图列表")
    @GetMapping("/biz/index/slideshow/list")
    public CommonResult<List<BizIndexSlideshowListResult>> slideshowListByPlace(@Valid BizIndexSlideshowListParam bizIndexSlideshowListParam) {
        return CommonResult.data(bizIndexService.slideshowListByPlace(bizIndexSlideshowListParam));
    }

    /**
     * 获取通知公告分页
     *
     * @author yubaoshan
     * @date 2026/7/12 10:00
     */
    @Operation(summary = "获取通知公告分页")
    @GetMapping("/biz/index/notice/page")
    public CommonResult<Page<BizNotice>> noticePage(BizIndexNoticeListParam bizIndexNoticeListParam) {
        return CommonResult.data(bizIndexService.noticePage(bizIndexNoticeListParam));
    }

    /**
     * 获取通知公告列表
     *
     * @author yubaoshan
     * @date 2026/7/27 15:00
     */
    @Operation(summary = "获取通知公告列表")
    @GetMapping("/biz/index/notice/list")
    public CommonResult<List<BizIndexNoticeListResult>> noticeListByLimit(BizIndexNoticeListParam bizIndexNoticeListParam) {
        return CommonResult.data(bizIndexService.noticeListByLimit(bizIndexNoticeListParam));
    }

    /**
     * 获取通知公告详情
     *
     * @author yubaoshan
     * @date 2026/8/18 9:51
     */
    @Operation(summary = "获取通知公告详情")
    @GetMapping("/biz/index/notice/detail")
    public CommonResult<BizIndexSlideshowDetailResult> noticeDetailById(@Valid BizIndexNoticeIdParam bizIndexNoticeIdParam) {
        return CommonResult.data(bizIndexService.noticeDetailById(bizIndexNoticeIdParam));
    }
}
