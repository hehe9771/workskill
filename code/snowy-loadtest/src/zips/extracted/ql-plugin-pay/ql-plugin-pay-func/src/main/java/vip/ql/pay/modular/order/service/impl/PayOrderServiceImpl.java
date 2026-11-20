/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.service.impl;

import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alipay.api.response.AlipayTradeFastpayRefundQueryResponse;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.binarywang.wxpay.bean.result.WxPayRefundQueryV3Result;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import vip.ql.common.cache.CommonCacheOperator;
import vip.ql.common.enums.CommonSortOrderEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.util.CommonDownloadUtil;
import vip.ql.common.util.CommonResponseUtil;
import vip.ql.dev.api.DevDictApi;
import vip.ql.pay.api.enums.PayStatusEnum;
import vip.ql.pay.api.event.PayClosedOrderPaidEvent;
import vip.ql.pay.api.event.PaySuccessEvent;
import vip.ql.pay.api.pojo.PayCreateParam;
import vip.ql.pay.api.pojo.PayPrepareParam;
import vip.ql.pay.api.pojo.PayPrepareResult;
import vip.ql.pay.core.channel.PayChannelHandler;
import vip.ql.pay.core.channel.PayChannelNotifyResult;
import vip.ql.pay.core.channel.PayChannelPayResult;
import vip.ql.pay.core.channel.PayChannelRegistry;
import vip.ql.pay.core.consts.PayOrderConstants;
import vip.ql.pay.core.consts.PayProductConstants;
import vip.ql.pay.core.enums.PayYesNoEnum;
import vip.ql.pay.core.util.PayInternalNotifySupport;
import vip.ql.pay.core.util.PayNotifySecurityUtils;
import vip.ql.pay.modular.ali.service.PayAliService;
import vip.ql.pay.modular.channel.entity.PayMerchant;
import vip.ql.pay.modular.channel.entity.PayRouteRule;
import vip.ql.pay.modular.channel.mapper.PayMerchantMapper;
import vip.ql.pay.modular.channel.mapper.PayRouteRuleMapper;
import vip.ql.pay.modular.channel.service.PayQuotaDayService;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.entity.PayOrderDetails;
import vip.ql.pay.modular.order.entity.PayOrderRefund;
import vip.ql.pay.modular.order.enums.PayOrderPayPlatformEnum;
import vip.ql.pay.modular.order.enums.PayOrderPayStatusEnum;
import vip.ql.pay.modular.order.enums.PayOrderRefundStatusEnum;
import vip.ql.pay.modular.order.mapper.PayOrderMapper;
import vip.ql.pay.modular.order.param.PayOrderCreateParam;
import vip.ql.pay.modular.order.param.PayOrderExportRow;
import vip.ql.pay.modular.order.param.PayOrderIdParam;
import vip.ql.pay.modular.order.param.PayOrderPageParam;
import vip.ql.pay.modular.order.param.PayOrderRefundParam;
import vip.ql.pay.modular.order.support.PayRefundCap;
import vip.ql.pay.modular.order.support.PayRefundNoHolder;
import vip.ql.pay.modular.wx.support.WxRefundStatusMapper;
import vip.ql.pay.modular.order.service.PayOrderDetailsService;
import vip.ql.pay.modular.order.service.PayOrderRefundService;
import vip.ql.pay.modular.order.service.PayOrderService;
import vip.ql.pay.modular.order.service.PayOrderSnapshotService;
import vip.ql.pay.modular.wx.service.PayWxService;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 订单Service接口实现类
 *
 * @author xuyuxiang
 **/
@Slf4j
@Service
public class PayOrderServiceImpl extends ServiceImpl<PayOrderMapper, PayOrder> implements PayOrderService {

    private static final long NOTIFY_REPLAY_TTL_SECONDS = 24 * 60 * 60L;
    private static final ZoneId SHANGHAI_ZONE = ZoneId.of("Asia/Shanghai");
    private static final List<String> QUOTA_TERMINAL_PAY_STATUSES = List.of(
            "SUCCESS", "TRADE_SUCCESS", "TRADE_FINISHED",
            "TRADE_CLOSED", "CLOSED", "REVOKED", "PAYERROR");
    /** 关单后到账的退款单号后缀，固定下来保证通道重复回调只退一笔 */
    private static final String CLOSED_PAID_REFUND_SUFFIX = "-CLOSED";

    @Resource
    private PlatformTransactionManager transactionManager;

    private <T> T paymentTransaction(java.util.function.Supplier<T> action) {
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        return template.execute(status -> action.get());
    }

    private static boolean merged(PayOrder order) {
        return order.getOutTradeNo() != null && order.getOutTradeNo().startsWith("GP");
    }

    @Resource
    private PayAliService payAliService;

    @Resource
    private PayWxService payWxService;

    @Lazy
    @Resource
    private PayChannelRegistry payChannelRegistry;

    @Resource
    private ApplicationEventPublisher applicationEventPublisher;

    @Resource
    private CommonCacheOperator commonCacheOperator;

    @Resource
    private PayOrderRefundService payOrderRefundService;

    @Resource
    private PayOrderDetailsService payOrderDetailsService;

    @Resource
    private PayQuotaDayService payQuotaDayService;

    @Resource
    private PayRouteRuleMapper payRouteRuleMapper;

    @Resource
    private PayMerchantMapper payMerchantMapper;

    @Resource
    private DevDictApi devDictApi;

    @Resource
    private PayOrderSnapshotService payOrderSnapshotService;

    /** 支付成功后冻结当时的支付方式、请求报文、返回报文和回调报文。失败不影响入账。 */
    private void savePaySnapshot(PayOrder payOrder, String notifyRaw) {
        if (payOrderSnapshotService == null || payOrder == null) {
            return;
        }
        try {
            payOrderSnapshotService.saveOnPaid(payOrder, notifyRaw);
        } catch (Exception ex) {
            log.warn("保存支付快照失败 outTradeNo={} err={}", payOrder.getOutTradeNo(), ex.getMessage());
        }
    }

