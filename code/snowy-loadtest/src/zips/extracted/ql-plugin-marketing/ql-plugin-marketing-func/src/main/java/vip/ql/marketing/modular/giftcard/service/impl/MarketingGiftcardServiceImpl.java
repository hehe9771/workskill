/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.enums.CommonSortOrderEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.marketing.core.util.MarketingSerialIdUtil;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcard;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcardBatch;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcardCode;
import vip.ql.marketing.modular.giftcard.mapper.GiftcardCodeMapper;
import vip.ql.marketing.modular.giftcard.mapper.GiftcardMapper;
import vip.ql.marketing.modular.giftcard.param.*;
import vip.ql.marketing.modular.giftcard.service.MarketingGiftcardBatchService;
import vip.ql.marketing.modular.giftcard.service.MarketingGiftcardProductService;
import vip.ql.marketing.modular.giftcard.service.MarketingGiftcardService;

import java.util.List;
import java.util.Objects;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 礼品卡Service实现
 *
 * @author lyq
 **/
@Service
public class MarketingGiftcardServiceImpl extends ServiceImpl<GiftcardMapper, MarketingGiftcard>
        implements MarketingGiftcardService {

    private static final String STATUS_ENABLED = "ENABLED";
    private static final String VALID_TIME_RANGE = "TIME_RANGE";
    private static final String CODE_STATUS_UNUSED = "UNUSED";
    private static final String CODE_STATUS_ALLOCATED = "ALLOCATED";
    private static final String GIFTCARD_TYPE_EXCHANGE = "EXCHANGE";

    @Resource
    private MarketingGiftcardBatchService marketingGiftcardBatchService;

    @Resource
    private GiftcardCodeMapper giftcardCodeMapper;

    @Resource
    private MarketingGiftcardProductService marketingGiftcardProductService;

    @Override
    public Page<MarketingGiftcard> page(MarketingGiftcardPageParam param) {
        QueryWrapper<MarketingGiftcard> queryWrapper = new QueryWrapper<MarketingGiftcard>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(param.getStatus())) {
            queryWrapper.lambda().eq(MarketingGiftcard::getStatus, param.getStatus());
        }
        if (ObjectUtil.isNotEmpty(param.getGiftcardType())) {
            queryWrapper.lambda().eq(MarketingGiftcard::getGiftcardType, param.getGiftcardType());
        }
        if (ObjectUtil.isNotEmpty(param.getSearchKey())) {
            queryWrapper.lambda().like(MarketingGiftcard::getGiftcardName, param.getSearchKey());
        }
        if (ObjectUtil.isAllNotEmpty(param.getSortField(), param.getSortOrder())) {
            CommonSortOrderEnum.validate(param.getSortOrder());
            queryWrapper.orderBy(true, param.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(param.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(MarketingGiftcard::getSortCode)
                    .orderByDesc(MarketingGiftcard::getCreateTime);
        }
        Page<MarketingGiftcard> page = this.page(CommonPageRequest.defaultPage(), queryWrapper);
        fillBatchNames(page.getRecords());
        return page;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(MarketingGiftcardAddParam param) {
        validateParam(param);
        if (param.getBatchId() == null) {
            throw new CommonException("请选择关联卡次");
        }
        int totalCount = ObjectUtil.defaultIfNull(param.getTotalCount(), 0);
        if (totalCount <= 0) {
            throw new CommonException("发行总量必须大于0");
        }
        marketingGiftcardBatchService.queryEntity(param.getBatchId());

        List<MarketingGiftcardCode> availableCodes = giftcardCodeMapper.selectList(new LambdaQueryWrapper<MarketingGiftcardCode>()
                .eq(MarketingGiftcardCode::getBatchId, param.getBatchId())
                .eq(MarketingGiftcardCode::getCodeStatus, CODE_STATUS_UNUSED)
                .and(w -> w.isNull(MarketingGiftcardCode::getGiftcardId).or().eq(MarketingGiftcardCode::getGiftcardId, ""))
                .last("LIMIT " + totalCount));
        if (availableCodes.size() < totalCount) {
            throw new CommonException("卡次可用卡密不足，需要{}张，当前可用{}张", totalCount, availableCodes.size());
        }

        MarketingGiftcard entity = buildEntity(param);
        entity.setTotalCount(totalCount);
        entity.setUsedCount(0);
        this.save(entity);

        String giftcardType = StrUtil.blankToDefault(entity.getGiftcardType(), GIFTCARD_TYPE_EXCHANGE);
        for (MarketingGiftcardCode code : availableCodes) {
            code.setGiftcardId(entity.getId());
            code.setCardType(giftcardType);
            code.setCodeStatus(CODE_STATUS_ALLOCATED);
            giftcardCodeMapper.updateById(code);
        }
        marketingGiftcardBatchService.syncBatchCounts(param.getBatchId());
        saveExchangeProducts(entity.getId(), entity.getGiftcardType(), param.getProductList());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(MarketingGiftcardEditParam param) {
        MarketingGiftcard entity = this.queryEntity(param.getId());
        validateParam(param);
        MarketingGiftcard updated = buildEntity(param);
        updated.setId(entity.getId());
        updated.setTotalCount(entity.getTotalCount());
        updated.setUsedCount(entity.getUsedCount());
        updated.setBatchId(entity.getBatchId());
        this.updateById(updated);
        saveExchangeProducts(entity.getId(), updated.getGiftcardType(), param.getProductList());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<MarketingGiftcardIdParam> paramList) {
        for (MarketingGiftcardIdParam idParam : paramList) {
            MarketingGiftcard entity = this.queryEntity(idParam.getId());
            releaseAllocatedCodes(entity.getId());
            if (entity.getBatchId() != null) {
                marketingGiftcardBatchService.syncBatchCounts(entity.getBatchId());
            }
        }
        this.removeByIds(CollStreamUtil.toList(paramList, MarketingGiftcardIdParam::getId));
    }

    @Override
    public MarketingGiftcard detail(MarketingGiftcardIdParam param) {
        MarketingGiftcard entity = this.queryEntity(param.getId());
        fillBatchNames(List.of(entity));
        entity.setProductList(marketingGiftcardProductService.listByGiftcardId(entity.getId()));
        return entity;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void changeStatus(MarketingGiftcardChangeStatusParam param) {
        MarketingGiftcard entity = this.queryEntity(param.getId());
        entity.setStatus(param.getStatus());
        this.updateById(entity);
    }

    @Override
    public MarketingGiftcard queryEntity(Long id) {
        MarketingGiftcard entity = this.getById(id);
        if (ObjectUtil.isEmpty(entity)) {
            throw new CommonException("礼品卡不存在，id值为：{}", id);
        }
        return entity;
    }

    private MarketingGiftcard buildEntity(MarketingGiftcardAddParam param) {
        MarketingGiftcard entity = BeanUtil.toBean(param, MarketingGiftcard.class);
        if (ObjectUtil.isEmpty(entity.getGiftcardType())) {
            entity.setGiftcardType(GIFTCARD_TYPE_EXCHANGE);
        }
        if (ObjectUtil.isEmpty(entity.getValidType())) {
            entity.setValidType("PERMANENT");
        }
        if (ObjectUtil.isEmpty(entity.getExchangeMode())) {
            entity.setExchangeMode("FIXED_BUNDLE");
        }
        if (ObjectUtil.isEmpty(entity.getStatus())) {
            entity.setStatus(STATUS_ENABLED);
        }
        if (entity.getSortCode() == null) {
            entity.setSortCode(0);
        }
        if (entity.getPickCount() == null) {
            entity.setPickCount(0);
        }
        return entity;
    }

    private void validateParam(MarketingGiftcardAddParam param) {
        if (VALID_TIME_RANGE.equals(param.getValidType())
                && (param.getValidStartTime() == null || param.getValidEndTime() == null)) {
            throw new CommonException("请填写礼品卡有效期");
        }
    }

    private void fillBatchNames(List<MarketingGiftcard> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        List<Long> batchIds = records.stream()
                .map(MarketingGiftcard::getBatchId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (ObjectUtil.isEmpty(batchIds)) {
            return;
        }
        Map<Long, String> batchNameMap = marketingGiftcardBatchService.listByIds(batchIds).stream()
                .collect(Collectors.toMap(MarketingGiftcardBatch::getId, MarketingGiftcardBatch::getBatchName, (a, b) -> a));
        records.forEach(record -> record.setBatchName(batchNameMap.get(record.getBatchId())));
    }

    private void saveExchangeProducts(Long giftcardId, String giftcardType, List<MarketingGiftcardProductParam> productList) {
        if (!GIFTCARD_TYPE_EXCHANGE.equals(giftcardType) || productList == null) {
            return;
        }
        MarketingGiftcardProductSaveParam saveParam = new MarketingGiftcardProductSaveParam();
        saveParam.setGiftcardId(giftcardId);
        saveParam.setProductList(productList);
        marketingGiftcardProductService.saveProducts(saveParam);
    }

    private void releaseAllocatedCodes(Long giftcardId) {
        giftcardCodeMapper.update(null, new LambdaUpdateWrapper<MarketingGiftcardCode>()
                .eq(MarketingGiftcardCode::getGiftcardId, giftcardId)
                .eq(MarketingGiftcardCode::getCodeStatus, CODE_STATUS_ALLOCATED)
                .set(MarketingGiftcardCode::getGiftcardId, null)
                .set(MarketingGiftcardCode::getCardType, null)
                .set(MarketingGiftcardCode::getCodeStatus, CODE_STATUS_UNUSED));
    }
}
