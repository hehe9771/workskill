/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.ql.finance.modular.currency.result.FinanceTraceItemResult;
import vip.ql.finance.modular.currency.result.FinanceTraceOrderResult;
import vip.ql.finance.modular.currency.result.FinanceTraceUserResult;
import vip.ql.finance.modular.currency.service.FinanceTraceService;
import vip.ql.finance.modular.recharge.entity.FinanceRechargeOrder;
import vip.ql.finance.modular.recharge.service.FinanceRechargeOrderService;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleFlow;
import vip.ql.finance.modular.roleaccount.enums.FinanceRoleFlowSceneEnum;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleFlowService;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.api.MemberWalletApi;
import vip.ql.member.api.param.MemberBalanceLogQueryParam;
import vip.ql.member.api.result.MemberBalanceLogView;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.enums.MemberBalanceSceneEnum;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;
import vip.ql.order.api.OrderApi;
import vip.ql.order.modular.business.entity.ShopOrderAllocDetail;
import vip.ql.order.modular.business.enums.ProductAllocRoleEnum;
import vip.ql.order.modular.manage.entity.ShopOrder;
import vip.ql.order.modular.manage.entity.ShopOrderProduct;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 资金溯源服务实现
 * @author lyq
 */
@Service
public class FinanceTraceServiceImpl implements FinanceTraceService {

    private static final int MAX_ITEMS_PER_SOURCE = 200;

    @Resource
    private MemberClientUserMapper memberClientUserMapper;
    @Resource
    private MemberUserExtMapper memberUserExtMapper;
    @Resource
    private MemberProfileApi memberProfileApi;
    @Resource
    private MemberWalletApi memberWalletApi;
    @Resource
    private FinanceRoleFlowService financeRoleFlowService;
    @Resource
    private FinanceRechargeOrderService financeRechargeOrderService;
    @Resource
    private OrderApi orderApi;

    // ============================ 用户维度 ============================