    /**
     * 管理端演示下单：固定 0.03 元 + 三个 0.01 明细，真实业务请走 createOrderByApi。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public PayOrder createOrder(PayOrderCreateParam payOrderCreateParam) {
        // 校验支付平台
        PayOrderPayPlatformEnum.validate(payOrderCreateParam.getPayPlatform());
        // 构造一个订单
        PayOrder payOrder = new PayOrder();
        payOrder.setTenantId("-1");
        payOrder.setPayPlatform(payOrderCreateParam.getPayPlatform());
        payOrder.setOutTradeNo(String.valueOf(IdWorker.getId()));
        payOrder.setSubject(PayOrderConstants.ORDER_SUBJECT);
        payOrder.setBody(PayOrderConstants.ORDER_BODY);
        // 订单共0.03元
        payOrder.setOrderAmount(PayOrderConstants.ORDER_TOTAL_AMOUNT_YUAN);
        payOrder.setPayStatus(PayOrderPayStatusEnum.NO_TRADE.getValue());
        payOrder.setHasRefund(PayYesNoEnum.N.getValue());
        this.save(payOrder);

        // 模拟构造三个产品
        for (int i = 0; i < 3; i++) {
            PayOrderDetails payOrderDetails = new PayOrderDetails();
            payOrderDetails.setTenantId(payOrder.getTenantId());
            payOrderDetails.setOrderId(payOrder.getId());
            payOrderDetails.setProductId(IdWorker.getId());
            payOrderDetails.setProductName(PayProductConstants.PRODUCT_NAME);
            // 每个商品0.01元
            payOrderDetails.setProductAmount(PayProductConstants.PRODUCT_AMOUNT);
            payOrderDetails.setProductCount(1);
            payOrderDetailsService.save(payOrderDetails);
        }
        return payOrder;
    }

    @Override
    public Page<PayOrder> page(PayOrderPageParam payOrderPageParam) {
        return this.page(CommonPageRequest.defaultPage(), buildPageQueryWrapper(payOrderPageParam));
    }

    @Override
    public void export(PayOrderPageParam payOrderPageParam, HttpServletResponse response) throws IOException {
        QueryWrapper<PayOrder> queryWrapper = buildPageQueryWrapper(payOrderPageParam);
        queryWrapper.last("LIMIT 5000");
        List<PayOrder> list = this.list(queryWrapper);
        if (ObjectUtil.isEmpty(list)) {
            throw new CommonException("没有可导出的数据");
        }
        List<PayOrderExportRow> rows = list.stream().map(payOrder -> {
            PayOrderExportRow row = new PayOrderExportRow();
            row.setId(payOrder.getId());
            row.setOutTradeNo(payOrder.getOutTradeNo());
            row.setTradeNo(payOrder.getTradeNo());
            row.setThirdTradeNo(payOrder.getThirdTradeNo());
            row.setSubject(payOrder.getSubject());
            row.setBody(payOrder.getBody());
            row.setOrderAmount(payOrder.getOrderAmount());
            row.setPayAmount(payOrder.getPayAmount());
            row.setPayPlatformLabel(resolveDictLabel("PAY_PLATFORM", payOrder.getPayPlatform()));
            row.setPayStatusLabel(resolveDictLabel("PAY_STATUS", payOrder.getPayStatus()));
            row.setHasRefundLabel("Y".equalsIgnoreCase(payOrder.getHasRefund()) ? "是" : "否");
            row.setPayUserId(payOrder.getPayUserId());
            row.setPayAccount(payOrder.getPayAccount());
            row.setBalanceQty(payOrder.getBalanceQty());
            row.setPaySource(payOrder.getPaySource());
            row.setChannelCode(payOrder.getChannelCode());
            row.setFeeRate(payOrder.getFeeRate());
            row.setMerchantId(payOrder.getMerchantId());
            row.setPayTime(payOrder.getPayTime());
            row.setCreateTime(payOrder.getCreateTime());
            return row;
        }).collect(Collectors.toList());

        File tempFile = null;
        try {
            String fileName = "支付订单_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
            tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
            EasyExcel.write(tempFile.getPath(), PayOrderExportRow.class).sheet("支付订单").doWrite(rows);
            CommonDownloadUtil.download(tempFile, response);
        } catch (Exception e) {
            log.error(">>> 支付订单导出失败：", e);
            CommonResponseUtil.renderError(response, "支付订单导出失败");
        } finally {
            FileUtil.del(tempFile);
        }
    }

    private QueryWrapper<PayOrder> buildPageQueryWrapper(PayOrderPageParam payOrderPageParam) {
        QueryWrapper<PayOrder> queryWrapper = new QueryWrapper<PayOrder>().checkSqlInjection();
        if(ObjectUtil.isNotEmpty(payOrderPageParam.getSearchKey())) {
            queryWrapper.lambda().like(PayOrder::getOutTradeNo, payOrderPageParam.getSearchKey()).or()
                    .like(PayOrder::getTradeNo, payOrderPageParam.getSearchKey()).or()
                    .like(PayOrder::getSubject, payOrderPageParam.getSearchKey()).or()
                    .like(PayOrder::getBody, payOrderPageParam.getSearchKey());
        }
        if(ObjectUtil.isNotEmpty(payOrderPageParam.getPayPlatform())) {
            queryWrapper.lambda().eq(PayOrder::getPayPlatform, payOrderPageParam.getPayPlatform());
        }
        if(ObjectUtil.isNotEmpty(payOrderPageParam.getPayStatus())) {
            queryWrapper.lambda().eq(PayOrder::getPayStatus, payOrderPageParam.getPayStatus());
        }
        if(ObjectUtil.isNotEmpty(payOrderPageParam.getHasRefund())) {
            queryWrapper.lambda().eq(PayOrder::getHasRefund, payOrderPageParam.getHasRefund());
        }
        if(ObjectUtil.isAllNotEmpty(payOrderPageParam.getStartCreateTime(), payOrderPageParam.getEndCreateTime())) {
            queryWrapper.lambda().ge(PayOrder::getCreateTime, DateUtil.parse(payOrderPageParam.getStartCreateTime()))
                    .le(PayOrder::getCreateTime, DateUtil.parse(payOrderPageParam.getEndCreateTime()));
        }
        if(ObjectUtil.isAllNotEmpty(payOrderPageParam.getStartPayTime(), payOrderPageParam.getEndPayTime())) {
            queryWrapper.lambda().ge(PayOrder::getPayTime, DateUtil.parse(payOrderPageParam.getStartPayTime()))
                    .le(PayOrder::getPayTime, DateUtil.parse(payOrderPageParam.getEndPayTime()));
        }
        if(ObjectUtil.isAllNotEmpty(payOrderPageParam.getSortField(), payOrderPageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(payOrderPageParam.getSortOrder());
            queryWrapper.orderBy(true, payOrderPageParam.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(payOrderPageParam.getSortField()));
        } else {
            queryWrapper.lambda().orderByDesc(PayOrder::getCreateTime);
        }
        return queryWrapper;
    }

    private String resolveDictLabel(String typeCode, String value) {
        if (StrUtil.isBlank(value)) {
            return value;
        }
        return StrUtil.blankToDefault(devDictApi.getDictLabel(typeCode, value), value);
    }

    /**
     * 退款列表：先按通道查官方退款状态，再返回库里的退款行。
     */
    @Override
    public List<PayOrderRefund> refundList(PayOrderIdParam payOrderIdParam) {
        PayOrder payOrder = this.queryEntity(payOrderIdParam.getId());
        syncPendingRefundStatuses(payOrder);
        return payOrderRefundService.list(new LambdaQueryWrapper<PayOrderRefund>().eq(PayOrderRefund::getOrderId,
                payOrderIdParam.getId()));
    }

    @Override
    public List<PayOrderRefund> syncAndListRefundsByOutTradeNo(String outTradeNo) {
        PayOrder payOrder = this.queryByOutTradeNo(outTradeNo);
        if (ObjectUtil.isEmpty(payOrder)) {
            return null;
        }
        syncPendingRefundStatuses(payOrder);
        return payOrderRefundService.list(new LambdaQueryWrapper<PayOrderRefund>()
                .eq(PayOrderRefund::getOrderId, payOrder.getId()));
    }

