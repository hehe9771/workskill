/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.index.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.ql.biz.modular.index.param.BizIndexNoticeIdParam;
import vip.ql.biz.modular.index.param.BizIndexNoticeListParam;
import vip.ql.biz.modular.index.param.BizIndexSlideshowListParam;
import vip.ql.biz.modular.index.result.BizIndexNoticeListResult;
import vip.ql.biz.modular.index.result.BizIndexSlideshowDetailResult;
import vip.ql.biz.modular.index.result.BizIndexSlideshowListResult;
import vip.ql.biz.modular.index.service.BizIndexService;
import vip.ql.biz.modular.notice.entity.BizNotice;
import vip.ql.biz.modular.notice.enums.BizNoticeStatusEnum;
import vip.ql.biz.modular.notice.param.BizNoticePageParam;
import vip.ql.biz.modular.notice.service.BizNoticeService;
import vip.ql.common.util.HtmlSanitizeSupport;
import vip.ql.dev.api.DevSlideshowApi;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 业务首页Service接口实现类
 *
 * @author yubaoshan
 */
@Service
public class BizIndexServiceImpl implements BizIndexService {


    @Resource
    private DevSlideshowApi devSlideshowApi;

    @Resource
    private BizNoticeService bizNoticeService;

    /** 按投放位置取轮播。 */
    @Override
    public List<BizIndexSlideshowListResult> slideshowListByPlace(BizIndexSlideshowListParam bizIndexSlideshowListParam) {
        return devSlideshowApi.getListByPlace(bizIndexSlideshowListParam.getPlace()).stream()
                .map(jsonObject -> JSONUtil.toBean(jsonObject, BizIndexSlideshowListResult.class)).collect(Collectors.toList());
    }

    @Override
    public Page<BizNotice> noticePage(BizIndexNoticeListParam bizIndexNoticeListParam) {
        BizNoticePageParam bizNoticePageParam = new BizNoticePageParam();
        bizNoticePageParam.setType(bizIndexNoticeListParam.getType());
        return bizNoticeService.page(bizNoticePageParam);
    }

    /** 只取已启用公告，没传 limit 默认 10 条。 */
    @Override
    public List<BizIndexNoticeListResult> noticeListByLimit(BizIndexNoticeListParam bizIndexNoticeListParam) {
        return bizNoticeService.list(new LambdaQueryWrapper<BizNotice>()
                    .eq(BizNotice::getStatus, BizNoticeStatusEnum.ENABLE.getValue())
                    .orderByAsc(BizNotice::getCreateTime)
                )
                .stream()
                .limit(ObjectUtil.isNotEmpty(bizIndexNoticeListParam.getLimit())? bizIndexNoticeListParam.getLimit().longValue() : 10)
                .map(notice -> JSONUtil.toBean(JSONUtil.toJsonStr(notice), BizIndexNoticeListResult.class)).collect(Collectors.toList());
    }

    /** 公告详情内容做 HTML 消毒。 */
    @Override
    public BizIndexSlideshowDetailResult noticeDetailById(BizIndexNoticeIdParam bizIndexNoticeIdParam) {
        BizIndexSlideshowDetailResult result = new BizIndexSlideshowDetailResult();
        BeanUtil.copyProperties(bizNoticeService.getById(bizIndexNoticeIdParam.getId()), result);
        result.setContent(HtmlSanitizeSupport.sanitize(result.getContent()));
        return result;
    }
}