    @Override
    public FinanceTraceUserResult traceByUser(String keyword) {
        FinanceTraceUserResult result = new FinanceTraceUserResult();
        result.setItems(Collections.emptyList());
        result.setTotalIncome(BigDecimal.ZERO);
        result.setTotalExpense(BigDecimal.ZERO);
        Long userId = resolveUserId(keyword);
        if (userId == null) {
            return result;
        }

        // 用户基本信息
        MemberClientUser user = memberClientUserMapper.selectById(userId);
        MemberUserExt ext = memberUserExtMapper.selectById(userId);
        result.setUserId(userId);
        if (user != null) {
            result.setCid(user.getCid());
            result.setUserName(StrUtil.blankToDefault(user.getName(), user.getNickname()));
            result.setAccount(user.getAccount());
        }
        if (ext != null) {
            result.setBalance(ObjectUtil.defaultIfNull(ext.getBalance(), BigDecimal.ZERO));
            result.setIdentity(StrUtil.blankToDefault(ext.getIdentityTagName(), ext.getIdentityTag()));
        }

        List<FinanceTraceItemResult> items = new ArrayList<>();

        // 充值记录
        List<FinanceRechargeOrder> recharges = financeRechargeOrderService.list(
                new LambdaQueryWrapper<FinanceRechargeOrder>()
                        .eq(FinanceRechargeOrder::getUserId, userId)
                        .orderByDesc(FinanceRechargeOrder::getCreateTime)
                        .last("LIMIT " + MAX_ITEMS_PER_SOURCE));
        for (FinanceRechargeOrder r : recharges) {
            items.add(buildItem("recharge_order", "用户充值", "收入",
                    ObjectUtil.defaultIfNull(r.getAmount(), BigDecimal.ZERO), r.getOrderNo(),
                    "充值入账", null, r.getPayStatus(), r.getCreateTime()));
        }

        // 余额流水
        MemberBalanceLogQueryParam logQuery = new MemberBalanceLogQueryParam();
        logQuery.setUserId(userId);
        logQuery.setLimit(MAX_ITEMS_PER_SOURCE);
        List<MemberBalanceLogView> logs = memberWalletApi.listBalanceLogs(logQuery);
        // 回查关联订单的支付方式与支付金额
        Map<String, ShopOrder> orderById = new HashMap<>();
        Map<String, ShopOrder> orderByNo = new HashMap<>();
        if (CollUtil.isNotEmpty(logs)) {
            List<Long> orderIds = logs.stream()
                    .map(MemberBalanceLogView::getOrderId)
                    .filter(java.util.Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());
            if (CollUtil.isNotEmpty(orderIds)) {
                for (ShopOrder o : orderApi.listByIds(orderIds)) {
                    orderById.put(String.valueOf(o.getId()), o);
                }
            }
            for (MemberBalanceLogView log : logs) {
                if (log.getOrderId() == null && StrUtil.isNotBlank(log.getOrderNo())) {
                    ShopOrder o = orderApi.getByOrderNo(log.getOrderNo());
                    if (o != null) {
                        orderByNo.put(log.getOrderNo(), o);
                    }
                }
            }
        }
        for (MemberBalanceLogView log : logs) {
            if (MemberBalanceSceneEnum.WITHDRAW_CONFIRM.getValue().equals(log.getScene())) {
                continue;
            }
            BigDecimal amount = ObjectUtil.defaultIfNull(log.getAmount(), BigDecimal.ZERO);
            String direction = amount.compareTo(BigDecimal.ZERO) >= 0 ? "收入" : "支出";
            FinanceTraceItemResult item = buildItem("balance_log", balanceSceneLabel(log.getScene()), direction,
                    amount.abs(), StrUtil.blankToDefault(log.getOrderNo(), log.getOrderId() == null ? null : String.valueOf(log.getOrderId())),
                    log.getDescription(), log.getRemark(), null, log.getCreateTime());
            // 关联订单的支付方式与支付金额
            ShopOrder related = log.getOrderId() != null
                    ? orderById.get(String.valueOf(log.getOrderId()))
                    : StrUtil.isNotBlank(log.getOrderNo()) ? orderByNo.get(log.getOrderNo()) : null;
            if (related != null) {
                item.setPayType(related.getPayType());
                item.setPayAmount(related.getPayAmount());
            }
            items.add(item);
        }

        // 角色流水
        List<FinanceRoleFlow> flows = financeRoleFlowService.list(
                new LambdaQueryWrapper<FinanceRoleFlow>()
                        .eq(FinanceRoleFlow::getUserId, userId)
                        .orderByDesc(FinanceRoleFlow::getCreateTime)
                        .last("LIMIT " + MAX_ITEMS_PER_SOURCE));
        for (FinanceRoleFlow flow : flows) {
            BigDecimal amount = ObjectUtil.defaultIfNull(flow.getAmount(), BigDecimal.ZERO);
            String direction = amount.compareTo(BigDecimal.ZERO) >= 0 ? "收入" : "支出";
            items.add(buildItem("role_flow", roleFlowSceneLabel(flow.getScene()), direction,
                    amount.abs(), flow.getBizId(), flow.getRemark(), null,
                    null, flow.getCreateTime()));
        }

        // 分润明细
        List<ShopOrderAllocDetail> allocs = orderApi.listAllocDetailsByBeneficiaryUserId(
                userId == null ? null : userId);
        if (CollUtil.isNotEmpty(allocs)) {
            for (ShopOrderAllocDetail alloc : allocs) {
                items.add(buildItem("alloc_detail", allocCategory(alloc), "收入",
                        ObjectUtil.defaultIfNull(alloc.getAllocAmount(), BigDecimal.ZERO),
                        StrUtil.blankToDefault(alloc.getOrderNo(),
                                alloc.getOrderId() == null ? null : String.valueOf(alloc.getOrderId())),
                        StrUtil.blankToDefault(alloc.getRemark(), ProductAllocRoleEnum.getLabel(alloc.getRoleCode())),
                        null, alloc.getSettleStatus(), alloc.getCreateTime()));
            }
        }

        // 排序
        items.sort(Comparator.comparing(FinanceTraceItemResult::getBizTime,
                Comparator.nullsLast(Comparator.reverseOrder())));

        // 收支汇总
        BigDecimal totalIncome = sumByDirection(items, "收入");
        BigDecimal totalExpense = sumByDirection(items, "支出");
        result.setItems(items);
        result.setTotalIncome(totalIncome);
        result.setTotalExpense(totalExpense);
        return result;
    }