    /**
     * 官方通道在途退款逐笔向渠道同步终态；聚合通道交给 handler 整单同步。
     */
    private void syncPendingRefundStatuses(PayOrder payOrder) {
        PayChannelHandler handler = payChannelRegistry.getRequired(payOrder.getPayPlatform());
        // 先更新该订单下的退款信息（官方通道仍走原同步逻辑）
        payOrderRefundService.list(new LambdaQueryWrapper<PayOrderRefund>()
                .eq(PayOrderRefund::getOrderId, payOrder.getId())
                .eq(PayOrderRefund::getRefundStatus, PayOrderRefundStatusEnum.REFUND_PENDING.getValue())).forEach(payOrderRefund -> {
            if (payOrder.getPayPlatform().equals(PayOrderPayPlatformEnum.ALIPAY.getValue())) {
                AlipayTradeFastpayRefundQueryResponse alipayTradeFastpayRefundQueryResponse = payAliService
                        .refundQuery(payOrderRefund.getOutTradeNo(), payOrderRefund.getRefundNo());
                if (ObjectUtil.isNotEmpty(alipayTradeFastpayRefundQueryResponse)) {
                    String refundStatus = alipayTradeFastpayRefundQueryResponse.getRefundStatus();
                    if ("REFUND_SUCCESS".equals(refundStatus)) {
                        payOrderRefundService.updateRefundInfo(payOrderRefund.getRefundNo(), PayOrderRefundStatusEnum.REFUND_SUCCESS.getValue(),
                                alipayTradeFastpayRefundQueryResponse.getGmtRefundPay());
                    } else {
                        payOrderRefundService.updateRefundInfo(payOrderRefund.getRefundNo(), PayOrderRefundStatusEnum.REFUND_FAIL.getValue(),
                                null);
                    }
                }
            } else if (payOrder.getPayPlatform().equals(PayOrderPayPlatformEnum.WXPAY.getValue())) {
                WxPayRefundQueryV3Result wxPayRefundQueryV3Result = payWxService
                        .refundQuery(payOrderRefund.getOutTradeNo(), payOrderRefund.getRefundNo());
                if (ObjectUtil.isNotEmpty(wxPayRefundQueryV3Result)) {
                    String localStatus = WxRefundStatusMapper.map(wxPayRefundQueryV3Result.getStatus());
                    payOrderRefundService.updateRefundInfo(payOrderRefund.getRefundNo(), localStatus,
                            PayOrderRefundStatusEnum.REFUND_SUCCESS.getValue().equals(localStatus)
                                    ? DateUtil.parse(wxPayRefundQueryV3Result.getSuccessTime()) : null);
                }
            } else {
                // 聚合通道：保留 pending，等待回调
                handler.sync(payOrder);
            }
        });
    }

    /**
     * 走渠道退款。行锁后校验剩余可退，并固定渠道退款单号。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void doRefund(PayOrderRefundParam payOrderRefundParam) {
        PayOrder payOrder = this.queryEntity(payOrderRefundParam.getId());
        payOrder = this.doValidOrder(payOrder, true);
        this.executeRefund(payOrderRefundParam, payOrder.getId());
    }

    /**
     * 关单后到账的兜底退款：钱已经在通道里，按回调金额原路退回。
     * 固定退款单号保证通道重复回调只退一笔。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void refundClosedOrderPayment(String outTradeNo, String payAmount) {
        PayOrder payOrder = queryByOutTradeNo(outTradeNo);
        if (ObjectUtil.isEmpty(payOrder)) {
            log.warn("关单后到账退款找不到支付单 outTradeNo={}", outTradeNo);
            return;
        }
        if (PayYesNoEnum.Y.getValue().equalsIgnoreCase(payOrder.getHasRefund())) {
            return;
        }
        String amount = StrUtil.blankToDefault(payAmount,
                StrUtil.blankToDefault(payOrder.getPayAmount(), payOrder.getOrderAmount()));
        if (StrUtil.isBlank(amount)) {
            log.warn("关单后到账退款缺少金额 outTradeNo={}", outTradeNo);
            return;
        }
        PayOrderRefundParam refundParam = new PayOrderRefundParam();
        refundParam.setId(payOrder.getId());
        refundParam.setRefundAmount(amount);
        refundParam.setOutRefundNo(outTradeNo + CLOSED_PAID_REFUND_SUFFIX);
        this.executeRefund(refundParam, payOrder.getId());
        log.warn("关单后到账已原路退回 outTradeNo={} refundAmount={}", outTradeNo, amount);
    }

    private void executeRefund(PayOrderRefundParam payOrderRefundParam, Long payOrderId) {
        PayOrder locked = this.baseMapper.selectByIdForUpdate(payOrderId);
        if (ObjectUtil.isEmpty(locked)) {
            throw new CommonException("订单不存在，id值为：{}", payOrderId);
        }
        BigDecimal requested = parseMoney(payOrderRefundParam.getRefundAmount());
        BigDecimal paid = parseMoney(StrUtil.blankToDefault(locked.getPayAmount(), locked.getOrderAmount()));
        BigDecimal active = payOrderRefundService.sumActiveRefund(locked.getId());
        PayOrderRefund pending = payOrderRefundService.findLatestPendingByOrderId(locked.getId());
        String pendingNo = pending == null ? null : pending.getRefundNo();
        BigDecimal counted = active;
        if (pending != null && sameRefundAttempt(payOrderRefundParam.getOutRefundNo(), pendingNo)) {
            BigDecimal pendingAmount = parseMoney(pending.getRefundAmount());
            if (pendingAmount.compareTo(requested) != 0) {
                throw new CommonException("存在处理中的退款，请先完成或关闭后再开新退款");
            }
            counted = active.subtract(pendingAmount);
        }
        PayRefundCap.assertWithinPaid(paid, counted, requested);
        String refundNo = PayRefundCap.resolveOutRefundNo(payOrderRefundParam.getOutRefundNo(), pendingNo);
        PayOrderRefund existing = payOrderRefundService.findByRefundNo(refundNo);
        if (existing != null
                && PayOrderRefundStatusEnum.REFUND_SUCCESS.getValue().equals(existing.getRefundStatus())) {
            return;
        }
        PayRefundNoHolder.set(refundNo);
        try {
            payChannelRegistry.getRequired(locked.getPayPlatform()).refund(locked, payOrderRefundParam.getRefundAmount());
        } finally {
            PayRefundNoHolder.clear();
        }
        PayOrderRefund saved = payOrderRefundService.findByRefundNo(refundNo);
        if (saved != null
                && PayOrderRefundStatusEnum.REFUND_SUCCESS.getValue().equals(saved.getRefundStatus())) {
            this.update(new LambdaUpdateWrapper<PayOrder>()
                    .eq(PayOrder::getId, locked.getId())
                    .set(PayOrder::getHasRefund, PayYesNoEnum.Y.getValue()));
        }
    }

    private static boolean sameRefundAttempt(String requestedNo, String pendingNo) {
        return StrUtil.isBlank(requestedNo) || pendingNo.equals(StrUtil.trim(requestedNo));
    }

    private static BigDecimal parseMoney(String raw) {
        if (StrUtil.isBlank(raw)) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(raw.trim());
        } catch (NumberFormatException ex) {
            throw new CommonException("退款金额无效");
        }
    }

    @Override
    public void delete(List<PayOrderIdParam> payOrderIdParamList) {
        List<Long> payOrderIdList = CollStreamUtil.toList(payOrderIdParamList, PayOrderIdParam::getId);
        if(ObjectUtil.isNotEmpty(payOrderIdList)) {
            payOrderRefundService.remove(new LambdaQueryWrapper<PayOrderRefund>().in(PayOrderRefund::getOrderId, payOrderIdList));
            this.removeByIds(payOrderIdList);
        }
    }

    @Override
    public PayOrder queryEntity(Long id) {
        PayOrder payOrder = this.getById(id);
        if(ObjectUtil.isEmpty(payOrder)) {
            throw new CommonException("订单不存在，id值为：{}", id);
        }
        return payOrder;
    }

    @Override
    public void sync(List<PayOrderIdParam> payOrderIdParamList) {
        List<Long> payOrderIdList = CollStreamUtil.toList(payOrderIdParamList, PayOrderIdParam::getId);
        if (ObjectUtil.isNotEmpty(payOrderIdList)) {
            List<PayOrder> payOrderList = this.listByIds(payOrderIdList);
            if (ObjectUtil.isNotEmpty(payOrderList)) {
                payOrderList.forEach(payOrder -> payChannelRegistry.getRequired(payOrder.getPayPlatform()).sync(payOrder));
            }
        }
    }

    /**
     * 关单：本地未交易直接改关闭；已有三方单号才调渠道关单。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void close(List<PayOrderIdParam> payOrderIdParamList) {
        List<Long> payOrderIdList = CollStreamUtil.toList(payOrderIdParamList, PayOrderIdParam::getId);
        if (ObjectUtil.isNotEmpty(payOrderIdList)) {
            List<PayOrder> payOrderList = this.listByIds(payOrderIdList);
            if (ObjectUtil.isNotEmpty(payOrderList)) {
                payOrderList.forEach(payOrder -> {
                    payOrder = this.doValidOrder(payOrder, false);
                    if (payOrder.getPayStatus().equals(PayOrderPayStatusEnum.TRADE_CLOSED.getValue())) {
                        throw new CommonException("该订单已经处于关闭状态");
                    }
                    if (isPaidOrClosed(payOrder)) {
                        return;
                    }
                    if (payOrder.getPayStatus().equals(PayOrderPayStatusEnum.NO_TRADE.getValue())) {
                        if (tryMarkClosed(payOrder)) {
                            releaseQuota(payOrder);
                        }
                    } else {
                        closeChannelThenMarkClosed(payOrder);
                    }
                });
            }
        }
    }

    /**
     * 同步渠道后再校验：退款场景要求已经产生过交易。
     *
     * @author xuyuxiang
     * @date 2026/8/19 15:15
     **/
    private PayOrder doValidOrder(PayOrder payOrder, boolean isRefund) {
        PayOrderIdParam payOrderIdParam = new PayOrderIdParam();
        payOrderIdParam.setId(payOrder.getId());
        this.sync(CollectionUtil.newArrayList(payOrderIdParam));
        payOrder = this.queryEntity(payOrder.getId());
        if(isRefund) {
            if(payOrder.getPayStatus().equals(PayOrderPayStatusEnum.NO_TRADE.getValue())) {
                throw new CommonException("订单未创建交易，不可进行此操作，id值为：{}", payOrder.getId());
            }
        }
        return payOrder;
    }

