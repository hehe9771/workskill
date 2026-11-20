/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.enums.CommonSortOrderEnum;
import vip.ql.common.util.CommonCryptogramUtil;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.marketing.core.util.MarketingSerialIdUtil;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcard;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcardBatch;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcardCode;
import vip.ql.marketing.modular.giftcard.mapper.GiftcardCodeMapper;
import vip.ql.marketing.modular.giftcard.param.MarketingGiftcardCodeGenerateParam;
import vip.ql.marketing.modular.giftcard.param.MarketingGiftcardCodePageParam;
import vip.ql.marketing.modular.giftcard.param.MarketingGiftcardCodeRemarkParam;
import vip.ql.marketing.modular.giftcard.service.MarketingGiftcardBatchService;
import vip.ql.marketing.modular.giftcard.service.MarketingGiftcardCodeService;
import vip.ql.marketing.modular.giftcard.service.MarketingGiftcardService;

import java.util.ArrayList;
import java.util.Objects;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 礼品卡卡密Service实现
 *
 * @author lyq
 **/
@Service
public class MarketingGiftcardCodeServiceImpl extends ServiceImpl<GiftcardCodeMapper, MarketingGiftcardCode>
        implements MarketingGiftcardCodeService {

    private static final String CODE_STATUS_UNUSED = "UNUSED";
    private static final int DEFAULT_PWD_LENGTH = 10;
    private static final int MIN_SEQ_PAD_LENGTH = 6;

    @Resource
    private MarketingGiftcardBatchService marketingGiftcardBatchService;

    @Resource
    private MarketingGiftcardService marketingGiftcardService;

    @Override
    public Page<MarketingGiftcardCode> page(MarketingGiftcardCodePageParam param) {
        QueryWrapper<MarketingGiftcardCode> queryWrapper = new QueryWrapper<MarketingGiftcardCode>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(param.getBatchId())) {
            queryWrapper.lambda().eq(MarketingGiftcardCode::getBatchId, param.getBatchId());
        }
        if (ObjectUtil.isNotEmpty(param.getGiftcardId())) {
            queryWrapper.lambda().eq(MarketingGiftcardCode::getGiftcardId, param.getGiftcardId());
        }
        if (ObjectUtil.isNotEmpty(param.getCodeStatus())) {
            queryWrapper.lambda().eq(MarketingGiftcardCode::getCodeStatus, param.getCodeStatus());
        }
        if (ObjectUtil.isNotEmpty(param.getSearchKey())) {
            String searchKey = param.getSearchKey();
            queryWrapper.lambda().and(w -> w.like(MarketingGiftcardCode::getCardNumber, searchKey)
                    .or().like(MarketingGiftcardCode::getRemark, searchKey));
        }
        if (ObjectUtil.isAllNotEmpty(param.getSortField(), param.getSortOrder())) {
            CommonSortOrderEnum.validate(param.getSortOrder());
            queryWrapper.orderBy(true, param.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(param.getSortField()));
        } else {
            queryWrapper.lambda().orderByDesc(MarketingGiftcardCode::getCreateTime);
        }
        Page<MarketingGiftcardCode> page = this.page(CommonPageRequest.defaultPage(), queryWrapper);
        fillDisplayNames(page.getRecords());
        return page;
    }

    /**
     * 按批次续号生成卡号卡密：序号接在已有张数后面，卡密长度不足 6 按默认。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void generate(MarketingGiftcardCodeGenerateParam param) {
        MarketingGiftcardBatch batch = marketingGiftcardBatchService.queryEntity(param.getBatchId());
        int generateCount = param.getTotalCount();
        int pwdLength = ObjectUtil.defaultIfNull(param.getPwdLength(), DEFAULT_PWD_LENGTH);
        if (pwdLength < 6) {
            pwdLength = DEFAULT_PWD_LENGTH;
        }

        long existingCount = this.count(new LambdaQueryWrapper<MarketingGiftcardCode>()
                .eq(MarketingGiftcardCode::getBatchId, batch.getId()));
        long startSeq = existingCount + 1;
        long endSeq = existingCount + generateCount;
        int padLength = Math.max(MIN_SEQ_PAD_LENGTH, String.valueOf(endSeq).length());

        String prefix = StrUtil.nullToEmpty(batch.getCardPrefix());
        String suffix = StrUtil.nullToEmpty(batch.getCardSuffix());

        List<MarketingGiftcardCode> codeList = new ArrayList<>(generateCount);
        for (long seq = startSeq; seq <= endSeq; seq++) {
            MarketingGiftcardCode code = new MarketingGiftcardCode();
            code.setBatchId(batch.getId());
            code.setTenantId(batch.getTenantId());
            code.setCardNumber(buildUniqueCardNumber(prefix, suffix, seq, padLength));
            code.setCardPassword(CommonCryptogramUtil.doHashValue(RandomUtil.randomString(pwdLength)));
            code.setCodeStatus(CODE_STATUS_UNUSED);
            codeList.add(code);
        }
        this.saveBatch(codeList);
        marketingGiftcardBatchService.syncBatchCounts(batch.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void remark(MarketingGiftcardCodeRemarkParam param) {
        MarketingGiftcardCode entity = this.queryEntity(param.getId());
        entity.setRemark(param.getRemark());
        this.updateById(entity);
    }

    @Override
    public MarketingGiftcardCode queryEntity(Long id) {
        MarketingGiftcardCode entity = this.getById(id);
        if (ObjectUtil.isEmpty(entity)) {
            throw new CommonException("礼品卡卡密不存在，id值为：{}", id);
        }
        return entity;
    }

    private String buildUniqueCardNumber(String prefix, String suffix, long seq, int padLength) {
        for (int retry = 0; retry < 100; retry++) {
            long currentSeq = seq + retry;
            int currentPadLength = Math.max(padLength, String.valueOf(currentSeq).length());
            String cardNumber = prefix + StrUtil.padPre(String.valueOf(currentSeq), currentPadLength, '0') + suffix;
            long count = this.count(new LambdaQueryWrapper<MarketingGiftcardCode>()
                    .eq(MarketingGiftcardCode::getCardNumber, cardNumber));
            if (count == 0) {
                return cardNumber;
            }
        }
        throw new CommonException("卡号生成失败，请稍后重试");
    }

    private void fillDisplayNames(List<MarketingGiftcardCode> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        List<Long> batchIds = records.stream()
                .map(MarketingGiftcardCode::getBatchId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        List<Long> giftcardIds = records.stream()
                .map(MarketingGiftcardCode::getGiftcardId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, String> batchNameMap = ObjectUtil.isEmpty(batchIds) ? Map.of()
                : marketingGiftcardBatchService.listByIds(batchIds).stream()
                .filter(batch -> batch.getId() != null && batch.getBatchName() != null)
                .collect(Collectors.toMap(MarketingGiftcardBatch::getId, MarketingGiftcardBatch::getBatchName, (a, b) -> a));
        Map<Long, String> giftcardNameMap = ObjectUtil.isEmpty(giftcardIds) ? Map.of()
                : marketingGiftcardService.listByIds(giftcardIds).stream()
                .filter(card -> card.getId() != null && card.getGiftcardName() != null)
                .collect(Collectors.toMap(MarketingGiftcard::getId, MarketingGiftcard::getGiftcardName, (a, b) -> a));

        records.forEach(record -> {
            if (record.getBatchId() != null) {
                record.setBatchName(batchNameMap.get(record.getBatchId()));
            }
            if (record.getGiftcardId() != null) {
                record.setGiftcardName(giftcardNameMap.get(record.getGiftcardId()));
            }
        });
    }
}
