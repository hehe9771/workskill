/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.notice.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.biz.modular.notice.entity.BizNotice;
import vip.ql.biz.modular.notice.enums.BizNoticeStatusEnum;
import vip.ql.biz.modular.notice.mapper.BizNoticeMapper;
import vip.ql.biz.modular.notice.param.BizNoticeAddParam;
import vip.ql.biz.modular.notice.param.BizNoticeEditParam;
import vip.ql.biz.modular.notice.param.BizNoticeIdParam;
import vip.ql.biz.modular.notice.param.BizNoticePageParam;
import vip.ql.biz.modular.notice.service.BizNoticeService;
import vip.ql.common.enums.CommonSortOrderEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.util.HtmlSanitizeSupport;

import java.util.List;

/**
 * 通知公告Service接口实现类
 *
 * @author yubaoshan
 **/
@Service
public class BizNoticeServiceImpl extends ServiceImpl<BizNoticeMapper, BizNotice> implements BizNoticeService {


    @Override
    public Page<BizNotice> page(BizNoticePageParam bizNoticePageParam) {
        QueryWrapper<BizNotice> queryWrapper = new QueryWrapper<BizNotice>().checkSqlInjection();
        if(ObjectUtil.isNotEmpty(bizNoticePageParam.getTitle())) {
            queryWrapper.lambda().like(BizNotice::getTitle, bizNoticePageParam.getTitle());
        }
        if(ObjectUtil.isNotEmpty(bizNoticePageParam.getType())) {
            queryWrapper.lambda().eq(BizNotice::getType, bizNoticePageParam.getType());
        }
        if(ObjectUtil.isNotEmpty(bizNoticePageParam.getPlace())) {
            queryWrapper.lambda().like(BizNotice::getPlace, bizNoticePageParam.getPlace());
        }
        if(ObjectUtil.isNotEmpty(bizNoticePageParam.getStatus())) {
            queryWrapper.lambda().eq(BizNotice::getStatus, bizNoticePageParam.getStatus());
        }
        if(ObjectUtil.isNotEmpty(bizNoticePageParam.getStartCreateTime()) && ObjectUtil.isNotEmpty(bizNoticePageParam.getEndCreateTime())) {
            queryWrapper.lambda().between(BizNotice::getCreateTime, bizNoticePageParam.getStartCreateTime(), bizNoticePageParam.getEndCreateTime());
        }
        if(ObjectUtil.isAllNotEmpty(bizNoticePageParam.getSortField(), bizNoticePageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(bizNoticePageParam.getSortOrder());
            queryWrapper.orderBy(true, bizNoticePageParam.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(bizNoticePageParam.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(BizNotice::getSortCode);
        }
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(BizNoticeAddParam bizNoticeAddParam) {
        BizNotice bizNotice = BeanUtil.toBean(bizNoticeAddParam, BizNotice.class);
        // 默认为禁用的
        bizNotice.setStatus(BizNoticeStatusEnum.DISABLE.getValue());
        bizNotice.setContent(HtmlSanitizeSupport.sanitize(bizNotice.getContent()));
        this.save(bizNotice);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(BizNoticeEditParam bizNoticeEditParam) {
        BizNotice bizNotice = this.queryEntity(bizNoticeEditParam.getId());
        BeanUtil.copyProperties(bizNoticeEditParam, bizNotice);
        bizNotice.setContent(HtmlSanitizeSupport.sanitize(bizNotice.getContent()));
        this.updateById(bizNotice);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<BizNoticeIdParam> bizNoticeIdParamList) {
        // 执行删除
        this.removeByIds(CollStreamUtil.toList(bizNoticeIdParamList, BizNoticeIdParam::getId));
    }

    @Override
    public BizNotice detail(BizNoticeIdParam bizNoticeIdParam) {
        BizNotice bizNotice = this.queryEntity(bizNoticeIdParam.getId());
        bizNotice.setContent(HtmlSanitizeSupport.sanitize(bizNotice.getContent()));
        return bizNotice;
    }

    @Override
    public BizNotice queryEntity(Long id) {
        BizNotice bizNotice = this.getById(id);
        if(ObjectUtil.isEmpty(bizNotice)) {
            throw new CommonException("通知公告不存在，id值为：{}", id);
        }
        return bizNotice;
    }

    /** 禁用公告，列表不再展示。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void disableStatus(BizNoticeIdParam bizNoticeIdParam) {
        this.update(new LambdaUpdateWrapper<BizNotice>().eq(BizNotice::getId,
                bizNoticeIdParam.getId()).set(BizNotice::getStatus, BizNoticeStatusEnum.DISABLE.getValue()));
    }

    /** 启用公告。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void enableStatus(BizNoticeIdParam bizNoticeIdParam) {
        this.update(new LambdaUpdateWrapper<BizNotice>().eq(BizNotice::getId,
                bizNoticeIdParam.getId()).set(BizNotice::getStatus, BizNoticeStatusEnum.ENABLE.getValue()));
    }
}
