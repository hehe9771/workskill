/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.waterpurchase.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.util.CommonDownloadUtil;
import vip.ql.common.util.CommonResponseUtil;
import vip.ql.finance.modular.waterpurchase.param.FinanceWaterPurchaseBatchFillFreightParam;
import vip.ql.finance.modular.waterpurchase.param.FinanceWaterPurchaseBatchSettleParam;
import vip.ql.finance.modular.waterpurchase.param.FinanceWaterPurchaseExportRow;
import vip.ql.finance.modular.waterpurchase.param.FinanceWaterPurchaseFillFreightParam;
import vip.ql.finance.modular.waterpurchase.param.FinanceWaterPurchaseSettleParam;
import vip.ql.finance.modular.waterpurchase.service.FinanceWaterPurchaseService;
import vip.ql.logistics.modular.purchaseorder.entity.LogisticsPurchaseOrder;
import vip.ql.logistics.modular.purchaseorder.enums.LogisticsPurchaseOrderStatusEnum;
import vip.ql.logistics.modular.purchaseorder.mapper.LogisticsPurchaseOrderMapper;
import vip.ql.logistics.modular.purchaseorder.param.LogisticsPurchaseOrderPageParam;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 财务Water购买服务实现
 *
 * @author lyq
 */
@Slf4j
@Service
public class FinanceWaterPurchaseServiceImpl implements FinanceWaterPurchaseService {

    private static final Set<String> FREIGHT_ALLOWED = Set.of(
            LogisticsPurchaseOrderStatusEnum.PLANT_PENDING.getValue(),
            LogisticsPurchaseOrderStatusEnum.PLANT_CONFIRMED.getValue(),
            LogisticsPurchaseOrderStatusEnum.SHIPPING.getValue(),
            LogisticsPurchaseOrderStatusEnum.PARTIAL_RECEIVED.getValue(),
            LogisticsPurchaseOrderStatusEnum.COMPLETED.getValue());

    @Resource
    private LogisticsPurchaseOrderMapper purchaseOrderMapper;

    @Override
    public Page<LogisticsPurchaseOrder> page(LogisticsPurchaseOrderPageParam pageParam) {
        Page<LogisticsPurchaseOrder> page = purchaseOrderMapper.selectPage(CommonPageRequest.defaultPage(), buildQuery(pageParam));
        page.getRecords().forEach(this::fillView);
        return page;
    }