    /**
     * 业务下单：同商户单号幂等返回；唯一键冲突后再比对平台和金额。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public PayOrder createOrderByApi(PayCreateParam param) {
        PayOrderPayPlatformEnum.validate(param.getPayPlatform());
        if (StrUtil.isNotBlank(param.getOutTradeNo())) {
            PayOrder existing = queryByOutTradeNo(param.getOutTradeNo());
            if (ObjectUtil.isNotEmpty(existing)) {
                validateIdempotentCreate(existing, param);
                return existing;
            }
        }
        PayOrder payOrder = new PayOrder();
        // 下单联动支付单须带租户，避免 TenantLine 开启后查不到
        payOrder.setTenantId("-1");
        payOrder.setPayPlatform(param.getPayPlatform());
        payOrder.setOutTradeNo(ObjectUtil.isNotEmpty(param.getOutTradeNo()) ? param.getOutTradeNo() : String.valueOf(IdWorker.getId()));
        payOrder.setSubject(param.getSubject());
        payOrder.setBody(param.getBody());
        payOrder.setOrderAmount(param.getOrderAmount());
        payOrder.setPayStatus(PayOrderPayStatusEnum.NO_TRADE.getValue());
        payOrder.setHasRefund(PayYesNoEnum.N.getValue());
        payOrder.setPaySource(param.getPaySource());
        payOrder.setPayUserId(StrUtil.blankToDefault(param.getPayUserId(), param.getOpenId()));
        payOrder.setPayAccount(param.getBizOrderId());
        payOrder.setClientIp(param.getClientIp());
        payOrder.setChannelCode(param.getChannelHint());
        payOrder.setRouteRuleId(param.getRouteRuleId());
        payOrder.setPayMerchantId(param.getPayMerchantId());
        try {
            this.save(payOrder);
        } catch (DuplicateKeyException e) {
            PayOrder existing = queryByOutTradeNo(payOrder.getOutTradeNo());
            if (ObjectUtil.isEmpty(existing)) {
                throw e;
            }
            validateIdempotentCreate(existing, param);
            return existing;
        }
        reserveQuota(payOrder);
        return payOrder;
    }

    /** 幂等命中时平台或金额对不上，说明商户单号被另一笔单占用。 */
    private void validateIdempotentCreate(PayOrder existing, PayCreateParam param) {
        boolean sameAmount;
        try {
            sameAmount = new BigDecimal(existing.getOrderAmount())
                    .compareTo(new BigDecimal(param.getOrderAmount())) == 0;
        } catch (NumberFormatException e) {
            sameAmount = false;
        }
        if (!StrUtil.equals(existing.getPayPlatform(), param.getPayPlatform()) || !sameAmount) {
            throw new CommonException("商户订单号已存在且支付平台或金额不一致");
        }
    }

    @Override
    public PayOrder queryByOutTradeNo(String outTradeNo) {
        return this.getOne(new LambdaQueryWrapper<PayOrder>().eq(PayOrder::getOutTradeNo, outTradeNo));
    }

    @Override
    public List<String> listOutTradeNosByPayAccount(String payAccount) {
        if (StrUtil.isBlank(payAccount)) {
            return List.of();
        }
        return this.list(new LambdaQueryWrapper<PayOrder>()
                        .select(PayOrder::getOutTradeNo)
                        .eq(PayOrder::getPayAccount, payAccount.trim())
                        .last("LIMIT 5000"))
                .stream()
                .map(PayOrder::getOutTradeNo)
                .filter(StrUtil::isNotBlank)
                .toList();
    }

