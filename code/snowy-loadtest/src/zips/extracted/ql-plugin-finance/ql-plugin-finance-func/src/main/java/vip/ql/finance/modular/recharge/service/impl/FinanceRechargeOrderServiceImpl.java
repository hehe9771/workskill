/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recharge.service.impl;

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
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.util.CommonCryptogramUtil;
import vip.ql.common.util.CommonDownloadUtil;
import vip.ql.common.util.CommonResponseUtil;
import vip.ql.dev.api.DevDictApi;
import vip.ql.finance.core.FinanceNoGenerator;
import vip.ql.finance.core.FinanceSerialIdUtil;
import vip.ql.finance.modular.recharge.entity.FinanceRechargeOrder;
import vip.ql.finance.modular.recharge.enums.FinancePayStatusEnum;
import vip.ql.finance.modular.recharge.enums.FinanceRechargeAssetTypeEnum;
import vip.ql.finance.modular.recharge.enums.FinanceRechargeDirectionEnum;
import vip.ql.finance.modular.recharge.mapper.FinanceRechargeOrderMapper;
import vip.ql.finance.modular.recharge.param.FinanceRechargeAdminCreateParam;
import vip.ql.finance.modular.recharge.param.FinanceRechargeClientCreateParam;
import vip.ql.finance.modular.recharge.param.FinanceRechargeOrderExportRow;
import vip.ql.finance.modular.recharge.param.FinanceRechargeOrderIdParam;
import vip.ql.finance.modular.recharge.param.FinanceRechargeOrderPageParam;
import vip.ql.finance.modular.recharge.result.FinanceRechargeClientResult;
import vip.ql.finance.modular.recharge.service.FinanceRechargeOrderService;
import vip.ql.legacy.sync.fund.LegacyFundPayloads;
import vip.ql.legacy.sync.fund.persist.LegacyFundExitHook;
import vip.ql.pay.api.PayApi;
import vip.ql.pay.api.enums.PayStatusEnum;
import vip.ql.pay.api.pojo.PayOrderInfo;
import vip.ql.member.api.MemberWalletApi;
import vip.ql.member.api.param.MemberWalletChangeParam;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.api.result.MemberProfileSnapshot;
import vip.ql.member.api.result.MemberWalletSnapshot;
import vip.ql.member.modular.balance.entity.MemberBalanceLog;
import vip.ql.member.modular.balance.mapper.MemberBalanceLogMapper;
import vip.ql.member.modular.rechargefund.entity.MemberRechargeFundLog;
import vip.ql.member.modular.rechargefund.enums.MemberRechargeFundSceneEnum;
import vip.ql.member.modular.rechargefund.mapper.MemberRechargeFundLogMapper;
import vip.ql.member.api.MemberRefundFundQueryApi;
import vip.ql.member.api.MemberSubsidyQueryApi;
import vip.ql.member.modular.refundfund.entity.MemberRefundFundLog;
import vip.ql.member.modular.subsidy.entity.MemberSubsidyLog;
import vip.ql.member.modular.voucher.entity.MemberVoucherLog;
import vip.ql.member.modular.voucher.mapper.MemberVoucherLogMapper;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.enums.MemberBalanceSceneEnum;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 财务充值订单服务实现
 *
 * @author lyq
 */