    /**
     * 填写运费：已结算或非法状态不能改，金额不能为负。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void fillFreight(FinanceWaterPurchaseFillFreightParam param) {
        LogisticsPurchaseOrder order = requireOrder(param.getId());
        if (!FREIGHT_ALLOWED.contains(order.getStatus())) {
            throw new CommonException("当前状态不可填写运费：{}", LogisticsPurchaseOrderStatusEnum.labelOf(order.getStatus()));
        }
        if ("Y".equalsIgnoreCase(order.getFreightSettled())) {
            throw new CommonException("运费已结算，不可修改");
        }
        BigDecimal freight = ObjectUtil.defaultIfNull(param.getFreightAmount(), BigDecimal.ZERO);
        if (freight.compareTo(BigDecimal.ZERO) < 0) {
            throw new CommonException("运费金额不能为负数");
        }
        order.setFreightAmount(freight);
        order.setFreightRemark(param.getFreightRemark());
        order.setFreightTime(new Date());
        if (StrUtil.isBlank(order.getFreightSettled())) {
            order.setFreightSettled("N");
        }
        purchaseOrderMapper.updateById(order);
    }

    /**
     * 结算运费：必须先填金额，已结算不能再点。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void settleFreight(String operatorName, FinanceWaterPurchaseSettleParam param) {
        LogisticsPurchaseOrder order = requireOrder(param.getId());
        if ("Y".equalsIgnoreCase(order.getFreightSettled())) {
            throw new CommonException("该订单运费已结算");
        }
        if (order.getFreightAmount() == null) {
            throw new CommonException("请先填写运费后再结算");
        }
        order.setFreightSettled("Y");
        order.setFreightSettleTime(new Date());
        order.setFreightSettleUser(StrUtil.blankToDefault(operatorName, "系统"));
        purchaseOrderMapper.updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchFillFreight(FinanceWaterPurchaseBatchFillFreightParam param) {
        if (ObjectUtil.isEmpty(param.getItems())) {
            throw new CommonException("运费明细不能为空");
        }
        for (FinanceWaterPurchaseFillFreightParam item : param.getItems()) {
            fillFreight(item);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSettleFreight(String operatorName, FinanceWaterPurchaseBatchSettleParam param) {
        if (ObjectUtil.isEmpty(param.getIds())) {
            throw new CommonException("id列表不能为空");
        }
        for (Long id : param.getIds()) {
            FinanceWaterPurchaseSettleParam one = new FinanceWaterPurchaseSettleParam();
            one.setId(id);
            settleFreight(operatorName, one);
        }
    }

    @Override
    public void export(LogisticsPurchaseOrderPageParam pageParam, HttpServletResponse response) throws IOException {
        LambdaQueryWrapper<LogisticsPurchaseOrder> qw = buildQuery(pageParam);
        qw.last("LIMIT 5000");
        List<LogisticsPurchaseOrder> list = purchaseOrderMapper.selectList(qw);
        if (ObjectUtil.isEmpty(list)) {
            throw new CommonException("没有可导出的数据");
        }
        List<FinanceWaterPurchaseExportRow> rows = list.stream().map(order -> {
            fillView(order);
            FinanceWaterPurchaseExportRow row = new FinanceWaterPurchaseExportRow();
            row.setId(order.getId());
            row.setOrderNo(order.getOrderNo());
            row.setCarrierName(order.getCarrierName());
            row.setDriverName(order.getDriverName());
            row.setWarehouseName(order.getWarehouseName());
            row.setPlantName(order.getPlantName());
            row.setTotalQuantity(order.getTotalQuantity());
            row.setAmount(order.getAmount());
            row.setFreightAmount(order.getFreightAmount());
            row.setFreightRemark(order.getFreightRemark());
            row.setFreightTime(order.getFreightTime());
            row.setFreightSettledLabel("Y".equalsIgnoreCase(order.getFreightSettled()) ? "已结算" : "未结算");
            row.setFreightSettleTime(order.getFreightSettleTime());
            row.setFreightSettleUser(order.getFreightSettleUser());
            row.setStatusLabel(order.getStatusLabel());
            row.setApproveTime(order.getApproveTime());
            row.setShippingTime(order.getShippingTime());
            row.setReceiveTime(order.getReceiveTime());
            row.setRemark(order.getRemark());
            row.setCreateTime(order.getCreateTime());
            return row;
        }).collect(Collectors.toList());

        File tempFile = null;
        try {
            String fileName = "水采购订单_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
            tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
            EasyExcel.write(tempFile.getPath(), FinanceWaterPurchaseExportRow.class).sheet("水采购订单").doWrite(rows);
            CommonDownloadUtil.download(tempFile, response);
        } catch (Exception e) {
            log.error(">>> 水采购订单导出失败：", e);
            CommonResponseUtil.renderError(response, "水采购订单导出失败");
        } finally {
            FileUtil.del(tempFile);
        }
    }

    private LambdaQueryWrapper<LogisticsPurchaseOrder> buildQuery(LogisticsPurchaseOrderPageParam pageParam) {
        LambdaQueryWrapper<LogisticsPurchaseOrder> qw = new LambdaQueryWrapper<>();
        // 财务列表固定已完成
        qw.eq(LogisticsPurchaseOrder::getStatus, LogisticsPurchaseOrderStatusEnum.COMPLETED.getValue());
        if (StrUtil.isNotBlank(pageParam.getOrderNo())) {
            qw.like(LogisticsPurchaseOrder::getOrderNo, pageParam.getOrderNo());
        }
        if (pageParam.getWarehouseId() != null) {
            qw.eq(LogisticsPurchaseOrder::getWarehouseId, pageParam.getWarehouseId());
        }
        if (pageParam.getPlantId() != null) {
            qw.eq(LogisticsPurchaseOrder::getPlantId, pageParam.getPlantId());
        }
        if (pageParam.getCarrierId() != null) {
            qw.eq(LogisticsPurchaseOrder::getCarrierId, pageParam.getCarrierId());
        }
        if (StrUtil.isNotBlank(pageParam.getFreightSettled())) {
            if ("Y".equalsIgnoreCase(pageParam.getFreightSettled())) {
                qw.eq(LogisticsPurchaseOrder::getFreightSettled, "Y");
            } else if ("N".equalsIgnoreCase(pageParam.getFreightSettled())) {
                qw.and(w -> w.eq(LogisticsPurchaseOrder::getFreightSettled, "N")
                        .or().isNull(LogisticsPurchaseOrder::getFreightSettled)
                        .or().eq(LogisticsPurchaseOrder::getFreightSettled, ""));
            }
        }
        if (StrUtil.isNotBlank(pageParam.getReceiveTimeBegin())) {
            qw.ge(LogisticsPurchaseOrder::getReceiveTime,
                    DateUtil.beginOfDay(DateUtil.parseDate(pageParam.getReceiveTimeBegin())));
        }
        if (StrUtil.isNotBlank(pageParam.getReceiveTimeEnd())) {
            qw.le(LogisticsPurchaseOrder::getReceiveTime,
                    DateUtil.endOfDay(DateUtil.parseDate(pageParam.getReceiveTimeEnd())));
        }
        qw.orderByDesc(LogisticsPurchaseOrder::getReceiveTime)
                .orderByDesc(LogisticsPurchaseOrder::getId);
        return qw;
    }

    private void fillView(LogisticsPurchaseOrder order) {
        order.setStatusLabel(LogisticsPurchaseOrderStatusEnum.labelOf(order.getStatus()));
        if (StrUtil.isBlank(order.getFreightSettled())) {
            order.setFreightSettled("N");
        }
    }

    private LogisticsPurchaseOrder requireOrder(Long id) {
        LogisticsPurchaseOrder order = purchaseOrderMapper.selectById(id);
        if (order == null) {
            throw new CommonException("采购订单不存在，id值为：{}", id);
        }
        return order;
    }
}