    @Override
    public Map<String, String> mapPaidMerchantIds(List<String> outTradeNos) {
        if (CollectionUtil.isEmpty(outTradeNos)) {
            return Map.of();
        }
        List<String> nos = outTradeNos.stream()
                .filter(StrUtil::isNotBlank)
                .map(String::trim)
                .distinct()
                .limit(500)
                .toList();
        if (nos.isEmpty()) {
            return Map.of();
        }
        List<PayOrder> orders = this.list(new LambdaQueryWrapper<PayOrder>()
                .select(PayOrder::getOutTradeNo, PayOrder::getMerchantId, PayOrder::getPayMerchantId,
                        PayOrder::getPayStatus, PayOrder::getHasRefund)
                .in(PayOrder::getOutTradeNo, nos));
        if (CollectionUtil.isEmpty(orders)) {
            return Map.of();
        }
        Map<String, String> result = new LinkedHashMap<>();
        List<PayOrder> needLookup = new ArrayList<>();
        for (PayOrder order : orders) {
            if (order == null || StrUtil.isBlank(order.getOutTradeNo()) || !isPaidApiStatus(order)) {
                continue;
            }
            if (StrUtil.isNotBlank(order.getMerchantId())) {
                result.put(order.getOutTradeNo(), order.getMerchantId().trim());
            } else if (order.getPayMerchantId() != null) {
                needLookup.add(order);
            }
        }
        if (needLookup.isEmpty() || payMerchantMapper == null) {
            return result;
        }
        Set<Long> merchantIds = new HashSet<>();
        for (PayOrder order : needLookup) {
            merchantIds.add(order.getPayMerchantId());
        }
        Map<Long, String> mchById = new HashMap<>();
        for (PayMerchant merchant : payMerchantMapper.selectBatchIds(merchantIds)) {
            if (merchant != null && merchant.getId() != null && StrUtil.isNotBlank(merchant.getMchId())) {
                mchById.put(merchant.getId(), merchant.getMchId().trim());
            }
        }
        for (PayOrder order : needLookup) {
            String mchId = mchById.get(order.getPayMerchantId());
            if (StrUtil.isNotBlank(mchId)) {
                result.put(order.getOutTradeNo(), mchId);
            }
        }
        return result;
    }

    /** 已支付或已退款都算付过款，未支付和已关闭不展示子商户号。 */
    private boolean isPaidApiStatus(PayOrder payOrder) {
        PayStatusEnum status = mapToApiStatus(payOrder);
        return PayStatusEnum.PAID.equals(status) || PayStatusEnum.REFUNDED.equals(status);
    }

    @Override
    public PayStatusEnum mapToApiStatus(PayOrder payOrder) {
        if (ObjectUtil.isEmpty(payOrder) || ObjectUtil.isEmpty(payOrder.getPayStatus())) {
            return PayStatusEnum.UNPAID;
        }
        // 已有退款记录优先标识为 REFUNDED
        if (PayYesNoEnum.Y.getValue().equals(payOrder.getHasRefund())) {
            return PayStatusEnum.REFUNDED;
        }
        String status = payOrder.getPayStatus();
        // 支付成功：支付宝 TRADE_SUCCESS / TRADE_FINISHED；微信 SUCCESS
        if ("TRADE_SUCCESS".equals(status) || "TRADE_FINISHED".equals(status) || "SUCCESS".equals(status)) {
            return PayStatusEnum.PAID;
        }
        // 关闭/撤销/失败
        if (PayOrderPayStatusEnum.TRADE_CLOSED.getValue().equals(status)
                || "TRADE_CLOSED".equals(status) || "CLOSED".equals(status)
                || "REVOKED".equals(status) || "PAYERROR".equals(status)) {
            return PayStatusEnum.CLOSED;
        }
        return PayStatusEnum.UNPAID;
    }

    /**
     * 拉起支付：已付直接返回。同一单 60 秒内只允许一个请求调用支付渠道。
     */
    @Override
    public PayPrepareResult preparePay(String outTradeNo, PayPrepareParam param) {
        PayOrder payOrder = queryByOutTradeNo(outTradeNo);
        if (ObjectUtil.isEmpty(payOrder)) {
            throw new CommonException("支付订单不存在");
        }
        if (PayStatusEnum.PAID.equals(mapToApiStatus(payOrder))) {
            PayPrepareResult paid = new PayPrepareResult();
            paid.setPaid(true);
            paid.setPayPlatform(payOrder.getPayPlatform());
            return paid;
        }
        if (PayStatusEnum.CLOSED.equals(mapToApiStatus(payOrder))) {
            throw new CommonException("支付订单已关闭，请刷新支付状态");
        }
        // Commit the launch claim before any channel call. A concurrent local close must
        // compare this marker; a second device must never issue the same launch again.
        if (merged(payOrder)) {
            boolean claimed = paymentTransaction(() -> this.update(new LambdaUpdateWrapper<PayOrder>()
                    .eq(PayOrder::getId, payOrder.getId())
                    .eq(PayOrder::getPayStatus, PayOrderPayStatusEnum.NO_TRADE.getValue())
                    .and(w -> w.isNull(PayOrder::getRequestRaw).or().eq(PayOrder::getRequestRaw, ""))
                    .set(PayOrder::getRequestRaw, "MERGED_LAUNCH_IN_FLIGHT")));
            if (!claimed) {
                PayPrepareResult pending = new PayPrepareResult();
                pending.setLaunching(true); pending.setPaid(false); pending.setPayPlatform(payOrder.getPayPlatform());
                return pending;
            }
        }
        String prepKey = "pay-prepare-lock:" + outTradeNo;
        String token = UUID.randomUUID().toString();
        if (!commonCacheOperator.putIfAbsent(prepKey, token, 60)) {
            if (merged(payOrder)) finishMergedLaunch(payOrder, "MERGED_LAUNCH_UNKNOWN");
            PayPrepareResult launching = new PayPrepareResult();
            launching.setLaunching(true);
            launching.setPaid(false);
            launching.setPayPlatform(payOrder.getPayPlatform());
            return launching;
        }
        PayChannelPayResult channelResult;
        try {
            channelResult = payChannelRegistry.getRequired(payOrder.getPayPlatform()).pay(payOrder, param);
        } catch (RuntimeException ex) {
            if (merged(payOrder)) finishMergedLaunch(payOrder, "MERGED_LAUNCH_UNKNOWN");
            commonCacheOperator.removeIfValue(prepKey, token);
            throw ex;
        }
        if (merged(payOrder)) finishMergedLaunch(payOrder,
                StrUtil.blankToDefault(channelResult.getRequestBody(), "MERGED_LAUNCH_SENT"));
        if (channelRejected(channelResult.getRawBody())) {
            commonCacheOperator.removeIfValue(prepKey, token);
        }
        // 同步支付成功（如余额）：落库并发布成功事件，与异步回调路径一致
        if (Boolean.TRUE.equals(channelResult.getPaid())) {
            PayChannelNotifyResult notify = PayInternalNotifySupport.syncPaid(payOrder, channelResult, param);
            if (!applyPayNotify(notify)) {
                commonCacheOperator.removeIfValue(prepKey, token);
                throw new CommonException("同步支付落库失败");
            }
            return channelResult.toPrepareResult(payOrder.getPayPlatform());
        }
        // 刷新可能被 handler 更新的字段
        PayOrder refreshed = queryByOutTradeNo(outTradeNo);
        if (ObjectUtil.isNotEmpty(refreshed)) {
            boolean changed = false;
            if (StrUtil.isNotBlank(channelResult.getThirdTradeNo())) {
                refreshed.setThirdTradeNo(channelResult.getThirdTradeNo());
                refreshed.setChannelCode(channelResult.getChannelCode());
                refreshed.setMerchantId(channelResult.getMerchantId());
                refreshed.setPayBody(channelResult.getRawBody());
                if (param != null) {
                    refreshed.setPaySource(param.getPaySource());
                    refreshed.setClientIp(param.getClientIp());
                }
                changed = true;
            }
            if (StrUtil.isBlank(refreshed.getPayBody()) && StrUtil.isNotBlank(channelResult.getRawBody())) {
                refreshed.setPayBody(channelResult.getRawBody());
                changed = true;
            }
            if (StrUtil.isNotBlank(channelResult.getRequestBody())) {
                refreshed.setRequestRaw(channelResult.getRequestBody());
                changed = true;
            }
            if (changed) {
                // Only update channel metadata: a callback may already have committed PAID.
                LambdaUpdateWrapper<PayOrder> metadata = new LambdaUpdateWrapper<PayOrder>()
                        .eq(PayOrder::getId, refreshed.getId())
                        .set(PayOrder::getPayBody, refreshed.getPayBody())
                        .set(PayOrder::getRequestRaw, refreshed.getRequestRaw());
                if (StrUtil.isNotBlank(channelResult.getThirdTradeNo())) metadata
                        .set(PayOrder::getThirdTradeNo, channelResult.getThirdTradeNo())
                        .set(PayOrder::getChannelCode, channelResult.getChannelCode())
                        .set(PayOrder::getMerchantId, channelResult.getMerchantId());
                this.update(metadata);
            }
        }
        return channelResult.toPrepareResult(payOrder.getPayPlatform());
    }

