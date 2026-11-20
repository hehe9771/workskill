/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.settled.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import vip.ql.common.enums.CommonDeleteFlagEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.util.CommonDownloadUtil;
import vip.ql.common.util.CommonResponseUtil;
import vip.ql.finance.core.FinanceSerialIdUtil;
import vip.ql.finance.modular.settled.entity.FinanceOrderSettled;
import vip.ql.finance.modular.settled.entity.FinanceOrderSettledItem;
import vip.ql.finance.modular.settled.entity.FinanceSettleBatch;
import vip.ql.finance.modular.settled.enums.FinanceSettleStatusEnum;
import vip.ql.finance.modular.settled.mapper.FinanceOrderSettledItemMapper;
import vip.ql.finance.modular.settled.mapper.FinanceOrderSettledMapper;
import vip.ql.finance.modular.settled.mapper.FinanceSettleBatchMapper;
import vip.ql.finance.modular.settled.param.FinanceOrderSettledExportRow;
import vip.ql.finance.modular.settled.param.FinanceOrderSettledIdParam;
import vip.ql.finance.modular.settled.param.FinanceOrderSettledPageParam;
import vip.ql.finance.modular.settled.result.FinanceSupplierSettleSummaryResult;
import vip.ql.finance.modular.settled.service.FinanceOrderSettledService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.order.api.OrderApi;
import vip.ql.order.modular.manage.entity.ShopOrder;
import vip.ql.order.modular.manage.entity.ShopOrderProduct;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.service.ShopProductService;
import vip.ql.shopconfig.core.enums.ShopConfigSettingKeyEnum;
import vip.ql.shopconfig.modular.setting.service.ShopConfigSettingService;
import vip.ql.shopconfig.modular.trade.param.TradeConfigParam;
import vip.ql.supplier.modular.capital.entity.SupplierCapitalLog;
import vip.ql.supplier.modular.capital.service.SupplierCapitalLogService;
import vip.ql.supplier.modular.extract.result.SupplierExtractSummaryResult;
import vip.ql.supplier.modular.extract.service.SupplierExtractService;
import vip.ql.supplier.modular.supplier.entity.Supplier;
import vip.ql.supplier.modular.supplier.service.SupplierService;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 订单结算快照Service实现
 * @author lyq
 */