    // ============================ 订单维度 ============================

    @Override
    public FinanceTraceOrderResult traceByOrder(String orderKeyword) {
        FinanceTraceOrderResult result = new FinanceTraceOrderResult();
        result.setItems(Collections.emptyList());
        result.setTotalAlloc(BigDecimal.ZERO);
        if (StrUtil.isBlank(orderKeyword)) {
            return result;
        }

        // 解析订单
        ShopOrder order = orderApi.getByOrderNo(orderKeyword);
        if (order == null && StrUtil.isNumeric(orderKeyword)) {
            order = orderApi.getById(Long.valueOf(orderKeyword));
        }
        if (order == null) {
            return result;
        }

        // 订单基本信息
        result.setOrderId(order.getId());
        result.setOrderNo(order.getOrderNo());
        result.setUserId(order.getUserId());
        result.setUserName(order.getUserName());
        result.setPayAmount(order.getPayAmount());
        result.setOrderStatus(order.getOrderStatus());
        result.setOrderTime(order.getCreateTime());

        if (order.getUserId() != null) {
            MemberClientUser buyer = memberClientUserMapper.selectById(order.getUserId());
            if (buyer != null) {
                result.setCid(buyer.getCid());
                if (StrUtil.isBlank(result.getUserName())) {
                    result.setUserName(StrUtil.blankToDefault(buyer.getName(), buyer.getNickname()));
                }
            }
        }

        // 商品摘要
        List<ShopOrderProduct> products = orderApi.listProductsByOrderId(order.getId());
        if (CollUtil.isNotEmpty(products)) {
            String summary = products.stream()
                    .map(p -> StrUtil.blankToDefault(p.getProductName(), ""))
                    .filter(StrUtil::isNotBlank)
                    .distinct()
                    .collect(Collectors.joining("、"));
            result.setProductSummary(summary);
        }

        List<FinanceTraceItemResult> items = new ArrayList<>();
        BigDecimal totalAlloc = BigDecimal.ZERO;
        final Long orderId = order.getId();
        final String orderIdStr = orderId == null ? null : String.valueOf(orderId);
        final String orderNo = order.getOrderNo();

        // 分润明细
        List<ShopOrderAllocDetail> allocs = orderApi.listAllocDetailsByOrderId(orderId);
        if (CollUtil.isNotEmpty(allocs)) {
            for (ShopOrderAllocDetail alloc : allocs) {
                BigDecimal amt = ObjectUtil.defaultIfNull(alloc.getAllocAmount(), BigDecimal.ZERO);
                totalAlloc = totalAlloc.add(amt);
                String roleLabel = ProductAllocRoleEnum.getLabel(alloc.getRoleCode());
                items.add(buildItem("alloc_detail", "订单分润·" + StrUtil.blankToDefault(roleLabel, alloc.getRoleCode()),
                        "收入", amt, StrUtil.blankToDefault(alloc.getOrderNo(), orderNo),
                        StrUtil.blankToDefault(alloc.getRemark(), roleLabel),
                        null, alloc.getSettleStatus(), alloc.getCreateTime()));
            }
        }

        // 余额流水（消费者付款/退款等）
        MemberBalanceLogQueryParam logQuery = new MemberBalanceLogQueryParam();
        logQuery.setOrderId(orderId);
        logQuery.setOrderNo(orderNo);
        logQuery.setOrderIdOrNo(true);
        List<MemberBalanceLogView> logs = memberWalletApi.listBalanceLogs(logQuery);
        for (MemberBalanceLogView log : logs) {
            if (MemberBalanceSceneEnum.WITHDRAW_CONFIRM.getValue().equals(log.getScene())) {
                continue;
            }
            BigDecimal amount = ObjectUtil.defaultIfNull(log.getAmount(), BigDecimal.ZERO);
            String direction = amount.compareTo(BigDecimal.ZERO) >= 0 ? "收入" : "支出";
            FinanceTraceItemResult item = buildItem("balance_log", balanceSceneLabel(log.getScene()), direction,
                    amount.abs(), StrUtil.blankToDefault(log.getOrderNo(), orderNo),
                    log.getDescription(), log.getRemark(), null, log.getCreateTime());
            // 关联订单支付信息
            item.setPayType(order.getPayType());
            item.setPayAmount(order.getPayAmount());
            items.add(item);
        }

        // 角色流水（bizId = orderNo 或 orderId）
        List<FinanceRoleFlow> flows = financeRoleFlowService.list(
                new LambdaQueryWrapper<FinanceRoleFlow>()
                        .and(w -> w.eq(FinanceRoleFlow::getBizId, orderNo)
                                .or().eq(FinanceRoleFlow::getBizId, orderIdStr))
                        .orderByDesc(FinanceRoleFlow::getCreateTime));
        for (FinanceRoleFlow flow : flows) {
            BigDecimal amount = ObjectUtil.defaultIfNull(flow.getAmount(), BigDecimal.ZERO);
            String direction = amount.compareTo(BigDecimal.ZERO) >= 0 ? "收入" : "支出";
            items.add(buildItem("role_flow", roleFlowSceneLabel(flow.getScene()), direction,
                    amount.abs(), orderNo, flow.getRemark(), null,
                    null, flow.getCreateTime()));
        }

        // 排序
        items.sort(Comparator.comparing(FinanceTraceItemResult::getBizTime,
                Comparator.nullsLast(Comparator.reverseOrder())));

        result.setItems(items);
        result.setTotalAlloc(totalAlloc);
        return result;
    }