    private void finishMergedLaunch(PayOrder order, String marker) {
        paymentTransaction(() -> this.update(new LambdaUpdateWrapper<PayOrder>()
                .eq(PayOrder::getId, order.getId()).eq(PayOrder::getRequestRaw, "MERGED_LAUNCH_IN_FLIGHT")
                .set(PayOrder::getRequestRaw, marker)));
    }

    /**
     * 通道已拒绝的回包不能当成「支付正在拉起」。扫码富字段错误会把商户单号写进三方单号。
     */
    static boolean channelRejected(String payBody) {
        return StrUtil.isNotBlank(payBody) && payBody.contains("\"respCode\":\"PAY");
    }

    @Override
    public PayStatusEnum syncPayStatus(String outTradeNo) {
        PayOrder payOrder = queryByOutTradeNo(outTradeNo);
        if (ObjectUtil.isEmpty(payOrder)) {
            throw new CommonException("支付订单不存在");
        }
        if (PayStatusEnum.PAID.equals(mapToApiStatus(payOrder))) {
            return PayStatusEnum.PAID;
        }
        payChannelRegistry.getRequired(payOrder.getPayPlatform()).sync(payOrder);
        return mapToApiStatus(queryByOutTradeNo(outTradeNo));
    }

    /**
     * 按业务单号关单：已付不可关；只有从未向通道下过单才仅改库。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void closeByOutTradeNo(String outTradeNo) {
        PayOrder payOrder = queryByOutTradeNo(outTradeNo);
        if (ObjectUtil.isEmpty(payOrder)) {
            throw new CommonException("支付订单不存在");
        }
        if (PayStatusEnum.PAID.equals(mapToApiStatus(payOrder))) {
            throw new CommonException("已支付订单不可关闭");
        }
        if (PayStatusEnum.CLOSED.equals(mapToApiStatus(payOrder))) {
            return;
        }
        if (neverLaunchedToChannel(payOrder)) {
            if (tryMarkClosed(payOrder)) {
                releaseQuota(payOrder);
            }
            if (!merged(payOrder) || PayStatusEnum.CLOSED.equals(mapToApiStatus(queryByOutTradeNo(outTradeNo)))) return;
            // The launch CAS won after our first read. Re-read before deciding how to close.
            payOrder = queryByOutTradeNo(outTradeNo);
        }
        if (merged(payOrder) && "MERGED_LAUNCH_IN_FLIGHT".equals(payOrder.getRequestRaw()))
            throw new CommonException("支付请求仍在处理中，尚不能确认关闭");
        closeChannelThenMarkClosed(payOrder);
    }

    /**
     * 只认「从没向通道发过下单请求」，不能只看三方单号。
     * 微信 JSAPI 下单不回三方单号，按单号判断会跳过通道关单，
     * 通道侧那笔单继续有效，用户过了关单时刻照样付得掉。
     */
    private static boolean neverLaunchedToChannel(PayOrder payOrder) {
        return PayOrderPayStatusEnum.NO_TRADE.getValue().equals(payOrder.getPayStatus())
                && StrUtil.isBlank(payOrder.getThirdTradeNo())
                && StrUtil.isBlank(payOrder.getRequestRaw())
                && StrUtil.isBlank(payOrder.getPayBody());
    }

