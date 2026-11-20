/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.notice.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.biz.modular.notice.entity.BizNotice;
import vip.ql.biz.modular.notice.param.BizNoticeAddParam;
import vip.ql.biz.modular.notice.param.BizNoticeEditParam;
import vip.ql.biz.modular.notice.param.BizNoticeIdParam;
import vip.ql.biz.modular.notice.param.BizNoticePageParam;

import java.util.List;

/**
 * 通知公告Service接口
 *
 * @author yubaoshan
 **/
public interface BizNoticeService extends IService<BizNotice> {

    /**
     * 获取通知公告分页
     *
     * @author yubaoshan
     * @date 2026/8/2 9:48
     */
    Page<BizNotice> page(BizNoticePageParam bizNoticePageParam);

    /**
     * 添加通知公告
     *
     * @author yubaoshan
     * @date 2026/8/4 17:18
     */
    void add(BizNoticeAddParam bizNoticeAddParam);

    /**
     * 编辑通知公告
     *
     * @author yubaoshan
     * @date 2026/6/30 18:36
     */
    void edit(BizNoticeEditParam bizNoticeEditParam);

    /**
     * 删除通知公告
     *
     * @author yubaoshan
     * @date 2026/7/9 13:54
     */
    void delete(List<BizNoticeIdParam> bizNoticeIdParamList);

    /**
     * 获取通知公告详情
     *
     * @author yubaoshan
     * @date 2026/7/12 18:54
     */
    BizNotice detail(BizNoticeIdParam bizNoticeIdParam);

    /**
     * 获取通知公告详情
     *
     * @author yubaoshan
     * @date 2026/8/2 12:36
     **/
    BizNotice queryEntity(Long id);

    /**
     * 禁用通知公告
     *
     * @author yubaoshan
     * @date 2026/6/13 15:30
     */
    void disableStatus(BizNoticeIdParam bizNoticeIdParam);

    /**
     * 启用通知公告
     *
     * @author yubaoshan
     * @date 2026/8/28 15:12
     */
    void enableStatus(BizNoticeIdParam bizNoticeIdParam);
}
