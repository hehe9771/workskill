/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.index.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.Valid;
import vip.ql.biz.modular.index.param.BizIndexNoticeIdParam;
import vip.ql.biz.modular.index.param.BizIndexNoticeListParam;
import vip.ql.biz.modular.index.param.BizIndexSlideshowListParam;
import vip.ql.biz.modular.index.result.BizIndexNoticeListResult;
import vip.ql.biz.modular.index.result.BizIndexSlideshowDetailResult;
import vip.ql.biz.modular.index.result.BizIndexSlideshowListResult;
import vip.ql.biz.modular.notice.entity.BizNotice;

import java.util.List;

/**
 * 业务首页Service接口
 *
 * @author yubaoshan
 */
public interface BizIndexService {

    /**
     * 获取轮播图列表
     *
     * @author yubaoshan
     * @date 2026/7/27 11:42
     */
    List<BizIndexSlideshowListResult> slideshowListByPlace(BizIndexSlideshowListParam bizIndexSlideshowListParam);

    /**
     * 获取通知公告分页
     *
     * @author yubaoshan
     * @date 2026/7/23 16:06
     */
    Page<BizNotice> noticePage(BizIndexNoticeListParam bizIndexNoticeListParam);

    /**
     * 获取通知公告列表
     *
     * @author yubaoshan
     * @date 2026/8/13 17:18
     */
    List<BizIndexNoticeListResult> noticeListByLimit(@Valid BizIndexNoticeListParam bizIndexNoticeListParam);

    /**
     * 获取通知公告详情
     *
     * @author yubaoshan
     * @date 2026/6/4 9:54
     */
    BizIndexSlideshowDetailResult noticeDetailById(BizIndexNoticeIdParam bizIndexNoticeIdParam);
}