    /**
     * 渠道回调入账：验签、时钟窗口、反重放、商户渠道一致性都过了才改已付。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean applyPayNotify(PayChannelNotifyResult result) {
        if (result == null) {
            return false;
        }
        // 渠道 handler 必须先验签，未通过一律当失败让对方重试
        if (!result.isVerified()) {
            log.warn("支付回调验签未通过 outTradeNo={} msg={}", result.getOutTradeNo(), result.getVerifyMessage());
            return false;
        }
        if (StrUtil.isBlank(result.getOutTradeNo())) {
            log.warn("支付回调缺少商户单号");
            return false;
        }
        // 外部回调缺时间戳会被 skew 拒绝；内部 SYNC_PAID 由 Support 补当前秒
        Long notifyTimestamp = PayInternalNotifySupport.resolveApplyTimestamp(result);
        if (!PayNotifySecurityUtils.timestampWithinSkew(notifyTimestamp)) {
            log.warn("支付回调时间戳超出允许窗口 outTradeNo={} ts={}", result.getOutTradeNo(), notifyTimestamp);
            return false;
        }

        String eventId = StrUtil.blankToDefault(result.getNotifyEventId(),
                result.getOutTradeNo() + ":" + StrUtil.blankToDefault(result.getTradeNo(), result.getThirdTradeNo()));
        String replayKey = PayNotifySecurityUtils.buildReplayKey(
                StrUtil.blankToDefault(result.getPayPlatform(), result.getChannelCode()), eventId);
        if (commonCacheOperator.get(replayKey) != null) {
            // 已处理过的同一事件：幂等成功应答，避免渠道无限重试
            log.info("支付回调反重放命中，幂等返回 outTradeNo={} eventId={}", result.getOutTradeNo(), eventId);
            return true;
        }

        PayOrder payOrder = queryByOutTradeNo(result.getOutTradeNo());
        if (ObjectUtil.isEmpty(payOrder)) {
            log.warn("支付回调订单不存在 outTradeNo={}", result.getOutTradeNo());
            return false;
        }
        if (PayStatusEnum.PAID.equals(mapToApiStatus(payOrder))) {
            putReplayKeyAfterCommit(replayKey);
            return true;
        }

        // 商户 / 渠道 / 平台一致性
        if (StrUtil.isNotBlank(result.getMerchantId()) && StrUtil.isNotBlank(payOrder.getMerchantId())
                && !StrUtil.equals(result.getMerchantId(), payOrder.getMerchantId())) {
            log.error("支付回调商户号不一致 outTradeNo={} local={} notify={}",
                    result.getOutTradeNo(), payOrder.getMerchantId(), result.getMerchantId());
            return false;
        }
        if (StrUtil.isNotBlank(result.getChannelCode()) && StrUtil.isNotBlank(payOrder.getChannelCode())
                && !StrUtil.equalsIgnoreCase(result.getChannelCode(), payOrder.getChannelCode())) {
            log.error("支付回调渠道不一致 outTradeNo={} local={} notify={}",
                    result.getOutTradeNo(), payOrder.getChannelCode(), result.getChannelCode());
            return false;
        }
        if (StrUtil.isNotBlank(result.getPayPlatform()) && StrUtil.isNotBlank(payOrder.getPayPlatform())
                && !StrUtil.equalsIgnoreCase(result.getPayPlatform(), payOrder.getPayPlatform())) {
            log.error("支付回调平台不一致 outTradeNo={} local={} notify={}",
                    result.getOutTradeNo(), payOrder.getPayPlatform(), result.getPayPlatform());
            return false;
        }

        if (result.isSuccess()) {
            if (!PayNotifySecurityUtils.amountEquals(payOrder.getOrderAmount(), result.getPayAmount())) {
                log.error("支付回调金额不一致 outTradeNo={} orderAmount={} payAmount={}",
                        result.getOutTradeNo(), payOrder.getOrderAmount(), result.getPayAmount());
                return false;
            }
            String payStatus = StrUtil.blankToDefault(result.getPayStatus(), "SUCCESS");
            Date payTime = ObjectUtil.defaultIfNull(result.getPayTime(), new Date());
            // CAS：只从未终态翻到已付；已关单/失败（额度已释放）不可逆转
            LambdaUpdateWrapper<PayOrder> cas = new LambdaUpdateWrapper<PayOrder>()
                    .eq(PayOrder::getId, payOrder.getId())
                    .and(w -> w.isNull(PayOrder::getPayStatus)
                            .or()
                            .notIn(PayOrder::getPayStatus, QUOTA_TERMINAL_PAY_STATUSES))
                    .set(PayOrder::getPayStatus, payStatus)
                    .set(PayOrder::getPayAmount, result.getPayAmount())
                    .set(PayOrder::getPayTime, payTime)
                    .set(PayOrder::getNotifyRaw, result.getRawBody());
            if (StrUtil.isNotBlank(result.getTradeNo())) {
                cas.set(PayOrder::getTradeNo, result.getTradeNo());
            }
            if (StrUtil.isNotBlank(result.getThirdTradeNo())) {
                cas.set(PayOrder::getThirdTradeNo, result.getThirdTradeNo());
            }
            if (StrUtil.isNotBlank(result.getPayUserId())) {
                cas.set(PayOrder::getPayUserId, result.getPayUserId());
            }
            boolean updated = this.update(cas);
            if (!updated) {
                PayOrder latest = queryByOutTradeNo(result.getOutTradeNo());
                if (latest != null && PayStatusEnum.PAID.equals(mapToApiStatus(latest))) {
                    putReplayKeyAfterCommit(replayKey);
                    return true;
                }
                if (latest != null && PayStatusEnum.CLOSED.equals(mapToApiStatus(latest))) {
                    log.warn("支付成功回调命中已关单终态，不入账不确认额度，留痕后原路退回 outTradeNo={} payStatus={} tradeNo={}",
                            result.getOutTradeNo(), latest.getPayStatus(), result.getTradeNo());
                    recordClosedOrderPayment(latest, result, payTime);
                    putReplayKeyAfterCommit(replayKey);
                    applicationEventPublisher.publishEvent(new PayClosedOrderPaidEvent(this, latest.getOutTradeNo(),
                            StrUtil.blankToDefault(result.getTradeNo(), latest.getTradeNo()),
                            result.getPayAmount(), latest.getPayPlatform(), payTime));
                    return true;
                }
                log.warn("支付回调 CAS 未更新且仍非已支付 outTradeNo={}", result.getOutTradeNo());
                return false;
            }
            confirmQuota(payOrder);
            savePaySnapshot(payOrder, result.getRawBody());
            putReplayKeyAfterCommit(replayKey);
            applicationEventPublisher.publishEvent(new PaySuccessEvent(this, payOrder.getOutTradeNo(),
                    StrUtil.blankToDefault(result.getTradeNo(), payOrder.getTradeNo()),
                    result.getPayAmount(), payOrder.getPayPlatform(), payTime,
                    PayInternalNotifySupport.isInternalSync(result)));
            return true;
        }

        // 非成功回调：待支付/支付中仅应答渠道，不终态 CAS、不释放预占、不写反重放 key
        String notifyPayStatus = StrUtil.blankToDefault(result.getPayStatus(), "PAYERROR");
        if (PayOrderPayStatusEnum.isPendingPayStatus(notifyPayStatus)
                && StrUtil.isNotBlank(result.getPayStatus())) {
            return true;
        }

        // 终态失败：仅从未终态翻到失败；CAS 成功才释放预占，避免重复失败通知误释放
        boolean alreadyClosed = PayStatusEnum.CLOSED.equals(mapToApiStatus(payOrder));
        LambdaUpdateWrapper<PayOrder> failCas = new LambdaUpdateWrapper<PayOrder>()
                .eq(PayOrder::getId, payOrder.getId())
                .and(w -> w.isNull(PayOrder::getPayStatus)
                        .or()
                        .notIn(PayOrder::getPayStatus, QUOTA_TERMINAL_PAY_STATUSES))
                .set(PayOrder::getPayStatus, notifyPayStatus)
                .set(PayOrder::getNotifyRaw, result.getRawBody());
        boolean failUpdated = this.update(failCas);
        if (failUpdated && !alreadyClosed) {
            releaseQuota(payOrder);
        }
        putReplayKeyAfterCommit(replayKey);
        return true;
    }

    /**
     * 退款回调：验签通过且渠道成功才把 hasRefund 打上，业务退款入账另走事件。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean applyRefundNotify(PayChannelNotifyResult result) {
        if (result == null || !result.isVerified() || StrUtil.isBlank(result.getOutTradeNo())) {
            return false;
        }
        PayOrder payOrder = queryByOutTradeNo(result.getOutTradeNo());
        if (ObjectUtil.isEmpty(payOrder)) {
            return false;
        }
        PayOrderRefund pendingRefund = StrUtil.isNotBlank(result.getRefundNo())
                ? payOrderRefundService.findByRefundNo(result.getRefundNo())
                : payOrderRefundService.findLatestPendingByOutTradeNo(result.getOutTradeNo());
        if (ObjectUtil.isEmpty(pendingRefund)) {
            log.error("退款回调未找到待处理申请 outTradeNo={} refundNo={} tradeNo={}",
                    result.getOutTradeNo(), result.getRefundNo(), result.getTradeNo());
        } else {
            String refundStatus = result.isSuccess()
                    ? PayOrderRefundStatusEnum.REFUND_SUCCESS.getValue()
                    : PayOrderRefundStatusEnum.REFUND_FAIL.getValue();
            payOrderRefundService.updateRefundNotify(pendingRefund.getRefundNo(), result.getRawBody(),
                    refundStatus, new Date());
        }
        if (result.isSuccess()) {
            payOrder.setHasRefund(PayYesNoEnum.Y.getValue());
            this.updateById(payOrder);
        }
        return true;
    }

    /** 下单后预占通道+商户日额度；任一层失败则回滚已预占并拒绝下单。 */
    private void reserveQuota(PayOrder payOrder) {
        QuotaTargets targets = quotaTargets(payOrder);
        if (targets == null) {
            return;
        }
        boolean ruleReserved = false;
        if (targets.ruleId != null) {
            if (!payQuotaDayService.tryReserve(targets.tenantId, PayQuotaDayService.RULE,
                    targets.ruleId, targets.ruleQuota, targets.amount)) {
                throw new CommonException("当前支付通道暂不可用");
            }
            ruleReserved = true;
        }
        if (targets.merchantId != null
                && !payQuotaDayService.tryReserve(targets.tenantId, PayQuotaDayService.MERCHANT,
                targets.merchantId, targets.merchantQuota, targets.amount)) {
            if (ruleReserved) {
                payQuotaDayService.release(targets.tenantId, PayQuotaDayService.RULE,
                        targets.ruleId, targets.amount);
            }
            throw new CommonException("当前支付通道暂不可用");
        }
    }

