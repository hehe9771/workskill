/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.paymethod.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.ql.biz.modular.paymethod.mapper.PayMethodReceiptMapper;
import vip.ql.biz.modular.paymethod.param.PayMethodReceiptQueryParam;
import vip.ql.biz.modular.paymethod.result.PayMethodOptionResult;
import vip.ql.biz.modular.paymethod.result.PayMethodReceiptAggRow;
import vip.ql.biz.modular.paymethod.result.PayMethodReceiptMethodItem;
import vip.ql.biz.modular.paymethod.result.PayMethodReceiptRollupItem;
import vip.ql.biz.modular.paymethod.result.PayMethodReceiptSummaryResult;
import vip.ql.biz.modular.paymethod.service.PayMethodMetaService;
import vip.ql.biz.modular.paymethod.service.PayMethodReceiptSummaryService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 支付方式收款汇总
 *
 * @author lyq
 */
@Service
public class PayMethodReceiptSummaryServiceImpl implements PayMethodReceiptSummaryService {

    private static final String FINANCE_SCENE = "FINANCE_SUMMARY";

    private static final List<String> ROLLUP_ORDER = List.of(
            "wechat", "alipay", "third_party", "balance", "bank", "cash");

    private static final Map<String, String> ROLLUP_LABELS = Map.of(
            "wechat", "微信",
            "alipay", "支付宝",
            "third_party", "第三方合计",
            "balance", "余额",
            "bank", "银行卡",
            "cash", "现金");

    @Resource
    private PayMethodMetaService payMethodMetaService;

    @Resource
    private PayMethodReceiptMapper payMethodReceiptMapper;