@Slf4j
@Service
public class FinanceOrderSettledServiceImpl extends ServiceImpl<FinanceOrderSettledMapper, FinanceOrderSettled>
        implements FinanceOrderSettledService {

    private static final String SETTLE_MODE_BY_SETTLE_PRICE = "BY_SETTLE_PRICE";

    /** 全局账期兜底天数 */
    private static final int DEFAULT_SETTLE_DAYS = 7;

    @Resource
    private OrderApi orderApi;

    @Resource
    private ShopProductService shopProductService;

    @Resource
    private SupplierService supplierService;

    @Resource
    private SupplierCapitalLogService supplierCapitalLogService;

    @Resource
    private SupplierExtractService supplierExtractService;

    @Resource
    private FinanceOrderSettledItemMapper financeOrderSettledItemMapper;

    @Resource
    private FinanceSettleBatchMapper financeSettleBatchMapper;

    @Resource
    private ShopConfigSettingService shopConfigSettingService;

    @Resource
    private PlatformTransactionManager transactionManager;

    @Resource
    private MemberProfileApi memberProfileApi;

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Override
    public Page<FinanceOrderSettled> page(FinanceOrderSettledPageParam pageParam) {
        QueryWrapper<FinanceOrderSettled> queryWrapper = buildWrapper(pageParam);
        if (queryWrapper == null) {
            return new Page<>(CommonPageRequest.defaultPage().getCurrent(), CommonPageRequest.defaultPage().getSize(), 0);
        }
        Page<FinanceOrderSettled> page = this.page(CommonPageRequest.defaultPage(), queryWrapper);
        fillBuyerInfo(page.getRecords());
        fillSupplierNames(page.getRecords());
        return page;
    }

    @Override
    public void export(FinanceOrderSettledPageParam pageParam, HttpServletResponse response) throws IOException {
        QueryWrapper<FinanceOrderSettled> queryWrapper = buildWrapper(pageParam);
        if (queryWrapper == null) {
            throw new CommonException("没有可导出的数据");
        }
        queryWrapper.last("LIMIT 5000");
        List<FinanceOrderSettled> list = this.list(queryWrapper);
        if (ObjectUtil.isEmpty(list)) {
            throw new CommonException("没有可导出的数据");
        }
        fillBuyerInfo(list);
        fillSupplierNames(list);
        List<FinanceOrderSettledExportRow> rows = list.stream().map(settled -> {
            FinanceOrderSettledExportRow row = new FinanceOrderSettledExportRow();
            row.setId(settled.getId());
            row.setOrderNo(settled.getOrderNo());
            row.setSupplierNames(settled.getSupplierNames());
            row.setCid(settled.getCid());
            row.setAccount(settled.getAccount());
            row.setUserName(settled.getUserName());
            row.setOrderMoney(settled.getOrderMoney());
            row.setPayMoney(settled.getPayMoney());
            row.setExpressMoney(settled.getExpressMoney());
            row.setSysMoney(settled.getSysMoney());
            row.setSupplierMoney(settled.getSupplierMoney());
            row.setAgentMoney(settled.getAgentMoney());
            row.setSettleStatusLabel(settleStatusLabel(settled.getSettleStatus()));
            row.setSettleAt(settled.getSettleAt());
            row.setSettleTime(settled.getSettleTime());
            row.setCreateTime(settled.getCreateTime());
            return row;
        }).collect(Collectors.toList());

        File tempFile = null;
        try {
            String fileName = "结算记录_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
            tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
            EasyExcel.write(tempFile.getPath(), FinanceOrderSettledExportRow.class).sheet("结算记录").doWrite(rows);
            CommonDownloadUtil.download(tempFile, response);
        } catch (Exception e) {
            log.error(">>> 结算记录导出失败：", e);
            CommonResponseUtil.renderError(response, "结算记录导出失败");
        } finally {
            FileUtil.del(tempFile);
        }
    }

    private QueryWrapper<FinanceOrderSettled> buildWrapper(FinanceOrderSettledPageParam pageParam) {
        QueryWrapper<FinanceOrderSettled> queryWrapper = new QueryWrapper<FinanceOrderSettled>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(pageParam.getOrderNo())) {
            queryWrapper.lambda().like(FinanceOrderSettled::getOrderNo, pageParam.getOrderNo());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getSettleStatus())) {
            queryWrapper.lambda().eq(FinanceOrderSettled::getSettleStatus, pageParam.getSettleStatus());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getSettleTimeStart())) {
            queryWrapper.lambda().ge(FinanceOrderSettled::getSettleTime, pageParam.getSettleTimeStart());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getSettleTimeEnd())) {
            queryWrapper.lambda().le(FinanceOrderSettled::getSettleTime, pageParam.getSettleTimeEnd());
        }
        if (pageParam.getUserId() != null) {
            Long internalUserId = memberProfileApi.resolveForFilterLong(pageParam.getUserId());
            List<ShopOrder> orders = orderApi.listOrdersByUserId(
                    internalUserId, false, null);
            List<String> orderIds = orders.stream()
                    .map(ShopOrder::getId)
                    .filter(Objects::nonNull)
                    .map(String::valueOf)
                    .distinct()
                    .toList();
            if (orderIds.isEmpty()) {
                return null;
            }
            queryWrapper.lambda().in(FinanceOrderSettled::getOrderId, orderIds);
        }
        queryWrapper.lambda().orderByDesc(FinanceOrderSettled::getCreateTime);
        return queryWrapper;
    }

    private String settleStatusLabel(String value) {
        for (FinanceSettleStatusEnum item : FinanceSettleStatusEnum.values()) {
            if (item.getValue().equals(value)) {
                return item.getLabel();
            }
        }
        return value;
    }

    @Override
    public FinanceOrderSettled detail(FinanceOrderSettledIdParam idParam) {
        FinanceOrderSettled entity = this.queryEntity(idParam.getId());
        entity.setItems(financeOrderSettledItemMapper.selectList(new LambdaQueryWrapper<FinanceOrderSettledItem>()
                .eq(FinanceOrderSettledItem::getSettledId, entity.getId())
                .eq(FinanceOrderSettledItem::getDeleteFlag, CommonDeleteFlagEnum.NOT_DELETE.name())
                .orderByAsc(FinanceOrderSettledItem::getCreateTime)));
        fillBuyerInfo(List.of(entity));
        fillSupplierNames(List.of(entity));
        return entity;
    }

    /**
     * 预估供应商结算额：按商品结算价或比例汇总，不含账期入账。
     */
    @Override
    public BigDecimal calcSupplierMoney(Long orderId) {
        SupplierAggregate aggregate = aggregateSupplierAmounts(orderId, DEFAULT_SETTLE_DAYS);
        return aggregate.amountMap.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 确认收货时落结算快照：同一订单只写一次，账期按供应商最长天数。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void createOnConfirmReceipt(ShopOrder order, BigDecimal agentMoney, BigDecimal supplierMoney) {
        if (ObjectUtil.isEmpty(order) || order.getId() == null) {
            return;
        }
        long exists = this.count(new LambdaQueryWrapper<FinanceOrderSettled>()
                .eq(FinanceOrderSettled::getOrderId, order.getId()));
        if (exists > 0) {
            return;
        }

        BigDecimal payAmount = ObjectUtil.defaultIfNull(order.getPayAmount(), BigDecimal.ZERO);
        BigDecimal safeAgentMoney = ObjectUtil.defaultIfNull(agentMoney, BigDecimal.ZERO);
        BigDecimal safeSupplierMoney = ObjectUtil.defaultIfNull(supplierMoney, BigDecimal.ZERO);
        // 平台抽成 = 实付 - 代理 - 供应商，不够就记 0，不出现负数
        BigDecimal sysMoney = payAmount.subtract(safeAgentMoney).subtract(safeSupplierMoney).max(BigDecimal.ZERO);

        int globalSettleDays = globalSupplierSettleDays();
        SupplierAggregate aggregate = aggregateSupplierAmounts(order.getId(), globalSettleDays);
        int settleDays = ObjectUtil.defaultIfNull(aggregate.maxSettleDays, globalSettleDays);
        Date settleAt = DateUtil.offsetDay(new Date(), settleDays);

        FinanceOrderSettled settled = new FinanceOrderSettled();
        settled.setId(FinanceSerialIdUtil.nextSerialId(this));
        settled.setTenantId(order.getTenantId());
        settled.setOrderId(order.getId());
        settled.setOrderNo(order.getOrderNo());
        settled.setOrderMoney(ObjectUtil.defaultIfNull(order.getTotalAmount(), BigDecimal.ZERO));
        settled.setPayMoney(payAmount);
        settled.setExpressMoney(ObjectUtil.defaultIfNull(order.getFreightAmount(), BigDecimal.ZERO));
        settled.setSysMoney(sysMoney);
        settled.setSupplierMoney(safeSupplierMoney);
        settled.setAgentMoney(safeAgentMoney);
        settled.setSettleStatus(FinanceSettleStatusEnum.PENDING.getValue());
        settled.setSettleAt(settleAt);
        this.save(settled);

        aggregate.amountMap.forEach((supplierId, amount) -> {
            FinanceOrderSettledItem item = new FinanceOrderSettledItem();
            item.setId(FinanceSerialIdUtil.nextSerialId(this));
            item.setTenantId(order.getTenantId());
            item.setSettledId(settled.getId());
            item.setOrderId(order.getId());
            item.setSupplierId(supplierId == null ? null : Long.valueOf(supplierId));
            item.setAmount(amount);
            financeOrderSettledItemMapper.insert(item);
        });
    }

    /**
     * 账期到期结算：逐单独立事务抢占 PENDING，成功才给供应商入账。
     */
    @Override
    public FinanceOrderSettledService.SettleDueResult settleDue() {
        FinanceOrderSettledService.SettleDueResult result = new FinanceOrderSettledService.SettleDueResult();
        Date now = new Date();
        List<FinanceOrderSettled> pendingList = this.list(new LambdaQueryWrapper<FinanceOrderSettled>()
                .eq(FinanceOrderSettled::getSettleStatus, FinanceSettleStatusEnum.PENDING.getValue())
                .le(FinanceOrderSettled::getSettleAt, now)
                .eq(FinanceOrderSettled::getDeleteFlag, CommonDeleteFlagEnum.NOT_DELETE.name()));
        result.setTotal(pendingList.size());
        if (pendingList.isEmpty()) {
            return result;
        }

        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        // REQUIRES_NEW：即使调用方（定时任务）持有外层事务，也逐单独立提交，异常单回滚保持 PENDING 可重试
        tx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        int orderCount = 0;
        Set<Long> supplierIdSet = new HashSet<>();
        BigDecimal supplierMoney = BigDecimal.ZERO;
        BigDecimal sysMoney = BigDecimal.ZERO;
        for (FinanceOrderSettled settled : pendingList) {
            try {
                // 逐单独立事务：markSettled 抢占 + 写供应商收入流水，任一环节异常整体回滚保持 PENDING 可重试
                Set<Long> settledSupplierIds = tx.execute(status -> {
                    int transitioned = baseMapper.markSettled(settled.getId(), now);
                    if (transitioned != 1) {
                        // 已被其他任务处理，幂等跳过
                        return null;
                    }
                    List<FinanceOrderSettledItem> items = financeOrderSettledItemMapper.selectList(
                            new LambdaQueryWrapper<FinanceOrderSettledItem>()
                                    .eq(FinanceOrderSettledItem::getSettledId, settled.getId())
                                    .eq(FinanceOrderSettledItem::getDeleteFlag, CommonDeleteFlagEnum.NOT_DELETE.name()));
                    Set<Long> ids = new HashSet<>();
                    for (FinanceOrderSettledItem item : items) {
                        supplierCapitalLogService.appendIncome(item.getSupplierId(), settled.getTenantId(),
                                item.getAmount(), settled.getOrderId(), settled.getOrderNo(), "订单账期到期结算入账");
                        ids.add(item.getSupplierId());
                    }
                    return ids;
                });
                if (settledSupplierIds == null) {
                    // 已被其他任务处理，幂等跳过
                    continue;
                }
                supplierIdSet.addAll(settledSupplierIds);
                orderCount++;
                BigDecimal orderSupplierMoney = ObjectUtil.defaultIfNull(settled.getSupplierMoney(), BigDecimal.ZERO);
                supplierMoney = supplierMoney.add(orderSupplierMoney);
                sysMoney = sysMoney.add(ObjectUtil.defaultIfNull(settled.getSysMoney(), BigDecimal.ZERO));
                result.setSettledSupplierMoney(result.getSettledSupplierMoney().add(orderSupplierMoney));
                result.setSuccessCount(result.getSuccessCount() + 1);
            } catch (Exception e) {
                log.error("账期结算异常: settledId={}, orderNo={}", settled.getId(), settled.getOrderNo(), e);
                result.setErrorCount(result.getErrorCount() + 1);
            }
        }

        if (orderCount > 0) {
            saveSettleBatch(now, orderCount, supplierIdSet.size(), supplierMoney, sysMoney);
        }
        return result;
    }

    /**
     * 售后退款回冲结算单：
     * 待结算：全额退整单作废（REFUNDED），按件部分退按比例冲减供应商应结与拆分金额；
     * 已结算：供应商已入账，负向收入流水扣回（余额不足扣至负数，待后续结算抵扣）。
     * refundKey 写入流水描述，同一退款单重复调用不再重复扣回。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void reverseOnRefund(Long orderId, boolean fullRefund, BigDecimal ratio, String refundKey) {
        if (orderId == null) {
            return;
        }
        FinanceOrderSettled settled = this.getOne(new LambdaQueryWrapper<FinanceOrderSettled>()
                .eq(FinanceOrderSettled::getOrderId, orderId)
                .eq(FinanceOrderSettled::getDeleteFlag, CommonDeleteFlagEnum.NOT_DELETE.name())
                .last("LIMIT 1"));
        if (settled == null || FinanceSettleStatusEnum.REFUNDED.getValue().equals(settled.getSettleStatus())) {
            return;
        }
        String status = settled.getSettleStatus();
        boolean pending = FinanceSettleStatusEnum.PENDING.getValue().equals(status);
        if (!pending && !FinanceSettleStatusEnum.SETTLED.getValue().equals(status)) {
            return;
        }
        String safeKey = StrUtil.blankToDefault(refundKey, "refund");
        BigDecimal safeRatio = ObjectUtil.defaultIfNull(ratio, BigDecimal.ZERO);
        boolean whole = fullRefund || safeRatio.compareTo(BigDecimal.ONE) >= 0;
        if (!whole && safeRatio.compareTo(BigDecimal.ZERO) <= 0) {
            // 非全额但比例无效：不产生冲减动作
            return;
        }

        List<FinanceOrderSettledItem> items = financeOrderSettledItemMapper.selectList(
                new LambdaQueryWrapper<FinanceOrderSettledItem>()
                        .eq(FinanceOrderSettledItem::getSettledId, settled.getId())
                        .eq(FinanceOrderSettledItem::getDeleteFlag, CommonDeleteFlagEnum.NOT_DELETE.name()));

        if (whole) {
            // 全额：待结算整单作废；已结算逐供应商负流水扣回后整单冲销
            if (!pending) {
                for (FinanceOrderSettledItem item : items) {
                    reverseItemToSupplier(settled, item, ObjectUtil.defaultIfNull(item.getAmount(), BigDecimal.ZERO),
                            "订单退款冲销结算，扣回已结货款", safeKey);
                }
            }
            baseMapper.markRefunded(settled.getId(), status);
            return;
        }

        // 按件部分退：按比例冲减，主表供应商应结同步减少并重算平台应结
        BigDecimal supplierReduce = BigDecimal.ZERO;
        for (FinanceOrderSettledItem item : items) {
            BigDecimal amount = ObjectUtil.defaultIfNull(item.getAmount(), BigDecimal.ZERO);
            BigDecimal part = amount.multiply(safeRatio).setScale(2, RoundingMode.HALF_UP).min(amount);
            if (part.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            if (!pending) {
                reverseItemToSupplier(settled, item, part, "订单按件退款，按比例扣回已结货款", safeKey);
            }
            item.setAmount(amount.subtract(part));
            financeOrderSettledItemMapper.updateById(item);
            supplierReduce = supplierReduce.add(part);
        }
        if (supplierReduce.compareTo(BigDecimal.ZERO) > 0) {
            FinanceOrderSettled update = new FinanceOrderSettled();
            update.setId(settled.getId());
            BigDecimal supplierMoney = ObjectUtil.defaultIfNull(settled.getSupplierMoney(), BigDecimal.ZERO)
                    .subtract(supplierReduce);
            update.setSupplierMoney(supplierMoney);
            BigDecimal payMoney = ObjectUtil.defaultIfNull(settled.getPayMoney(), BigDecimal.ZERO);
            BigDecimal agentMoney = ObjectUtil.defaultIfNull(settled.getAgentMoney(), BigDecimal.ZERO);
            update.setSysMoney(payMoney.subtract(agentMoney).subtract(supplierMoney).max(BigDecimal.ZERO));
            this.updateById(update);
        }
    }

    /**
     * 已结算供应商扣回：同一退款单同一拆分行只扣一次（按订单与退款键查流水防重）。
     */
    private void reverseItemToSupplier(FinanceOrderSettled settled, FinanceOrderSettledItem item,
                                       BigDecimal money, String description, String refundKey) {
        if (money.compareTo(BigDecimal.ZERO) <= 0 || item.getSupplierId() == null) {
            return;
        }
        String desc = description + "（" + refundKey + "）";
        boolean existed = supplierCapitalLogService.count(
                new LambdaQueryWrapper<SupplierCapitalLog>()
                        .eq(SupplierCapitalLog::getSupplierId, item.getSupplierId())
                        .eq(SupplierCapitalLog::getOrderId, settled.getOrderId())
                        .likeRight(SupplierCapitalLog::getDescription, description)
                        .like(SupplierCapitalLog::getDescription, refundKey)) > 0;
        if (existed) {
            return;
        }
        supplierCapitalLogService.appendReverseIncome(item.getSupplierId(), settled.getTenantId(),
                money, settled.getOrderId(), settled.getOrderNo(), desc);
    }

    @Override
    public FinanceSupplierSettleSummaryResult summary() {
        FinanceSupplierSettleSummaryResult result = new FinanceSupplierSettleSummaryResult();

        List<FinanceOrderSettled> pendingList = this.list(new LambdaQueryWrapper<FinanceOrderSettled>()
                .eq(FinanceOrderSettled::getSettleStatus, FinanceSettleStatusEnum.PENDING.getValue())
                .eq(FinanceOrderSettled::getDeleteFlag, CommonDeleteFlagEnum.NOT_DELETE.name()));
        result.setPendingCount((long) pendingList.size());
        result.setPendingAmount(pendingList.stream()
                .map(s -> ObjectUtil.defaultIfNull(s.getSupplierMoney(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        Date todayStart = DateUtil.beginOfDay(new Date());
        result.setTodaySettledAmount(sumSettledMoney(todayStart, null));
        result.setTotalSettledAmount(sumSettledMoney(null, null));

        SupplierExtractSummaryResult extractSummary = supplierExtractService.summary();
        result.setPendingAuditCount(extractSummary.getPendingAuditCount());
        result.setPendingAuditAmount(extractSummary.getPendingAuditAmount());
        result.setPendingPayCount(extractSummary.getPendingPayCount());
        result.setPendingPayAmount(extractSummary.getPendingPayAmount());
        return result;
    }

    @Override
    public FinanceOrderSettled queryEntity(Serializable id) {
        FinanceOrderSettled entity = this.getById(id);
        if (ObjectUtil.isEmpty(entity)) {
            throw new CommonException("结算记录不存在，id值为：{}", id);
        }
        return entity;
    }

    private int globalSupplierSettleDays() {
        JSONObject json = shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.TRADE.getValue());
        TradeConfigParam tradeConfig = JSONUtil.toBean(json, TradeConfigParam.class);
        return ObjectUtil.defaultIfNull(tradeConfig.getSupplierSettleDays(), DEFAULT_SETTLE_DAYS);
    }

    private BigDecimal sumSettledMoney(Date settleTimeStart, Date settleTimeEnd) {
        QueryWrapper<FinanceOrderSettled> queryWrapper = new QueryWrapper<FinanceOrderSettled>().checkSqlInjection();
        queryWrapper.select("IFNULL(SUM(supplier_money),0) AS totalMoney");
        queryWrapper.lambda()
                .eq(FinanceOrderSettled::getSettleStatus, FinanceSettleStatusEnum.SETTLED.getValue())
                .eq(FinanceOrderSettled::getDeleteFlag, CommonDeleteFlagEnum.NOT_DELETE.name());
        if (ObjectUtil.isNotEmpty(settleTimeStart)) {
            queryWrapper.lambda().ge(FinanceOrderSettled::getSettleTime, settleTimeStart);
        }
        if (ObjectUtil.isNotEmpty(settleTimeEnd)) {
            queryWrapper.lambda().le(FinanceOrderSettled::getSettleTime, settleTimeEnd);
        }
        Map<String, Object> map = this.getMap(queryWrapper);
        if (map == null || map.get("totalMoney") == null) {
            return BigDecimal.ZERO;
        }
        Object value = map.get("totalMoney");
        if (value instanceof BigDecimal bigDecimal) {
            return bigDecimal;
        }
        return new BigDecimal(String.valueOf(value));
    }

    /** 写当日结算批次汇总，供财务列表对账。 */
    private void saveSettleBatch(Date settleDate, int orderCount, int supplierCount,
                                 BigDecimal supplierMoney, BigDecimal sysMoney) {
        FinanceSettleBatch batch = new FinanceSettleBatch();
        batch.setId(FinanceSerialIdUtil.nextSerialId(this));
        batch.setTenantId("-1");
        batch.setBatchNo("FB" + DateUtil.format(settleDate, "yyyyMMddHHmmss")
                + String.valueOf(IdWorker.getId()).substring(14));
        batch.setSettleDate(settleDate);
        batch.setOrderCount(orderCount);
        batch.setSupplierCount(supplierCount);
        batch.setSupplierMoney(supplierMoney);
        batch.setSysMoney(sysMoney);
        batch.setRemark("账期到期自动结算");
        financeSettleBatchMapper.insert(batch);
    }

    private void fillBuyerInfo(List<FinanceOrderSettled> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        List<Long> orderIds = records.stream()
                .map(FinanceOrderSettled::getOrderId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, ShopOrder> orderMap = orderIds.isEmpty() ? Collections.emptyMap()
                : orderApi.listByIds(orderIds).stream()
                .collect(Collectors.toMap(ShopOrder::getId, o -> o, (a, b) -> a));
        List<Long> userIds = orderMap.values().stream()
                .map(ShopOrder::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, MemberClientUser> userMap = userIds.isEmpty() ? Collections.emptyMap()
                : memberClientUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(MemberClientUser::getId, u -> u, (a, b) -> a));
        for (FinanceOrderSettled record : records) {
            ShopOrder order = orderMap.get(record.getOrderId());
            if (order == null) {
                continue;
            }
            record.setUserId(order.getUserId());
            record.setUserName(StrUtil.blankToDefault(order.getUserName(), null));
            MemberClientUser user = userMap.get(record.getUserId());
            if (user != null) {
                record.setCid(user.getCid());
                record.setAccount(user.getAccount());
                if (StrUtil.isBlank(record.getUserName())) {
                    record.setUserName(StrUtil.blankToDefault(user.getName(), user.getNickname()));
                }
            }
        }
    }

    /**
     * 组装结算记录的供应商名称（按拆分明细聚合，多个以、分隔）
     */
    private void fillSupplierNames(List<FinanceOrderSettled> records) {
        if (CollUtil.isEmpty(records)) {
            return;
        }
        List<Long> settledIds = records.stream().map(FinanceOrderSettled::getId).distinct().toList();
        List<FinanceOrderSettledItem> items = financeOrderSettledItemMapper.selectList(
                new LambdaQueryWrapper<FinanceOrderSettledItem>()
                        .in(FinanceOrderSettledItem::getSettledId, settledIds)
                        .eq(FinanceOrderSettledItem::getDeleteFlag, CommonDeleteFlagEnum.NOT_DELETE.name()));
        if (CollUtil.isEmpty(items)) {
            return;
        }
        Map<Long, List<FinanceOrderSettledItem>> itemsBySettledId = items.stream()
                .collect(Collectors.groupingBy(FinanceOrderSettledItem::getSettledId));
        Set<Long> supplierIds = items.stream().map(FinanceOrderSettledItem::getSupplierId)
                .filter(java.util.Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> supplierNameMap = new HashMap<>();
        if (CollUtil.isNotEmpty(supplierIds)) {
            supplierNameMap.putAll(supplierService.listByIds(supplierIds).stream()
                    .collect(Collectors.toMap(Supplier::getId, Supplier::getSupplierName, (a, b) -> a)));
        }
        for (FinanceOrderSettled record : records) {
            List<FinanceOrderSettledItem> recordItems = itemsBySettledId.get(record.getId());
            if (CollUtil.isEmpty(recordItems)) {
                continue;
            }
            String names = recordItems.stream()
                    .map(item -> supplierNameMap.getOrDefault(item.getSupplierId(), ""))
                    .filter(java.util.Objects::nonNull)
                    .distinct()
                    .collect(Collectors.joining("、"));
            record.setSupplierNames(StrUtil.isBlank(names) ? null : names);
        }
    }

    /** 按订单商品拆供应商金额：结算价优先，否则按比例。 */
    private SupplierAggregate aggregateSupplierAmounts(Long orderId, int globalSettleDays) {
        SupplierAggregate aggregate = new SupplierAggregate();
        List<ShopOrderProduct> orderProducts = orderApi.listProductsByOrderId(orderId);
        for (ShopOrderProduct orderProduct : orderProducts) {
            ShopProduct product = shopProductService.getById(orderProduct.getProductId());
            if (ObjectUtil.isEmpty(product) || product.getSupplierId() == null) {
                continue;
            }
            Supplier supplier = supplierService.getById(product.getSupplierId());
            if (ObjectUtil.isEmpty(supplier)) {
                continue;
            }
            BigDecimal lineMoney;
            if (SETTLE_MODE_BY_SETTLE_PRICE.equals(supplier.getSettleMode())) {
                BigDecimal settlePrice = orderProduct.getSettlePrice();
                if (settlePrice == null) {
                    throw new CommonException("订单商品缺少结算价，无法结算");
                }
                lineMoney = settlePrice.multiply(BigDecimal.valueOf(ObjectUtil.defaultIfNull(orderProduct.getQuantity(), 0)));
            } else {
                // 按结算比例从行金额抽，缺省 0 表示本行不结算
                int settleRate = ObjectUtil.defaultIfNull(supplier.getSettleRate(), 0);
                BigDecimal totalAmount = ObjectUtil.defaultIfNull(orderProduct.getTotalAmount(), BigDecimal.ZERO);
                lineMoney = totalAmount.multiply(BigDecimal.valueOf(settleRate))
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            }
            aggregate.amountMap.merge(String.valueOf(product.getSupplierId()), lineMoney, BigDecimal::add);

            int settleDays = ObjectUtil.defaultIfNull(supplier.getSettleDays(), globalSettleDays);
            if (aggregate.maxSettleDays == null || settleDays > aggregate.maxSettleDays) {
                // 一单多供应商时取最长账期，避免有人提前入账
                aggregate.maxSettleDays = settleDays;
            }
        }
        return aggregate;
    }

    /**
     * 供应商拆分明细聚合结果
     */
    private static class SupplierAggregate {

        private final Map<String, BigDecimal> amountMap = new HashMap<>();

        private Integer maxSettleDays;
    }
}