    /** 支付成功：预占转确认。 */
    private void confirmQuota(PayOrder payOrder) {
        QuotaTargets targets = quotaTargets(payOrder);
        if (targets == null) {
            return;
        }
        LocalDate statDate = quotaStatDate(payOrder);
        if (targets.ruleId != null) {
            payQuotaDayService.confirm(targets.tenantId, PayQuotaDayService.RULE, targets.ruleId,
                    targets.amount, statDate);
        }
        if (targets.merchantId != null) {
            payQuotaDayService.confirm(targets.tenantId, PayQuotaDayService.MERCHANT, targets.merchantId,
                    targets.amount, statDate);
        }
    }

    /** 关单或支付失败：释放预占。退款不得调用。 */
    private void releaseQuota(PayOrder payOrder) {
        QuotaTargets targets = quotaTargets(payOrder);
        if (targets == null) {
            return;
        }
        LocalDate statDate = quotaStatDate(payOrder);
        if (targets.ruleId != null) {
            payQuotaDayService.release(targets.tenantId, PayQuotaDayService.RULE, targets.ruleId,
                    targets.amount, statDate);
        }
        if (targets.merchantId != null) {
            payQuotaDayService.release(targets.tenantId, PayQuotaDayService.MERCHANT, targets.merchantId,
                    targets.amount, statDate);
        }
    }

    private boolean isPaidOrClosed(PayOrder payOrder) {
        PayStatusEnum status = mapToApiStatus(payOrder);
        return PayStatusEnum.PAID.equals(status) || PayStatusEnum.CLOSED.equals(status);
    }

    private void closeChannelThenMarkClosed(PayOrder payOrder) {
        try {
            payChannelRegistry.getRequired(payOrder.getPayPlatform()).close(payOrder);
        } catch (RuntimeException ex) {
            if (merged(payOrder)) throw new CommonException("渠道尚未确认关闭，请查询支付结果后重试");
            // 通道关单失败不能挡住业务关单。此时通道侧可能还收得到钱，
            // 由 applyPayNotify 的已关单分支原路退回兜底。
            log.warn("通道关单失败，仅关闭本地支付单 outTradeNo={} msg={}", payOrder.getOutTradeNo(), ex.getMessage());
        }
        if (tryMarkClosed(payOrder)) {
            releaseQuota(payOrder);
        }
    }

    /**
     * 关单后到账的留痕：写下通道单号、到账金额、到账时间和回调原文，但不动 pay_status。
     * 状态留在关单终态，这笔钱就不会被当成已支付入账；单号留下来，管理端和对账才查得到。
     */
    private void recordClosedOrderPayment(PayOrder payOrder, PayChannelNotifyResult result, Date payTime) {
        LambdaUpdateWrapper<PayOrder> mark = new LambdaUpdateWrapper<PayOrder>()
                .eq(PayOrder::getId, payOrder.getId())
                .set(PayOrder::getPayTime, payTime)
                .set(PayOrder::getNotifyRaw, result.getRawBody());
        if (StrUtil.isNotBlank(result.getPayAmount())) {
            mark.set(PayOrder::getPayAmount, result.getPayAmount());
        }
        if (StrUtil.isNotBlank(result.getTradeNo())) {
            mark.set(PayOrder::getTradeNo, result.getTradeNo());
        }
        if (StrUtil.isNotBlank(result.getThirdTradeNo())) {
            mark.set(PayOrder::getThirdTradeNo, result.getThirdTradeNo());
        }
        if (StrUtil.isNotBlank(result.getPayUserId())) {
            mark.set(PayOrder::getPayUserId, result.getPayUserId());
        }
        this.update(mark);
    }

    private boolean tryMarkClosed(PayOrder payOrder) {
        LambdaUpdateWrapper<PayOrder> closeCas = new LambdaUpdateWrapper<PayOrder>()
                .eq(PayOrder::getId, payOrder.getId())
                .and(w -> w.isNull(PayOrder::getPayStatus)
                        .or()
                        .notIn(PayOrder::getPayStatus, QUOTA_TERMINAL_PAY_STATUSES))
                .set(PayOrder::getPayStatus, PayOrderPayStatusEnum.TRADE_CLOSED.getValue());
        if (merged(payOrder) && neverLaunchedToChannel(payOrder)) closeCas
                .and(w -> w.isNull(PayOrder::getRequestRaw).or().eq(PayOrder::getRequestRaw, ""));
        return this.update(closeCas);
    }

    /** 生产环境在 Spring 事务 afterCommit 后写 replay key，避免 DB 回滚后误判重放。单测无 TX 时同步写入。 */
    private void putReplayKeyAfterCommit(String replayKey) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    commonCacheOperator.put(replayKey, "1", NOTIFY_REPLAY_TTL_SECONDS);
                }
            });
        } else {
            commonCacheOperator.put(replayKey, "1", NOTIFY_REPLAY_TTL_SECONDS);
        }
    }

    private LocalDate quotaStatDate(PayOrder payOrder) {
        Date createTime = payOrder.getCreateTime();
        if (createTime == null) {
            return LocalDate.now(SHANGHAI_ZONE);
        }
        return createTime.toInstant().atZone(SHANGHAI_ZONE).toLocalDate();
    }

    private QuotaTargets quotaTargets(PayOrder payOrder) {
        if (payQuotaDayService == null || payOrder == null) {
            return null;
        }
        BigDecimal amount = parseQuotaAmount(payOrder.getOrderAmount());
        if (amount == null) {
            return null;
        }
        QuotaTargets targets = new QuotaTargets();
        targets.tenantId = StrUtil.blankToDefault(payOrder.getTenantId(), "-1");
        targets.amount = amount;
        if (payOrder.getRouteRuleId() != null) {
            targets.ruleId = payOrder.getRouteRuleId();
            if (payRouteRuleMapper != null) {
                PayRouteRule rule = payRouteRuleMapper.selectById(payOrder.getRouteRuleId());
                targets.ruleQuota = rule == null ? null : rule.getDailyQuota();
            }
        }
        if (payOrder.getPayMerchantId() != null) {
            targets.merchantId = payOrder.getPayMerchantId();
            if (payMerchantMapper != null) {
                PayMerchant merchant = payMerchantMapper.selectById(payOrder.getPayMerchantId());
                targets.merchantQuota = merchant == null ? null : merchant.getDailyQuota();
            }
        }
        if (targets.ruleId == null && targets.merchantId == null) {
            return null;
        }
        return targets;
    }

    private static BigDecimal parseQuotaAmount(String orderAmount) {
        if (StrUtil.isBlank(orderAmount)) {
            return null;
        }
        try {
            return new BigDecimal(orderAmount);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static final class QuotaTargets {
        private String tenantId;
        private Long ruleId;
        private Long merchantId;
        private BigDecimal ruleQuota;
        private BigDecimal merchantQuota;
        private BigDecimal amount;
    }
}