@Slf4j
@Service
public class FinanceRechargeOrderServiceImpl extends ServiceImpl<FinanceRechargeOrderMapper, FinanceRechargeOrder>
        implements FinanceRechargeOrderService {

    @Resource
    private MemberWalletApi memberWalletApi;

    @Resource
    private PayApi payApi;

    @org.springframework.beans.factory.annotation.Value("${ql.finance.admin-credit-max:100000}")
    private BigDecimal adminCreditMax;

    @Resource
    private MemberUserExtMapper memberUserExtMapper;

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private DevDictApi devDictApi;

    @Resource
    private MemberProfileApi memberProfileApi;

    @Resource
    private ObjectProvider<LegacyFundExitHook> legacyFundExit;

    @Resource
    private MemberBalanceLogMapper memberBalanceLogMapper;

    @Resource
    private MemberRechargeFundLogMapper memberRechargeFundLogMapper;

    @Resource
    private MemberVoucherLogMapper memberVoucherLogMapper;

    @Resource
    private MemberRefundFundQueryApi memberRefundFundQueryApi;

    @Resource
    private MemberSubsidyQueryApi memberSubsidyQueryApi;

    private static final int MERGED_HEAD_CAP = 5000;

    private static final Pattern BALANCE_LOG_TABLE = Pattern.compile("^member_balance_log(_\\d{6})?$");
    private static final DateTimeFormatter BALANCE_LOG_MONTH = DateTimeFormatter.ofPattern("yyyyMM");

    @Override
    public Page<FinanceRechargeOrder> page(FinanceRechargeOrderPageParam pageParam) {
        return queryPage(pageParam, null, true);
    }

    @Override
    public Page<FinanceRechargeClientResult> clientPage(Long userId, FinanceRechargeOrderPageParam pageParam) {
        Page<FinanceRechargeOrder> source = queryPage(pageParam, userId, false);
        Page<FinanceRechargeClientResult> result = new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        result.setRecords(source.getRecords().stream().map(FinanceRechargeClientResult::from).toList());
        return result;
    }

    @Override
    public FinanceRechargeOrder detail(FinanceRechargeOrderIdParam idParam) {
        FinanceRechargeOrder entity = this.queryEntity(idParam.getId());
        fillUserInfo(List.of(entity));
        fillLedger(List.of(entity));
        return entity;
    }

    /**
     * C 端创建待支付充值单，到账走 markPaid。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public FinanceRechargeClientResult clientCreate(Long userId, FinanceRechargeClientCreateParam createParam) {
        if (memberUserExtMapper.selectById(userId) == null) {
            throw new CommonException("用户不存在");
        }
        String orderNo = FinanceNoGenerator.rechargeNo();
        FinanceRechargeOrder order = new FinanceRechargeOrder();
        order.setId(FinanceSerialIdUtil.nextSerialId(this));
        order.setUserId(userId);
        order.setAmount(createParam.getAmount());
        order.setPayStatus(FinancePayStatusEnum.UNPAID.getValue());
        order.setOrderNo(orderNo);
        order.setPayTradeNo(orderNo);
        order.setAssetType(FinanceRechargeAssetTypeEnum.RECHARGE_CREDIT.getValue());
        this.save(order);
        return FinanceRechargeClientResult.from(order);
    }

    /**
     * 后台调账：余额增减落充值单，积分、复购券、补贴券、退款金直接改会员资产并写各自流水。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public FinanceRechargeOrder adminCreate(FinanceRechargeAdminCreateParam createParam) {
        Long userId = memberProfileApi.resolveToInternalIdLong(createParam.getUserId() == null ? null : String.valueOf(createParam.getUserId()));
        if (userId == null) {
            throw new CommonException("用户不存在，id值为：{}", createParam.getUserId());
        }
        createParam.setUserId(userId);
        MemberProfileSnapshot snapshot = memberProfileApi.getSnapshot(userId);
        if (snapshot == null || snapshot.getUserId() == null) {
            throw new CommonException("用户不存在，id值为：{}", userId);
        }
        BigDecimal amount = createParam.getAmount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("充值金额必须大于0");
        }
        BigDecimal creditMax = adminCreditMax == null ? new BigDecimal("100000") : adminCreditMax;
        if (amount.compareTo(creditMax) > 0) {
            throw new CommonException("单笔调账不能超过{}", creditMax.toPlainString());
        }
        boolean assetTypePassed = StrUtil.isNotBlank(createParam.getAssetType());
        boolean directionPassed = StrUtil.isNotBlank(createParam.getDirection());
        FinanceRechargeAssetTypeEnum assetType = parseAssetType(createParam.getAssetType());
        FinanceRechargeDirectionEnum direction = parseDirection(createParam.getDirection());
        if (assetType == FinanceRechargeAssetTypeEnum.POINTS && amount.stripTrailingZeros().scale() > 0) {
            throw new CommonException("积分必须为整数");
        }
        if (direction == FinanceRechargeDirectionEnum.INCREASE && (assetTypePassed || directionPassed)
                && StrUtil.isBlank(createParam.getPayMethod())) {
            throw new CommonException("支付方式不能为空");
        }
        if (direction == FinanceRechargeDirectionEnum.DECREASE && StrUtil.isNotBlank(createParam.getPayMethod())) {
            throw new CommonException("减少时不能填写支付方式");
        }
        if (direction == FinanceRechargeDirectionEnum.INCREASE && StrUtil.isNotBlank(createParam.getPayMethod())) {
            assertPayMethodEnabled(createParam.getPayMethod());
        }
        String payMethod = direction == FinanceRechargeDirectionEnum.INCREASE ? createParam.getPayMethod() : null;
        MemberWalletSnapshot wallet = memberWalletApi.getSnapshot(userId);
        String bizKey = "admin:" + userId + ":" + assetType.getValue() + ":" + amount.toPlainString() + ":" + System.currentTimeMillis();
        if (assetType == FinanceRechargeAssetTypeEnum.RECHARGE_CREDIT) {
            if (direction == FinanceRechargeDirectionEnum.DECREASE) {
                FinanceRechargeOrder saved = saveRechargeCreditDecrease(createParam.getUserId(), amount, createParam.getRemark());
                enqueueAdminAdjust(userId, "CZJ", direction, amount, payMethod, balanceOf(wallet, "CZJ"),
                        saved == null ? bizKey : String.valueOf(saved.getId()), createParam.getRemark());
                return saved;
            }
            FinanceRechargeOrder saved = saveRechargeCreditIncrease(createParam.getUserId(), amount, payMethod, createParam.getRemark());
            enqueueAdminAdjust(userId, "CZJ", direction, amount, payMethod, balanceOf(wallet, "CZJ"),
                    saved == null ? bizKey : String.valueOf(saved.getId()), createParam.getRemark());
            return saved;
        }
        if (assetType == FinanceRechargeAssetTypeEnum.POINTS) {
            adjustNonBalance(createParam.getUserId(), assetType, direction, amount, createParam.getRemark(), payMethod);
            pauseLegacy(userId, assetType.getValue(), bizKey);
            return null;
        }
        if (assetType == FinanceRechargeAssetTypeEnum.VOUCHER) {
            FinanceRechargeOrder saved = saveVoucherAdjust(createParam.getUserId(), direction, amount, payMethod, createParam.getRemark());
            enqueueAdminAdjust(userId, "VOUCHER", direction, amount, payMethod, balanceOf(wallet, "DKQ"),
                    saved == null ? bizKey : String.valueOf(saved.getId()), createParam.getRemark());
            return saved;
        }
        if (assetType != FinanceRechargeAssetTypeEnum.BALANCE) {
            adjustNonBalance(createParam.getUserId(), assetType, direction, amount, createParam.getRemark(), payMethod);
            enqueueAdminAdjust(userId, currencyOf(assetType), direction, amount, payMethod, balanceOf(wallet, currencyOf(assetType)),
                    bizKey, createParam.getRemark());
            return null;
        }
        if (direction == FinanceRechargeDirectionEnum.DECREASE) {
            FinanceRechargeOrder saved = saveBalanceDecrease(createParam.getUserId(), amount, createParam.getRemark());
            enqueueAdminAdjust(userId, "BALANCE", direction, amount, payMethod, balanceOf(wallet, "BALANCE"),
                    saved == null ? bizKey : String.valueOf(saved.getId()), createParam.getRemark());
            return saved;
        }
        FinanceRechargeOrder order = newPaidOrder(createParam.getUserId(), amount);
        order.setPayMethod(payMethod);
        order.setDirection(FinanceRechargeDirectionEnum.INCREASE.getValue());
        this.save(order);
        creditOrderBalance(order, createParam.getRemark());
        enqueueAdminAdjust(userId, "BALANCE", direction, amount, payMethod, balanceOf(wallet, "BALANCE"),
                String.valueOf(order.getId()), createParam.getRemark());
        return order;
    }

    /**
     * 确认到账：UNPAID CAS 成 PAID 后给会员加余额。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void markPaid(FinanceRechargeOrderIdParam idParam) {
        FinanceRechargeOrder order = this.queryEntity(idParam.getId());
        if (FinancePayStatusEnum.PAID.getValue().equals(order.getPayStatus())) {
            return;
        }
        assertMatchesPaidPayOrder(order);
        boolean claimed = this.update(new LambdaUpdateWrapper<FinanceRechargeOrder>()
                .eq(FinanceRechargeOrder::getId, order.getId())
                .eq(FinanceRechargeOrder::getPayStatus, FinancePayStatusEnum.UNPAID.getValue())
                .set(FinanceRechargeOrder::getPayStatus, FinancePayStatusEnum.PAID.getValue()));
        if (!claimed) {
            // 并发下别人先确认到账，幂等返回
            FinanceRechargeOrder current = this.queryEntity(order.getId());
            if (FinancePayStatusEnum.PAID.getValue().equals(current.getPayStatus())) {
                return;
            }
            throw new CommonException("充值单状态已变更，无法确认到账");
        }
        creditPaidAsset(order, "充值到账");
        pauseLegacy(order.getUserId(), "RECHARGE", order.getOrderNo());
    }

    private void assertMatchesPaidPayOrder(FinanceRechargeOrder order) {
        String tradeNo = StrUtil.blankToDefault(order.getPayTradeNo(), order.getOrderNo());
        PayOrderInfo info = StrUtil.isBlank(tradeNo) || payApi == null ? null : payApi.getOrderInfo(tradeNo);
        BigDecimal paidAmount = info == null ? null : parsePayAmount(info);
        if (info == null || !PayStatusEnum.PAID.equals(info.getPayStatus())
                || paidAmount == null || paidAmount.compareTo(ObjectUtil.defaultIfNull(order.getAmount(), BigDecimal.ZERO)) != 0) {
            throw new CommonException("充值未对上支付成功记录");
        }
    }

    private static BigDecimal parsePayAmount(PayOrderInfo info) {
        String raw = StrUtil.blankToDefault(info.getPayAmount(), info.getOrderAmount());
        if (StrUtil.isBlank(raw)) {
            return null;
        }
        try {
            return new BigDecimal(raw.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /**
     * 已支付入账：充值金入充值金，空资产类型和余额仍入会员余额。
     */
    private void creditPaidAsset(FinanceRechargeOrder order, String remark) {
        if (FinanceRechargeAssetTypeEnum.RECHARGE_CREDIT.getValue().equals(order.getAssetType())) {
            creditOrderRechargeCredit(order, remark);
            return;
        }
        creditOrderBalance(order, remark);
    }

    private void creditOrderRechargeCredit(FinanceRechargeOrder order, String remark) {
        BigDecimal amount = ObjectUtil.defaultIfNull(order.getAmount(), BigDecimal.ZERO);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("充值金额必须大于0");
        }
        MemberWalletChangeParam change = walletChange(order.getUserId(), amount,
                MemberRechargeFundSceneEnum.RECHARGE.getValue(), order.getId(), order.getOrderNo(), remark);
        change.setPayMethod(order.getPayMethod());
        memberWalletApi.creditRechargeCredit(change);
    }

    /** 充值金增加落已付充值单，流水按充值单号对上变动后余额。 */
    private FinanceRechargeOrder saveRechargeCreditIncrease(Long userId, BigDecimal amount, String payMethod, String remark) {
        FinanceRechargeOrder order = newPaidOrder(userId, amount);
        order.setPayMethod(payMethod);
        order.setDirection(FinanceRechargeDirectionEnum.INCREASE.getValue());
        order.setAssetType(FinanceRechargeAssetTypeEnum.RECHARGE_CREDIT.getValue());
        this.save(order);
        creditOrderRechargeCredit(order, remark);
        return order;
    }

    /** 充值金减少先扣钱包并写流水，成功后再落已付充值单。不足由钱包抛「充值金不足」。 */
    private FinanceRechargeOrder saveRechargeCreditDecrease(Long userId, BigDecimal amount, String remark) {
        FinanceRechargeOrder order = newPaidOrder(userId, amount);
        order.setDirection(FinanceRechargeDirectionEnum.DECREASE.getValue());
        order.setPayMethod(null);
        order.setAssetType(FinanceRechargeAssetTypeEnum.RECHARGE_CREDIT.getValue());
        MemberWalletChangeParam param = new MemberWalletChangeParam();
        param.setUserId(userId);
        param.setAmount(amount.negate());
        param.setRemark(remark);
        param.setOrderId(order.getId());
        param.setOrderNo(order.getOrderNo());
        memberWalletApi.adminAdjustRechargeCredit(param);
        this.save(order);
        return order;
    }

    /** 复购券增减都落已付充值单，流水带上充值单号，列表才能对上变动后余额。 */
    private FinanceRechargeOrder saveVoucherAdjust(Long userId, FinanceRechargeDirectionEnum direction,
                                                   BigDecimal amount, String payMethod, String remark) {
        FinanceRechargeOrder order = newPaidOrder(userId, amount);
        order.setAssetType(FinanceRechargeAssetTypeEnum.VOUCHER.getValue());
        order.setDirection(direction.getValue());
        order.setPayMethod(direction == FinanceRechargeDirectionEnum.INCREASE ? payMethod : null);
        MemberWalletChangeParam param = new MemberWalletChangeParam();
        param.setUserId(userId);
        param.setAmount(direction == FinanceRechargeDirectionEnum.INCREASE ? amount : amount.negate());
        param.setRemark(remark);
        param.setPayMethod(order.getPayMethod());
        param.setOrderId(order.getId());
        param.setOrderNo(order.getOrderNo());
        memberWalletApi.adminAdjustVoucher(param);
        this.save(order);
        return order;
    }

    /**
     * 充值单余额入账并记录流水
     */
    private void creditOrderBalance(FinanceRechargeOrder order, String remark) {
        BigDecimal amount = ObjectUtil.defaultIfNull(order.getAmount(), BigDecimal.ZERO);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("充值金额必须大于0");
        }
        memberWalletApi.creditBalancePlain(walletChange(order.getUserId(), amount,
                MemberBalanceSceneEnum.RECHARGE.getValue(), order.getId(), order.getOrderNo(), remark));
    }

    /** 后台扣减余额：行锁不够就拒绝，成功也落一笔已支付充值单。 */
    private FinanceRechargeOrder saveBalanceDecrease(Long userId, BigDecimal amount, String remark) {
        FinanceRechargeOrder order = newPaidOrder(userId, amount);
        order.setDirection(FinanceRechargeDirectionEnum.DECREASE.getValue());
        order.setPayMethod(null);
        memberWalletApi.debitBalanceAdjust(walletChange(userId, amount,
                MemberBalanceSceneEnum.ADJUST.getValue(), order.getId(), order.getOrderNo(), remark));
        this.save(order);
        return order;
    }

    private void adjustNonBalance(Long userId, FinanceRechargeAssetTypeEnum assetType,
                                  FinanceRechargeDirectionEnum direction, BigDecimal amount, String remark,
                                  String payMethod) {
        BigDecimal signed = direction == FinanceRechargeDirectionEnum.INCREASE ? amount : amount.negate();
        MemberWalletChangeParam param = new MemberWalletChangeParam();
        param.setUserId(userId);
        param.setRemark(remark);
        param.setPayMethod(payMethod);
        switch (assetType) {
            case POINTS -> {
                param.setPoints(signed.intValueExact());
                memberWalletApi.adminAdjustPoints(param);
            }
            case VOUCHER -> {
                param.setAmount(signed);
                memberWalletApi.adminAdjustVoucher(param);
            }
            case SUBSIDY -> {
                param.setAmount(signed);
                memberWalletApi.adminAdjustSubsidy(param);
            }
            case REFUND_CREDIT -> {
                param.setAmount(signed);
                memberWalletApi.adminAdjustRefundCredit(param);
            }
            default -> throw new CommonException("资产类型无效");
        }
    }

    private FinanceRechargeOrder newPaidOrder(Long userId, BigDecimal amount) {
        String orderNo = FinanceNoGenerator.rechargeNo();
        FinanceRechargeOrder order = new FinanceRechargeOrder();
        order.setId(FinanceSerialIdUtil.nextSerialId(this));
        order.setUserId(userId);
        order.setAmount(amount);
        order.setPayStatus(FinancePayStatusEnum.PAID.getValue());
        order.setOrderNo(orderNo);
        order.setPayTradeNo(orderNo);
        return order;
    }

    private FinanceRechargeAssetTypeEnum parseAssetType(String value) {
        if (StrUtil.isBlank(value)) {
            return FinanceRechargeAssetTypeEnum.BALANCE;
        }
        for (FinanceRechargeAssetTypeEnum item : FinanceRechargeAssetTypeEnum.values()) {
            if (item.getValue().equalsIgnoreCase(value.trim())) {
                return item;
            }
        }
        throw new CommonException("资产类型无效");
    }

    private FinanceRechargeDirectionEnum parseDirection(String value) {
        if (StrUtil.isBlank(value)) {
            return FinanceRechargeDirectionEnum.INCREASE;
        }
        for (FinanceRechargeDirectionEnum item : FinanceRechargeDirectionEnum.values()) {
            if (item.getValue().equalsIgnoreCase(value.trim())) {
                return item;
            }
        }
        throw new CommonException("增减方向无效");
    }

    private void assertPayMethodEnabled(String payMethod) {
        List<JSONObject> dictList = ObjectUtil.defaultIfNull(
                devDictApi.getDictListByParentDictValue("PAY_METHOD"), List.of());
        boolean enabled = dictList.stream()
                .filter(row -> payMethod.equalsIgnoreCase(row.getStr("dictValue")))
                .anyMatch(row -> {
                    JSONObject ext = JSONUtil.parseObj(ObjectUtil.defaultIfBlank(row.getStr("extJson"), "{}"));
                    return ext.getBool("enabled", true);
                });
        if (!enabled) {
            throw new CommonException("支付方式无效");
        }
    }

    @Override
    public FinanceRechargeOrder queryEntity(Serializable id) {
        FinanceRechargeOrder entity = this.getById(id);
        if (ObjectUtil.isEmpty(entity)) {
            throw new CommonException("充值单不存在，id值为：{}", id);
        }
        return entity;
    }

    private Page<FinanceRechargeOrder> queryPage(FinanceRechargeOrderPageParam pageParam, Long fixedUserId,
                                                  boolean includeUserInfo) {
        if (fixedUserId == null && shouldMergeWalletLogs(pageParam)) {
            Page<FinanceRechargeOrder> requestPage = CommonPageRequest.defaultPage();
            long offset = (requestPage.getCurrent() - 1) * requestPage.getSize();
            MergedSlice slice = mergedSlice(pageParam, offset, (int) requestPage.getSize());
            Page<FinanceRechargeOrder> page = new Page<>(requestPage.getCurrent(), requestPage.getSize(), slice.total());
            page.setRecords(slice.records());
            if (includeUserInfo) {
                fillUserInfo(page.getRecords());
                fillLedger(page.getRecords());
            }
            return page;
        }
        QueryWrapper<FinanceRechargeOrder> queryWrapper = buildWrapper(pageParam, fixedUserId);
        Page<FinanceRechargeOrder> page = this.page(CommonPageRequest.defaultPage(), queryWrapper);
        if (includeUserInfo) {
            fillUserInfo(page.getRecords());
            fillLedger(page.getRecords());
        }
        return page;
    }

    @Override
    public void export(FinanceRechargeOrderPageParam pageParam, HttpServletResponse response) throws IOException {
        List<FinanceRechargeOrder> list;
        if (shouldMergeWalletLogs(pageParam)) {
            list = mergedSlice(pageParam, 0, MERGED_HEAD_CAP).records();
        } else {
            QueryWrapper<FinanceRechargeOrder> queryWrapper = buildWrapper(pageParam, null);
            queryWrapper.last("LIMIT " + MERGED_HEAD_CAP);
            list = this.list(queryWrapper);
        }
        if (ObjectUtil.isEmpty(list)) {
            throw new CommonException("没有可导出的数据");
        }
        fillUserInfo(list);
        fillLedger(list);
        List<FinanceRechargeOrderExportRow> rows = list.stream().map(order -> {
            FinanceRechargeOrderExportRow row = new FinanceRechargeOrderExportRow();
            row.setId(order.getId());
            row.setOrderNo(order.getOrderNo());
            row.setPayTradeNo(order.getPayTradeNo());
            row.setCid(order.getCid());
            row.setUserName(order.getUserName());
            row.setAmount(order.getAmount());
            row.setAssetTypeLabel(assetTypeLabel(order.getAssetType()));
            row.setDirectionLabel(directionLabel(order.getDirection()));
            row.setPayMethod(order.getPayMethod());
            row.setPayStatusLabel(FinancePayStatusEnum.PAID.getValue().equals(order.getPayStatus()) ? "已支付" : "未支付");
            row.setBalanceAfter(order.getBalanceAfter());
            row.setRemark(order.getRemark());
            row.setCreateTime(order.getCreateTime());
            return row;
        }).collect(Collectors.toList());

        File tempFile = null;
        try {
            String fileName = "充值记录_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
            tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
            EasyExcel.write(tempFile.getPath(), FinanceRechargeOrderExportRow.class).sheet("充值记录").doWrite(rows);
            CommonDownloadUtil.download(tempFile, response);
        } catch (Exception e) {
            log.error(">>> 充值记录导出失败：", e);
            CommonResponseUtil.renderError(response, "充值记录导出失败");
        } finally {
            FileUtil.del(tempFile);
        }
    }

    /**
     * 管理端充值记录把退款金、补贴券流水并进来。增加、减少都展示。
     * 退款金不含提现确认的零额流水。补贴券只含管理员调整和佣金转入。
     * 未支付筛选只看充值单。C 端我的充值不走这里。
     */
    private boolean shouldMergeWalletLogs(FinanceRechargeOrderPageParam pageParam) {
        if (pageParam == null) {
            return false;
        }
        if (StrUtil.isNotBlank(pageParam.getPayStatus())
                && !FinancePayStatusEnum.PAID.getValue().equals(pageParam.getPayStatus())) {
            return false;
        }
        return wantsRefundLogs(pageParam) || wantsSubsidyLogs(pageParam);
    }

    private boolean wantsRefundLogs(FinanceRechargeOrderPageParam pageParam) {
        if (memberRefundFundQueryApi == null) {
            return false;
        }
        if (StrUtil.isBlank(pageParam.getAssetType())) {
            return true;
        }
        return FinanceRechargeAssetTypeEnum.REFUND_CREDIT.getValue()
                .equalsIgnoreCase(pageParam.getAssetType().trim());
    }

    private boolean wantsSubsidyLogs(FinanceRechargeOrderPageParam pageParam) {
        if (memberSubsidyQueryApi == null) {
            return false;
        }
        if (StrUtil.isBlank(pageParam.getAssetType())) {
            return true;
        }
        return FinanceRechargeAssetTypeEnum.SUBSIDY.getValue()
                .equalsIgnoreCase(pageParam.getAssetType().trim());
    }

    private boolean refundLogsOnly(FinanceRechargeOrderPageParam pageParam) {
        return pageParam != null
                && StrUtil.isNotBlank(pageParam.getAssetType())
                && FinanceRechargeAssetTypeEnum.REFUND_CREDIT.getValue()
                .equalsIgnoreCase(pageParam.getAssetType().trim());
    }

    private boolean subsidyLogsOnly(FinanceRechargeOrderPageParam pageParam) {
        return pageParam != null
                && StrUtil.isNotBlank(pageParam.getAssetType())
                && FinanceRechargeAssetTypeEnum.SUBSIDY.getValue()
                .equalsIgnoreCase(pageParam.getAssetType().trim());
    }

    private MergedSlice mergedSlice(FinanceRechargeOrderPageParam pageParam, long offset, int limit) {
        int pageSize = Math.max(limit, 0);
        UserRestriction users = refundUserRestriction(pageParam);
        if (users.unmatched() || offset >= MERGED_HEAD_CAP) {
            long total = users.unmatched() ? 0 : countMerged(pageParam, users);
            return new MergedSlice(List.of(), total);
        }
        int head = (int) Math.min(offset + pageSize, MERGED_HEAD_CAP);
        boolean onlyRefund = refundLogsOnly(pageParam);
        boolean onlySubsidy = subsidyLogsOnly(pageParam);
        boolean includeRecharge = !onlyRefund && !onlySubsidy;
        boolean includeRefund = wantsRefundLogs(pageParam) && !onlySubsidy;
        boolean includeSubsidy = wantsSubsidyLogs(pageParam) && !onlyRefund;
        long rechargeTotal = 0;
        List<FinanceRechargeOrder> rechargeRows = List.of();
        if (includeRecharge) {
            rechargeTotal = this.count(rechargeWrapper(pageParam, false));
            if (rechargeTotal > 0 && head > 0) {
                QueryWrapper<FinanceRechargeOrder> listWrapper = rechargeWrapper(pageParam, false);
                listWrapper.last("LIMIT " + head);
                rechargeRows = this.list(listWrapper);
            }
        }
        String orderNo = StrUtil.trim(pageParam.getOrderNo());
        long refundTotal = 0;
        List<FinanceRechargeOrder> refundRows = List.of();
        if (includeRefund && head > 0) {
            refundTotal = memberRefundFundQueryApi.countForRecharge(users.userIds(), orderNo);
            if (refundTotal > 0) {
                List<MemberRefundFundLog> logs = memberRefundFundQueryApi.listLatestForRecharge(
                        users.userIds(), orderNo, head);
                if (logs != null) {
                    refundRows = logs.stream().map(FinanceRechargeOrderServiceImpl::toRefundRow)
                            .filter(Objects::nonNull).toList();
                }
            }
        }
        long subsidyTotal = 0;
        List<FinanceRechargeOrder> subsidyRows = List.of();
        if (includeSubsidy && head > 0) {
            subsidyTotal = memberSubsidyQueryApi.countForRecharge(users.userIds(), orderNo);
            if (subsidyTotal > 0) {
                List<MemberSubsidyLog> logs = memberSubsidyQueryApi.listLatestForRecharge(
                        users.userIds(), orderNo, head);
                if (logs != null) {
                    subsidyRows = logs.stream().map(FinanceRechargeOrderServiceImpl::toSubsidyRow)
                            .filter(Objects::nonNull).toList();
                }
            }
        }
        List<FinanceRechargeOrder> merged = mergeHeads(mergeHeads(rechargeRows, refundRows, head), subsidyRows, head);
        int from = (int) Math.min(offset, merged.size());
        int to = (int) Math.min(offset + pageSize, merged.size());
        return new MergedSlice(new ArrayList<>(merged.subList(from, to)), rechargeTotal + refundTotal + subsidyTotal);
    }

    private long countMerged(FinanceRechargeOrderPageParam pageParam, UserRestriction users) {
        boolean onlySubsidy = subsidyLogsOnly(pageParam);
        long rechargeTotal = refundLogsOnly(pageParam) || onlySubsidy
                ? 0 : this.count(rechargeWrapper(pageParam, false));
        String orderNo = StrUtil.trim(pageParam.getOrderNo());
        long refundTotal = wantsRefundLogs(pageParam) && !onlySubsidy
                ? memberRefundFundQueryApi.countForRecharge(users.userIds(), orderNo) : 0;
        long subsidyTotal = wantsSubsidyLogs(pageParam) && !refundLogsOnly(pageParam)
                ? memberSubsidyQueryApi.countForRecharge(users.userIds(), orderNo) : 0;
        return rechargeTotal + refundTotal + subsidyTotal;
    }

    /** 合并进退款金流水时，充值单侧排除退款金，避免和流水各算一遍。 */
    private QueryWrapper<FinanceRechargeOrder> rechargeWrapper(FinanceRechargeOrderPageParam pageParam, boolean includeRefundAsset) {
        QueryWrapper<FinanceRechargeOrder> wrapper = buildWrapper(pageParam, null);
        if (!includeRefundAsset) {
            wrapper.and(w -> w.isNull("asset_type").or().ne("asset_type",
                    FinanceRechargeAssetTypeEnum.REFUND_CREDIT.getValue()));
        }
        return wrapper;
    }

    private UserRestriction refundUserRestriction(FinanceRechargeOrderPageParam pageParam) {
        Long userId = pageParam.getUserId() != null
                ? memberProfileApi.resolveForFilterLong(pageParam.getUserId()) : null;
        List<Long> profileIds = profileUserIds(pageParam);
        if (profileIds != null && profileIds.isEmpty()) {
            return UserRestriction.noUsers();
        }
        if (userId != null && profileIds != null && !profileIds.contains(userId)) {
            return UserRestriction.noUsers();
        }
        if (userId != null) {
            return UserRestriction.only(List.of(userId));
        }
        if (profileIds != null) {
            return UserRestriction.only(profileIds);
        }
        return UserRestriction.all();
    }

    static FinanceRechargeOrder toRefundRow(MemberRefundFundLog log) {
        if (log == null || log.getAmount() == null || log.getAmount().compareTo(BigDecimal.ZERO) == 0) {
            return null;
        }
        FinanceRechargeOrder order = new FinanceRechargeOrder();
        order.setId(log.getId());
        order.setTenantId(log.getTenantId());
        order.setUserId(log.getUserId());
        order.setCid(log.getCid());
        order.setCreateTime(log.getCreateTime());
        order.setOrderNo(StrUtil.blankToDefault(log.getOrderNo(), log.getBizId()));
        order.setAmount(log.getAmount().abs());
        order.setDirection(log.getAmount().signum() < 0
                ? FinanceRechargeDirectionEnum.DECREASE.getValue()
                : FinanceRechargeDirectionEnum.INCREASE.getValue());
        order.setAssetType(FinanceRechargeAssetTypeEnum.REFUND_CREDIT.getValue());
        order.setPayMethod(log.getPayMethod());
        order.setPayStatus(FinancePayStatusEnum.PAID.getValue());
        order.setBalanceAfter(log.getAfterRefundCredit());
        order.setRemark(StrUtil.blankToDefault(log.getRemark(), log.getDescription()));
        return order;
    }

    static FinanceRechargeOrder toSubsidyRow(MemberSubsidyLog log) {
        if (log == null || log.getAmount() == null || log.getAmount().compareTo(BigDecimal.ZERO) == 0) {
            return null;
        }
        FinanceRechargeOrder order = new FinanceRechargeOrder();
        order.setId(log.getId());
        order.setTenantId(log.getTenantId());
        order.setUserId(log.getUserId());
        order.setCid(log.getCid());
        order.setCreateTime(log.getCreateTime());
        order.setOrderNo(StrUtil.blankToDefault(log.getOrderNo(), log.getBizId()));
        order.setAmount(log.getAmount().abs());
        order.setDirection(log.getAmount().signum() < 0
                ? FinanceRechargeDirectionEnum.DECREASE.getValue()
                : FinanceRechargeDirectionEnum.INCREASE.getValue());
        order.setAssetType(FinanceRechargeAssetTypeEnum.SUBSIDY.getValue());
        order.setPayMethod(log.getPayMethod());
        order.setPayStatus(FinancePayStatusEnum.PAID.getValue());
        order.setBalanceAfter(log.getAfterSubsidyBalance());
        order.setRemark(StrUtil.blankToDefault(log.getRemark(), log.getDescription()));
        return order;
    }

    static List<FinanceRechargeOrder> mergeHeads(List<FinanceRechargeOrder> left, List<FinanceRechargeOrder> right,
                                                  int limit) {
        List<FinanceRechargeOrder> merged = new ArrayList<>();
        if (left != null) {
            merged.addAll(left);
        }
        if (right != null) {
            merged.addAll(right);
        }
        merged.sort((a, b) -> {
            Date leftTime = a.getCreateTime();
            Date rightTime = b.getCreateTime();
            if (leftTime == null && rightTime == null) {
                return Long.compare(rowId(b), rowId(a));
            }
            if (leftTime == null) {
                return 1;
            }
            if (rightTime == null) {
                return -1;
            }
            int compared = rightTime.compareTo(leftTime);
            if (compared != 0) {
                return compared;
            }
            return Long.compare(rowId(b), rowId(a));
        });
        if (limit >= 0 && merged.size() > limit) {
            return new ArrayList<>(merged.subList(0, limit));
        }
        return merged;
    }

    private static long rowId(FinanceRechargeOrder order) {
        return order.getId() == null ? 0L : order.getId();
    }

    private record MergedSlice(List<FinanceRechargeOrder> records, long total) {
    }

    private record UserRestriction(boolean unmatched, List<Long> userIds) {
        static UserRestriction all() {
            return new UserRestriction(false, null);
        }

        static UserRestriction noUsers() {
            return new UserRestriction(true, List.of());
        }

        static UserRestriction only(List<Long> userIds) {
            return new UserRestriction(false, userIds);
        }
    }

    private QueryWrapper<FinanceRechargeOrder> buildWrapper(FinanceRechargeOrderPageParam pageParam, Long fixedUserId) {
        QueryWrapper<FinanceRechargeOrder> queryWrapper = new QueryWrapper<FinanceRechargeOrder>().checkSqlInjection();
        Long userId = ObjectUtil.isNotEmpty(fixedUserId)
                ? fixedUserId
                : (pageParam.getUserId() != null
                ? memberProfileApi.resolveForFilterLong(pageParam.getUserId())
                : null);
        if (userId != null) {
            queryWrapper.lambda().eq(FinanceRechargeOrder::getUserId, userId);
        }
        if (fixedUserId == null) {
            applyProfileUserFilter(queryWrapper, pageParam);
        }
        if (ObjectUtil.isNotEmpty(fixedUserId)) {
            queryWrapper.and(w -> w.isNull("direction")
                    .or()
                    .eq("direction", FinanceRechargeDirectionEnum.INCREASE.getValue()));
        }
        if (ObjectUtil.isNotEmpty(pageParam.getOrderNo())) {
            queryWrapper.lambda().like(FinanceRechargeOrder::getOrderNo, pageParam.getOrderNo());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getPayStatus())) {
            queryWrapper.lambda().eq(FinanceRechargeOrder::getPayStatus, pageParam.getPayStatus());
        }
        if (StrUtil.isNotBlank(pageParam.getAssetType())) {
            String assetType = pageParam.getAssetType().trim();
            if (FinanceRechargeAssetTypeEnum.BALANCE.getValue().equalsIgnoreCase(assetType)) {
                queryWrapper.and(w -> w.isNull("asset_type").or().eq("asset_type", "").or().eq("asset_type",
                        FinanceRechargeAssetTypeEnum.BALANCE.getValue()));
            } else {
                queryWrapper.lambda().eq(FinanceRechargeOrder::getAssetType, assetType);
            }
        }
        queryWrapper.lambda().orderByDesc(FinanceRechargeOrder::getCreateTime);
        return queryWrapper;
    }

    private String assetTypeLabel(String value) {
        for (FinanceRechargeAssetTypeEnum item : FinanceRechargeAssetTypeEnum.values()) {
            if (item.getValue().equals(value)) {
                return item.getLabel();
            }
        }
        return value;
    }

    private String directionLabel(String value) {
        for (FinanceRechargeDirectionEnum item : FinanceRechargeDirectionEnum.values()) {
            if (item.getValue().equals(value)) {
                return item.getLabel();
            }
        }
        return value;
    }

    /**
     * 昵称和手机号不在充值单上，先反查会员再过滤。手机号是密文，只做精确匹配。
     * C 端分页已固定用户，不吃这两个条件。
     */
    private void applyProfileUserFilter(QueryWrapper<FinanceRechargeOrder> queryWrapper,
                                        FinanceRechargeOrderPageParam pageParam) {
        List<Long> userIds = profileUserIds(pageParam);
        if (userIds == null) {
            return;
        }
        if (userIds.isEmpty()) {
            queryWrapper.lambda().eq(FinanceRechargeOrder::getUserId, -1L);
            return;
        }
        queryWrapper.lambda().in(FinanceRechargeOrder::getUserId, userIds);
    }

    /** 昵称、手机号都没填时返回 null。填了但没人匹配时返回空列表。 */
    private List<Long> profileUserIds(FinanceRechargeOrderPageParam pageParam) {
        boolean hasName = StrUtil.isNotBlank(pageParam.getUserName());
        boolean hasPhone = StrUtil.isNotBlank(pageParam.getPhone());
        if (!hasName && !hasPhone) {
            return null;
        }
        LambdaQueryWrapper<MemberClientUser> userQuery = new LambdaQueryWrapper<MemberClientUser>()
                .select(MemberClientUser::getId)
                .eq(MemberClientUser::getDeleteFlag, "NOT_DELETE");
        if (hasName) {
            String name = pageParam.getUserName().trim();
            userQuery.and(q -> q.like(MemberClientUser::getNickname, name)
                    .or().like(MemberClientUser::getName, name));
        }
        if (hasPhone) {
            String phone = pageParam.getPhone().trim();
            String phoneCipher = CommonCryptogramUtil.doSm4CbcEncrypt(phone);
            userQuery.and(q -> q.eq(MemberClientUser::getPhone, phoneCipher)
                    .or().eq(MemberClientUser::getPhone, phone)
                    .or().eq(MemberClientUser::getAccount, phone));
        }
        return memberClientUserMapper.selectList(userQuery).stream()
                .map(MemberClientUser::getId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    /**
     * 业务应用查不到 C 端用户表，用户编号和昵称走会员档案。档案姓名已按昵称优先。
     */
    private void fillUserInfo(List<FinanceRechargeOrder> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        List<Long> userIds = records.stream()
                .map(FinanceRechargeOrder::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (userIds.isEmpty()) {
            return;
        }
        List<MemberProfileSnapshot> snapshots = memberProfileApi.listSnapshots(userIds);
        if (ObjectUtil.isEmpty(snapshots)) {
            return;
        }
        Map<Long, MemberProfileSnapshot> userMap = snapshots.stream()
                .filter(item -> item != null && item.getUserId() != null)
                .collect(Collectors.toMap(MemberProfileSnapshot::getUserId, item -> item, (a, b) -> a));
        records.forEach(record -> {
            MemberProfileSnapshot user = userMap.get(record.getUserId());
            if (ObjectUtil.isEmpty(user)) {
                return;
            }
            record.setCid(user.getCid());
            record.setUserName(user.getName());
        });
    }

    /**
     * 备注和充值后金额写在资产流水上。余额流水按发生月落到物理月表，充值金仍在总表。
     */
    private void fillLedger(List<FinanceRechargeOrder> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        List<FinanceRechargeOrder> creditOrders = new ArrayList<>();
        List<FinanceRechargeOrder> voucherOrders = new ArrayList<>();
        List<FinanceRechargeOrder> balanceOrders = new ArrayList<>();
        for (FinanceRechargeOrder order : records) {
            if (order.getId() == null) {
                continue;
            }
            // 退款金、补贴券的变动后余额和备注在并入列表时已经从各自流水带上。
            if (FinanceRechargeAssetTypeEnum.REFUND_CREDIT.getValue().equals(order.getAssetType())
                    || FinanceRechargeAssetTypeEnum.SUBSIDY.getValue().equals(order.getAssetType())) {
                continue;
            }
            if (FinanceRechargeAssetTypeEnum.RECHARGE_CREDIT.getValue().equals(order.getAssetType())) {
                creditOrders.add(order);
            } else if (FinanceRechargeAssetTypeEnum.VOUCHER.getValue().equals(order.getAssetType())) {
                voucherOrders.add(order);
            } else {
                balanceOrders.add(order);
            }
        }
        fillCreditLedger(creditOrders);
        fillVoucherLedger(voucherOrders);
        fillBalanceLedger(balanceOrders);
    }

    private void fillVoucherLedger(List<FinanceRechargeOrder> orders) {
        if (orders.isEmpty() || memberVoucherLogMapper == null) {
            return;
        }
        List<Long> orderIds = orders.stream().map(FinanceRechargeOrder::getId).toList();
        List<MemberVoucherLog> logs = memberVoucherLogMapper.selectList(new LambdaQueryWrapper<MemberVoucherLog>()
                .select(MemberVoucherLog::getId, MemberVoucherLog::getOrderId,
                        MemberVoucherLog::getAfterVoucherBalance, MemberVoucherLog::getRemark)
                .in(MemberVoucherLog::getOrderId, orderIds));
        Map<Long, MemberVoucherLog> latest = new HashMap<>();
        if (logs != null) {
            for (MemberVoucherLog logRow : logs) {
                keepLatest(latest, logRow.getOrderId(), logRow.getId(), logRow);
            }
        }
        for (FinanceRechargeOrder order : orders) {
            MemberVoucherLog logRow = latest.get(order.getId());
            if (logRow == null) {
                continue;
            }
            order.setBalanceAfter(logRow.getAfterVoucherBalance());
            order.setRemark(logRow.getRemark());
        }
    }

    private void fillCreditLedger(List<FinanceRechargeOrder> orders) {
        if (orders.isEmpty() || memberRechargeFundLogMapper == null) {
            return;
        }
        List<Long> orderIds = orders.stream().map(FinanceRechargeOrder::getId).toList();
        List<MemberRechargeFundLog> logs = memberRechargeFundLogMapper.selectList(new LambdaQueryWrapper<MemberRechargeFundLog>()
                .select(MemberRechargeFundLog::getId, MemberRechargeFundLog::getOrderId,
                        MemberRechargeFundLog::getAfterRechargeCredit, MemberRechargeFundLog::getRemark)
                .in(MemberRechargeFundLog::getOrderId, orderIds));
        Map<Long, MemberRechargeFundLog> latest = new HashMap<>();
        if (logs != null) {
            for (MemberRechargeFundLog logRow : logs) {
                keepLatest(latest, logRow.getOrderId(), logRow.getId(), logRow);
            }
        }
        for (FinanceRechargeOrder order : orders) {
            MemberRechargeFundLog logRow = latest.get(order.getId());
            if (logRow == null) {
                continue;
            }
            order.setBalanceAfter(logRow.getAfterRechargeCredit());
            order.setRemark(logRow.getRemark());
        }
    }

    private void fillBalanceLedger(List<FinanceRechargeOrder> orders) {
        if (orders.isEmpty() || memberBalanceLogMapper == null) {
            return;
        }
        Map<String, List<Long>> idsByTable = new LinkedHashMap<>();
        for (FinanceRechargeOrder order : orders) {
            idsByTable.computeIfAbsent(balanceLogTable(order.getCreateTime()), key -> new ArrayList<>()).add(order.getId());
        }
        Map<Long, MemberBalanceLog> latest = new HashMap<>();
        for (Map.Entry<String, List<Long>> entry : idsByTable.entrySet()) {
            mergeBalanceLogs(latest, readBalanceLogs(entry.getKey(), entry.getValue()));
        }
        List<Long> missing = orders.stream()
                .map(FinanceRechargeOrder::getId)
                .filter(id -> !latest.containsKey(id))
                .toList();
        if (!missing.isEmpty() && !idsByTable.containsKey("member_balance_log")) {
            mergeBalanceLogs(latest, readBalanceLogs("member_balance_log", missing));
        }
        for (FinanceRechargeOrder order : orders) {
            MemberBalanceLog logRow = latest.get(order.getId());
            if (logRow == null) {
                continue;
            }
            order.setBalanceAfter(logRow.getAfterBalance());
            order.setRemark(logRow.getRemark());
        }
    }

    private List<MemberBalanceLog> readBalanceLogs(String tableName, List<Long> orderIds) {
        if (!BALANCE_LOG_TABLE.matcher(tableName).matches() || ObjectUtil.isEmpty(orderIds)) {
            return List.of();
        }
        try {
            List<MemberBalanceLog> rows = memberBalanceLogMapper.selectByOrderIds(tableName, orderIds);
            return rows == null ? List.of() : rows;
        } catch (RuntimeException ex) {
            if (isMissingTable(ex)) {
                log.debug("余额流水表不存在：{}", tableName);
                return List.of();
            }
            throw ex;
        }
    }

    private static boolean isMissingTable(Throwable error) {
        Throwable current = error;
        while (current != null) {
            String message = current.getMessage();
            if (message != null && (message.contains("doesn't exist") || message.contains("不存在"))) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    private static void mergeBalanceLogs(Map<Long, MemberBalanceLog> latest, List<MemberBalanceLog> rows) {
        for (MemberBalanceLog row : rows) {
            keepLatest(latest, row.getOrderId(), row.getId(), row);
        }
    }

    private static Long ledgerRowId(Object row) {
        if (row instanceof MemberBalanceLog logRow) {
            return logRow.getId();
        }
        if (row instanceof MemberRechargeFundLog logRow) {
            return logRow.getId();
        }
        if (row instanceof MemberVoucherLog logRow) {
            return logRow.getId();
        }
        return null;
    }

    private static <T> void keepLatest(Map<Long, T> latest, Long orderId, Long id, T row) {
        if (orderId == null || row == null) {
            return;
        }
        T current = latest.get(orderId);
        if (current == null) {
            latest.put(orderId, row);
            return;
        }
        Long currentId = ledgerRowId(current);
        if (id != null && (currentId == null || id > currentId)) {
            latest.put(orderId, row);
        }
    }

    private static String balanceLogTable(Date createTime) {
        if (createTime == null) {
            return "member_balance_log";
        }
        String month = BALANCE_LOG_MONTH.format(createTime.toInstant().atZone(ZoneId.systemDefault()));
        return "member_balance_log_" + month;
    }

    private MemberWalletChangeParam walletChange(Long userId, BigDecimal amount, String scene,
                                                 Long orderId, String orderNo, String remark) {
        MemberWalletChangeParam param = new MemberWalletChangeParam();
        param.setUserId(userId);
        param.setAmount(amount);
        param.setScene(scene);
        param.setOrderId(orderId);
        param.setOrderNo(orderNo);
        param.setRemark(remark);
        return param;
    }

    private void enqueueAdminAdjust(Long userId, String currencyCode, FinanceRechargeDirectionEnum direction,
                                    BigDecimal amount, String payMethod, BigDecimal balanceBefore,
                                    String bizKey, String remark) {
        LegacyFundExitHook hook = legacyFundExit == null ? null : legacyFundExit.getIfAvailable();
        if (hook == null) {
            return;
        }
        int operation = direction == FinanceRechargeDirectionEnum.INCREASE ? 1 : 2;
        int operationType = operation == 1 && StrUtil.isNotBlank(payMethod) ? 1 : 2;
        hook.enqueue(LegacyFundPayloads.adjustment(userId, currencyCode, operationType, operation,
                amount, balanceBefore, bizKey, remark));
    }

    private void pauseLegacy(Long userId, String scene, String bizKey) {
        LegacyFundExitHook hook = legacyFundExit == null ? null : legacyFundExit.getIfAvailable();
        if (hook != null) {
            hook.pause(userId, scene, bizKey);
        }
    }

    private static String currencyOf(FinanceRechargeAssetTypeEnum assetType) {
        if (assetType == FinanceRechargeAssetTypeEnum.REFUND_CREDIT) {
            return "TKJ";
        }
        if (assetType == FinanceRechargeAssetTypeEnum.SUBSIDY) {
            return "BTQ";
        }
        if (assetType == FinanceRechargeAssetTypeEnum.RECHARGE_CREDIT) {
            return "CZJ";
        }
        return "BALANCE";
    }

    private static BigDecimal balanceOf(MemberWalletSnapshot wallet, String currencyCode) {
        if (wallet == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal value = switch (currencyCode) {
            case "CZJ" -> wallet.getRechargeCredit();
            case "TKJ" -> wallet.getRefundCredit();
            case "BTQ" -> wallet.getSubsidyBalance();
            case "DKQ" -> wallet.getVoucherBalance();
            default -> wallet.getBalance();
        };
        return value == null ? BigDecimal.ZERO : value;
    }
}
