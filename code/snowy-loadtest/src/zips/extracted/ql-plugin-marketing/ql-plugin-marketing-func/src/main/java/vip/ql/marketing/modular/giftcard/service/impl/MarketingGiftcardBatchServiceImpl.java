/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.enums.CommonSortOrderEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.marketing.core.util.MarketingSerialIdUtil;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcardBatch;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcardCode;
import vip.ql.marketing.modular.giftcard.mapper.GiftcardBatchMapper;
import vip.ql.marketing.modular.giftcard.mapper.GiftcardCodeMapper;
import vip.ql.marketing.modular.giftcard.param.*;
import vip.ql.marketing.modular.giftcard.service.MarketingGiftcardBatchService;

import java.util.Arrays;
import java.util.List;

/**
 * 礼品卡卡次Service实现
 *
 * @author lyq
 **/
@Service
public class MarketingGiftcardBatchServiceImpl extends ServiceImpl<GiftcardBatchMapper, MarketingGiftcardBatch>
        implements MarketingGiftcardBatchService {

    private static final String CODE_STATUS_ALLOCATED = "ALLOCATED";
    private static final String CODE_STATUS_USED = "USED";

    @Resource
    private GiftcardCodeMapper giftcardCodeMapper;

    @Override
    public Page<MarketingGiftcardBatch> page(MarketingGiftcardBatchPageParam param) {
        QueryWrapper<MarketingGiftcardBatch> queryWrapper = new QueryWrapper<MarketingGiftcardBatch>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(param.getSearchKey())) {
            queryWrapper.lambda().like(MarketingGiftcardBatch::getBatchName, param.getSearchKey());
        }
        if (ObjectUtil.isAllNotEmpty(param.getSortField(), param.getSortOrder())) {
            CommonSortOrderEnum.validate(param.getSortOrder());
            queryWrapper.orderBy(true, param.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(param.getSortField()));
        } else {
            queryWrapper.lambda().orderByDesc(MarketingGiftcardBatch::getCreateTime);
        }
        Page<MarketingGiftcardBatch> page = this.page(CommonPageRequest.defaultPage(), queryWrapper);
        page.getRecords().forEach(this::fillDisplayFields);
        return page;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(MarketingGiftcardBatchAddParam param) {
        MarketingGiftcardBatch entity = BeanUtil.toBean(param, MarketingGiftcardBatch.class);
        entity.setCardPrefix(StrUtil.nullToEmpty(entity.getCardPrefix()));
        entity.setCardSuffix(StrUtil.nullToEmpty(entity.getCardSuffix()));
        entity.setTotalCount(0);
        entity.setUsedCount(0);
        this.save(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(MarketingGiftcardBatchEditParam param) {
        MarketingGiftcardBatch entity = this.queryEntity(param.getId());
        entity.setBatchName(param.getBatchName());
        entity.setCardPrefix(StrUtil.nullToEmpty(param.getCardPrefix()));
        entity.setCardSuffix(StrUtil.nullToEmpty(param.getCardSuffix()));
        this.updateById(entity);
        syncBatchCounts(entity.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<MarketingGiftcardIdParam> paramList) {
        for (MarketingGiftcardIdParam idParam : paramList) {
            Long batchId = idParam.getId();
            this.queryEntity(batchId);
            long allocatedCount = giftcardCodeMapper.selectCount(new LambdaQueryWrapper<MarketingGiftcardCode>()
                    .eq(MarketingGiftcardCode::getBatchId, batchId)
                    .in(MarketingGiftcardCode::getCodeStatus, Arrays.asList(CODE_STATUS_ALLOCATED, CODE_STATUS_USED)));
            if (allocatedCount > 0) {
                throw new CommonException("卡次下存在已分配或已使用的卡密，无法删除，id值为：{}", batchId);
            }
        }
        this.removeByIds(CollStreamUtil.toList(paramList, MarketingGiftcardIdParam::getId));
    }

    @Override
    public List<MarketingGiftcardBatch> listAll() {
        List<MarketingGiftcardBatch> list = this.list(new LambdaQueryWrapper<MarketingGiftcardBatch>()
                .orderByDesc(MarketingGiftcardBatch::getCreateTime));
        list.forEach(this::fillDisplayFields);
        return list;
    }

    @Override
    public MarketingGiftcardBatch queryEntity(Long id) {
        MarketingGiftcardBatch entity = this.getById(id);
        if (ObjectUtil.isEmpty(entity)) {
            throw new CommonException("礼品卡卡次不存在，id值为：{}", id);
        }
        return entity;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void syncBatchCounts(Long batchId) {
        MarketingGiftcardBatch batch = this.queryEntity(batchId);
        long totalCount = giftcardCodeMapper.selectCount(new LambdaQueryWrapper<MarketingGiftcardCode>()
                .eq(MarketingGiftcardCode::getBatchId, batchId));
        long usedCount = giftcardCodeMapper.selectCount(new LambdaQueryWrapper<MarketingGiftcardCode>()
                .eq(MarketingGiftcardCode::getBatchId, batchId)
                .in(MarketingGiftcardCode::getCodeStatus, Arrays.asList(CODE_STATUS_ALLOCATED, CODE_STATUS_USED)));
        batch.setTotalCount((int) totalCount);
        batch.setUsedCount((int) usedCount);
        this.updateById(batch);
    }

    private void fillDisplayFields(MarketingGiftcardBatch record) {
        int total = ObjectUtil.defaultIfNull(record.getTotalCount(), 0);
        int used = ObjectUtil.defaultIfNull(record.getUsedCount(), 0);
        record.setUnusedCount(Math.max(total - used, 0));
    }
}