    // ============================ 辅助方法 ============================

    private Long resolveUserId(String keyword) {
        if (StrUtil.isBlank(keyword)) {
            return null;
        }
        if (keyword.matches("\\d+")) {
            return memberProfileApi.resolveToInternalIdLong(keyword);
        }
        List<MemberClientUser> users = memberClientUserMapper.selectList(
                new LambdaQueryWrapper<MemberClientUser>()
                        .and(w -> w.eq(MemberClientUser::getName, keyword)
                                .or().eq(MemberClientUser::getNickname, keyword)
                                .or().eq(MemberClientUser::getAccount, keyword))
                        .last("LIMIT 1"));
        return users.isEmpty() ? null : users.get(0).getId();
    }

    private BigDecimal sumByDirection(List<FinanceTraceItemResult> items, String direction) {
        return items.stream()
                .filter(i -> direction.equals(i.getDirection()))
                .map(i -> ObjectUtil.defaultIfNull(i.getAmount(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private FinanceTraceItemResult buildItem(String source, String eventType, String direction,
                                              BigDecimal amount, String orderNo, String description,
                                              String remark, String status, Date bizTime) {
        FinanceTraceItemResult item = new FinanceTraceItemResult();
        item.setSource(source);
        item.setEventType(eventType);
        item.setDirection(direction);
        item.setAmount(amount);
        item.setOrderNo(orderNo);
        item.setDescription(description);
        item.setRemark(remark);
        item.setStatus(status);
        item.setBizTime(bizTime);
        return item;
    }

    private String balanceSceneLabel(String scene) {
        for (MemberBalanceSceneEnum item : MemberBalanceSceneEnum.values()) {
            if (item.getValue().equals(scene)) {
                return item.getLabel();
            }
        }
        return StrUtil.blankToDefault(scene, "其他");
    }

    private String roleFlowSceneLabel(String scene) {
        for (FinanceRoleFlowSceneEnum item : FinanceRoleFlowSceneEnum.values()) {
            if (item.getValue().equals(scene)) {
                return item.getLabel();
            }
        }
        return StrUtil.blankToDefault(scene, "其他");
    }

    private String allocCategory(ShopOrderAllocDetail alloc) {
        String roleLabel = ProductAllocRoleEnum.getLabel(alloc.getRoleCode());
        if (StrUtil.isNotBlank(roleLabel)) {
            return "分润·" + roleLabel;
        }
        return "订单分润";
    }
}