    /**
     * 财务收款汇总：商城订单走线上金额，角色缴费走线下金额，再按 rollup 归并占比。
     */
    @Override
    public PayMethodReceiptSummaryResult summary(PayMethodReceiptQueryParam queryParam) {
        Date[] range = resolveRange(queryParam);
        List<PayMethodOptionResult> allowedOptions = payMethodMetaService.options(FINANCE_SCENE);
        Set<String> allowedMethods = allowedOptions.stream()
                .map(PayMethodOptionResult::getValue)
                .collect(Collectors.toSet());

        Map<String, MethodBucket> buckets = new LinkedHashMap<>();
        for (int i = 0; i < allowedOptions.size(); i++) {
            PayMethodOptionResult option = allowedOptions.get(i);
            buckets.put(option.getValue(), new MethodBucket(option, i));
        }

        // 商城订单按支付类型汇总到 orderAmount
        for (PayMethodReceiptAggRow row : payMethodReceiptMapper.sumShopOrderByPayType(range[0], range[1])) {
            mergeRow(buckets, allowedMethods, row.getCode(), row.getAmount(), row.getCount(), true);
        }
        // 角色缴费按支付方式汇总到 offlineAmount
        for (PayMethodReceiptAggRow row : payMethodReceiptMapper.sumRolePaymentByPayMethod(range[0], range[1])) {
            mergeRow(buckets, allowedMethods, row.getCode(), row.getAmount(), row.getCount(), false);
        }

        PayMethodReceiptSummaryResult result = new PayMethodReceiptSummaryResult();
        result.setStartTime(DateUtil.formatDateTime(range[0]));
        result.setEndTime(DateUtil.formatDateTime(range[1]));

        boolean includeEmpty = queryParam != null && Boolean.TRUE.equals(queryParam.getIncludeEmpty());
        List<PayMethodReceiptMethodItem> methodItems = buckets.values().stream()
                .filter(bucket -> includeEmpty || bucket.hasData())
                .sorted(Comparator.comparingInt(bucket -> bucket.sortCode))
                .map(MethodBucket::toItem)
                .collect(Collectors.toList());
        result.setMethodItems(methodItems);

        BigDecimal totalAmount = methodItems.stream()
                .map(PayMethodReceiptMethodItem::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long totalCount = methodItems.stream()
                .mapToLong(PayMethodReceiptMethodItem::getTotalCount)
                .sum();
        result.setTotalAmount(totalAmount);
        result.setTotalCount(totalCount);
        result.setRollupItems(buildRollupItems(methodItems, totalAmount));
        return result;
    }

    /** 别名先归一，不在财务场景白名单的支付方式直接丢掉。 */
    private void mergeRow(Map<String, MethodBucket> buckets, Set<String> allowedMethods,
                          String rawCode, BigDecimal amount, Long count, boolean orderSource) {
        if (StrUtil.isBlank(rawCode) || amount == null || count == null || count <= 0) {
            return;
        }
        String normalized = payMethodMetaService.normalize(rawCode);
        if (!allowedMethods.contains(normalized)) {
            return;
        }
        MethodBucket bucket = buckets.computeIfAbsent(normalized, code -> {
            PayMethodOptionResult option = new PayMethodOptionResult();
            option.setValue(code);
            option.setLabel(code);
            option.setRollup(payMethodMetaService.resolveRollup(code));
            return new MethodBucket(option, Integer.MAX_VALUE);
        });
        BigDecimal safeAmount = ObjectUtil.defaultIfNull(amount, BigDecimal.ZERO);
        if (orderSource) {
            bucket.orderAmount = bucket.orderAmount.add(safeAmount);
            bucket.orderCount += count;
        } else {
            bucket.offlineAmount = bucket.offlineAmount.add(safeAmount);
            bucket.offlineCount += count;
        }
    }

    /** 按微信/支付宝/第三方等固定顺序归并，没笔数的分组不展示。 */
    private List<PayMethodReceiptRollupItem> buildRollupItems(List<PayMethodReceiptMethodItem> methodItems,
                                                               BigDecimal totalAmount) {
        Map<String, PayMethodReceiptRollupItem> rollupMap = new LinkedHashMap<>();
        for (String rollup : ROLLUP_ORDER) {
            PayMethodReceiptRollupItem item = new PayMethodReceiptRollupItem();
            item.setRollup(rollup);
            item.setLabel(ROLLUP_LABELS.getOrDefault(rollup, rollup));
            item.setAmount(BigDecimal.ZERO);
            item.setCount(0L);
            rollupMap.put(rollup, item);
        }
        for (PayMethodReceiptMethodItem methodItem : methodItems) {
            PayMethodReceiptRollupItem rollupItem = rollupMap.computeIfAbsent(methodItem.getRollup(), rollup -> {
                PayMethodReceiptRollupItem item = new PayMethodReceiptRollupItem();
                item.setRollup(rollup);
                item.setLabel(ROLLUP_LABELS.getOrDefault(rollup, rollup));
                item.setAmount(BigDecimal.ZERO);
                item.setCount(0L);
                return item;
            });
            rollupItem.setAmount(rollupItem.getAmount().add(methodItem.getTotalAmount()));
            rollupItem.setCount(rollupItem.getCount() + methodItem.getTotalCount());
        }
        List<PayMethodReceiptRollupItem> items = rollupMap.values().stream()
                .filter(item -> item.getCount() > 0)
                .collect(Collectors.toList());
        for (PayMethodReceiptRollupItem item : items) {
            item.setRatio(calcRatio(item.getAmount(), totalAmount));
        }
        return items;
    }

    /** 总额为 0 时占比按 0，避免除零。 */
    private BigDecimal calcRatio(BigDecimal amount, BigDecimal total) {
        if (total == null || total.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return amount.multiply(BigDecimal.valueOf(100))
                .divide(total, 2, RoundingMode.HALF_UP);
    }

    /** weekly/monthly 用 startDate 当锚点；range 要起止都有；其余按日，没传日期就取今天。 */
    private Date[] resolveRange(PayMethodReceiptQueryParam queryParam) {
        String type = queryParam != null ? queryParam.getPeriodType() : "daily";
        Date now = new Date();
        if ("weekly".equals(type)) {
            Date weekAnchor = queryParam != null && StrUtil.isNotBlank(queryParam.getStartDate())
                    ? DateUtil.parseDate(queryParam.getStartDate()) : now;
            return new Date[]{DateUtil.beginOfWeek(weekAnchor), DateUtil.endOfWeek(weekAnchor)};
        }
        if ("monthly".equals(type)) {
            Date month = queryParam != null && StrUtil.isNotBlank(queryParam.getStartDate())
                    ? DateUtil.parseDate(queryParam.getStartDate()) : now;
            return new Date[]{DateUtil.beginOfMonth(month), DateUtil.endOfMonth(month)};
        }
        if ("range".equals(type) && queryParam != null
                && StrUtil.isNotBlank(queryParam.getStartDate()) && StrUtil.isNotBlank(queryParam.getEndDate())) {
            return new Date[]{DateUtil.beginOfDay(DateUtil.parseDate(queryParam.getStartDate())),
                    DateUtil.endOfDay(DateUtil.parseDate(queryParam.getEndDate()))};
        }
        if (queryParam != null && StrUtil.isNotBlank(queryParam.getStartDate())) {
            Date day = DateUtil.parseDate(queryParam.getStartDate());
            return new Date[]{DateUtil.beginOfDay(day), DateUtil.endOfDay(day)};
        }
        return new Date[]{DateUtil.beginOfDay(now), DateUtil.endOfDay(now)};
    }

    private static final class MethodBucket {
        private final String code;
        private final String label;
        private final String rollup;
        private final int sortCode;
        private BigDecimal orderAmount = BigDecimal.ZERO;
        private long orderCount;
        private BigDecimal offlineAmount = BigDecimal.ZERO;
        private long offlineCount;

        private MethodBucket(PayMethodOptionResult option, int sortCode) {
            this.code = option.getValue();
            this.label = option.getLabel();
            this.rollup = option.getRollup();
            this.sortCode = sortCode;
        }

        /** 线上或线下有一笔就算有数据。 */
        private boolean hasData() {
            return orderCount > 0 || offlineCount > 0;
        }

        private PayMethodReceiptMethodItem toItem() {
            PayMethodReceiptMethodItem item = new PayMethodReceiptMethodItem();
            item.setPayMethod(code);
            item.setLabel(label);
            item.setRollup(rollup);
            item.setOrderAmount(orderAmount);
            item.setOrderCount(orderCount);
            item.setOfflineAmount(offlineAmount);
            item.setOfflineCount(offlineCount);
            item.setTotalAmount(orderAmount.add(offlineAmount));
            item.setTotalCount(orderCount + offlineCount);
            return item;
        }
    }
}
