/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.service.support;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import vip.ql.finance.modular.dashboard.result.FinanceFundPoolIeDetailResult;
import vip.ql.finance.modular.dashboard.result.FinanceFundPoolIeSummaryResult;
import vip.ql.finance.modular.dashboard.result.FinanceIncomeExpenseItemResult;
import vip.ql.finance.modular.debt.entity.FinanceDebt;
import vip.ql.finance.modular.recharge.entity.FinanceRechargeOrder;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleFlow;
import vip.ql.finance.modular.roleaccount.enums.FinanceRoleFlowSceneEnum;
import vip.ql.member.api.result.MemberBalanceLogView;
import vip.ql.member.modular.user.enums.MemberBalanceSceneEnum;
import vip.ql.order.modular.business.entity.ShopOrderAllocDetail;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 资金池收支分类映射（纯函数，无 IO）
 * @author lyq
 */
public final class FinanceFundPoolIeSupport {

    public static final List<String> REDPACKET_INCOME = List.of(
            FinanceRedPacketAccountSupport.LABEL_BALANCE,
            FinanceRedPacketAccountSupport.LABEL_SUBSIDY,
            FinanceRedPacketAccountSupport.LABEL_COMMISSION);
    public static final List<String> REDPACKET_EXPENSE = List.of("用户投奖支出", "红包退回", "活动消耗");
    public static final List<String> COMMISSION_INCOME =
            List.of("订单分润", "招商奖励", "配送费", "仓储费", "补佣金", "其他分配");
    public static final List<String> COMMISSION_EXPENSE =
            List.of("转入余额", "冻结转入", "退款扣回", "扣佣金");
    public static final List<String> BALANCE_INCOME = List.of("佣金转入", "余额充值", "红包收入", "其他收入");
    public static final List<String> BALANCE_EXPENSE =
            List.of("提现支出", "转账支出", "消费支出", "调账减少", "冻结转入");
    public static final List<String> PENDING_INCOME = List.of("待入账分润", "待入账奖励", "待入账配送费");
    public static final List<String> PENDING_EXPENSE = List.of("入账确认", "转入余额", "退回撤销");
    public static final List<String> FROZEN_INCOME = List.of("风控冻结", "争议冻结", "其他冻结");
    public static final List<String> FROZEN_EXPENSE = List.of("解冻释放", "扣划处理", "争议解除");
    public static final List<String> DEBT_INCOME = List.of("欠款登记", "逾期追加");
    public static final List<String> DEBT_EXPENSE = List.of("还款收回", "核销处理", "调账");
    public static final List<String> PLATFORM_INCOME = List.of("平台服务费", "平台手续费", "其他平台收入");
    public static final List<String> PLATFORM_EXPENSE = List.of("运营支出", "技术支出", "市场支出", "行政支出");

    private FinanceFundPoolIeSupport() {
    }

    public static String poolName(String poolType) {
        if (poolType == null) {
            return "";
        }
        return switch (poolType) {
            case "redpacket" -> "红包池";
            case "commission" -> "佣金池";
            case "balance" -> "余额池";
            case "pending" -> "待入账池";
            case "frozen" -> "冻结池";
            case "debt" -> "欠款池";
            case "platform" -> "平台留存池";
            default -> poolType;
        };
    }

    public static List<String> incomeTypes(String poolType) {
        return switch (StrUtil.blankToDefault(poolType, "")) {
            case "commission" -> COMMISSION_INCOME;
            case "balance" -> BALANCE_INCOME;
            case "pending" -> PENDING_INCOME;
            case "frozen" -> FROZEN_INCOME;
            case "debt" -> DEBT_INCOME;
            case "platform" -> PLATFORM_INCOME;
            case "redpacket" -> REDPACKET_INCOME;
            default -> REDPACKET_INCOME;
        };
    }

    public static List<String> expenseTypes(String poolType) {
        return switch (StrUtil.blankToDefault(poolType, "")) {
            case "commission" -> COMMISSION_EXPENSE;
            case "balance" -> BALANCE_EXPENSE;
            case "pending" -> PENDING_EXPENSE;
            case "frozen" -> FROZEN_EXPENSE;
            case "debt" -> DEBT_EXPENSE;
            case "platform" -> PLATFORM_EXPENSE;
            case "redpacket" -> REDPACKET_EXPENSE;
            default -> REDPACKET_EXPENSE;
        };
    }

    public static String periodLabel(String periodType, Date start, Date end) {
        if (start == null) {
            return "";
        }
        if ("weekly".equals(periodType)) {
            return DateUtil.format(start, "yyyy") + "-W" + String.format("%02d", DateUtil.weekOfYear(start));
        }
        if ("monthly".equals(periodType)) {
            return DateUtil.format(start, "yyyy-MM");
        }
        if ("range".equals(periodType) && end != null) {
            return DateUtil.formatDate(start) + " ~ " + DateUtil.formatDate(end);
        }
        return DateUtil.formatDate(start);
    }

    public static FinanceFundPoolIeSummaryResult emptySkeleton(String poolType, String periodType, String periodLabel) {
        FinanceFundPoolIeSummaryResult result = new FinanceFundPoolIeSummaryResult();
        result.setPoolType(poolType);
        result.setPoolName(poolName(poolType));
        result.setPeriodType(periodType);
        result.setPeriodLabel(periodLabel);
        result.setIncomeTotal(BigDecimal.ZERO);
        result.setExpenseTotal(BigDecimal.ZERO);
        result.setBalance(BigDecimal.ZERO);
        result.setIncomeItems(zeroItems(incomeTypes(poolType)));
        result.setExpenseItems(zeroItems(expenseTypes(poolType)));
        return result;
    }

    public static FinanceFundPoolIeSummaryResult buildRedPacketSummary(List<MemberFirstOrderSign> signs,
                                                                       List<MemberBalanceLogView> logs,
                                                                       String periodType,
                                                                       String periodLabel) {
        BigDecimal balanceIncome = FinanceRedPacketAccountSupport.sum(signs, "BALANCE");
        BigDecimal subsidyIncome = FinanceRedPacketAccountSupport.sum(signs, "SUBSIDY");
        BigDecimal commissionIncome = FinanceRedPacketAccountSupport.sum(signs, "COMMISSION");
        BigDecimal rewardExpense = sumLogs(logs, MemberBalanceSceneEnum.REWARD.getValue(), true, false);
        BigDecimal refundExpense = sumLogs(logs, MemberBalanceSceneEnum.REWARD.getValue(), false, true);
        BigDecimal activityExpense = BigDecimal.ZERO;

        BigDecimal incomeTotal = balanceIncome.add(subsidyIncome).add(commissionIncome);
        BigDecimal expenseTotal = rewardExpense.add(refundExpense).add(activityExpense);

        FinanceFundPoolIeSummaryResult result = new FinanceFundPoolIeSummaryResult();
        result.setPoolType("redpacket");
        result.setPoolName(poolName("redpacket"));
        result.setPeriodType(periodType);
        result.setPeriodLabel(periodLabel);
        result.setIncomeTotal(incomeTotal);
        result.setExpenseTotal(expenseTotal);
        result.setBalance(incomeTotal.subtract(expenseTotal));
        result.setIncomeItems(List.of(
                item(FinanceRedPacketAccountSupport.LABEL_BALANCE, balanceIncome, incomeTotal),
                item(FinanceRedPacketAccountSupport.LABEL_SUBSIDY, subsidyIncome, incomeTotal),
                item(FinanceRedPacketAccountSupport.LABEL_COMMISSION, commissionIncome, incomeTotal)
        ));
        result.setExpenseItems(List.of(
                item("用户投奖支出", rewardExpense, expenseTotal),
                item("红包退回", refundExpense, expenseTotal),
                item("活动消耗", activityExpense, expenseTotal)
        ));
        return result;
    }

    public static List<FinanceFundPoolIeDetailResult> buildRedPacketDetails(List<MemberFirstOrderSign> signs,
                                                                            List<MemberBalanceLogView> logs,
                                                                            Map<String, String> userNameMap,
                                                                            Map<String, String> identityMap) {
        List<FinanceFundPoolIeDetailResult> rows = new ArrayList<>();
        if (signs != null) {
            for (MemberFirstOrderSign sign : signs) {
                if (sign == null) {
                    continue;
                }
                rows.add(detailRow(
                        "收入",
                        FinanceRedPacketAccountSupport.labelOf(FinanceRedPacketAccountSupport.accountOf(sign)),
                        resolveOrderNo(null, sign.getOrderId() == null ? null : Long.valueOf(sign.getOrderId())),
                        sign.getUserId() == null ? null : Long.valueOf(sign.getUserId()),
                        userNameMap,
                        identityMap,
                        nullToZero(sign.getTotalBalanceAmount()),
                        sign.getCreateTime()
                ));
            }
        }
        if (logs != null) {
            for (MemberBalanceLogView log : logs) {
                if (log == null || log.getAmount() == null) {
                    continue;
                }
                if (MemberBalanceSceneEnum.ADJUST.getValue().equals(log.getScene())
                        && log.getAmount().compareTo(BigDecimal.ZERO) > 0) {
                    rows.add(detailRow(
                            "收入",
                            "运营充值",
                            resolveOrderNo(log.getOrderNo(), log.getOrderId()),
                            log.getUserId(),
                            userNameMap,
                            identityMap,
                            log.getAmount(),
                            log.getCreateTime()
                    ));
                }
            }
            for (MemberBalanceLogView log : logs) {
                if (log == null || log.getAmount() == null) {
                    continue;
                }
                if (MemberBalanceSceneEnum.REWARD.getValue().equals(log.getScene())
                        && log.getAmount().compareTo(BigDecimal.ZERO) > 0) {
                    rows.add(detailRow(
                            "支出",
                            "用户投奖支出",
                            resolveOrderNo(log.getOrderNo(), log.getOrderId()),
                            log.getUserId(),
                            userNameMap,
                            identityMap,
                            log.getAmount(),
                            log.getCreateTime()
                    ));
                }
            }
            for (MemberBalanceLogView log : logs) {
                if (log == null || log.getAmount() == null) {
                    continue;
                }
                if (MemberBalanceSceneEnum.REWARD.getValue().equals(log.getScene())
                        && log.getAmount().compareTo(BigDecimal.ZERO) < 0) {
                    rows.add(detailRow(
                            "支出",
                            "红包退回",
                            resolveOrderNo(log.getOrderNo(), log.getOrderId()),
                            log.getUserId(),
                            userNameMap,
                            identityMap,
                            log.getAmount().abs(),
                            log.getCreateTime()
                    ));
                }
            }
        }
        return rows;
    }

    public static FinanceFundPoolIeSummaryResult buildCommissionSummary(List<FinanceRoleFlow> flows,
                                                                        String periodType,
                                                                        String periodLabel) {
        BigDecimal orderShare = sumRoleFlows(flows, Set.of(FinanceRoleFlowSceneEnum.SETTLE.getValue()), true, false);
        BigDecimal investReward = sumRoleFlows(flows,
                Set.of(FinanceRoleFlowSceneEnum.BIZ_ALLOC.getValue(), FinanceRoleFlowSceneEnum.BIZ_PAYMENT.getValue()),
                true, false);
        BigDecimal addCommission = sumCommissionAdjust(flows, true);
        BigDecimal otherAlloc = sumOtherAlloc(flows);
        BigDecimal toBalance = sumRoleFlows(flows, Set.of(FinanceRoleFlowSceneEnum.TRANSFER_OUT.getValue()), false, true);
        BigDecimal clawback = sumRoleFlows(flows,
                Set.of(FinanceRoleFlowSceneEnum.SETTLE.getValue(),
                        FinanceRoleFlowSceneEnum.BIZ_ALLOC.getValue(),
                        FinanceRoleFlowSceneEnum.BIZ_PAYMENT.getValue()),
                false, true);
        BigDecimal deductCommission = sumCommissionAdjust(flows, false);
        BigDecimal commissionWithdraw = sumRoleFlows(flows, Set.of(FinanceRoleFlowSceneEnum.WITHDRAW.getValue()), false, true);
        BigDecimal incomeTotal = orderShare.add(investReward).add(addCommission).add(otherAlloc);
        BigDecimal expenseTotal = toBalance.add(clawback).add(deductCommission).add(commissionWithdraw);
        return summary("commission", periodType, periodLabel, incomeTotal, expenseTotal,
                List.of(
                        item("订单分润", orderShare, incomeTotal),
                        item("招商奖励", investReward, incomeTotal),
                        item("配送费", BigDecimal.ZERO, incomeTotal),
                        item("仓储费", BigDecimal.ZERO, incomeTotal),
                        item("补佣金", addCommission, incomeTotal),
                        item("其他分配", otherAlloc, incomeTotal)
                ),
                List.of(
                        item("转入余额", toBalance, expenseTotal),
                        item("冻结转入", BigDecimal.ZERO, expenseTotal),
                        item("退款扣回", clawback, expenseTotal),
                        item("扣佣金", deductCommission, expenseTotal),
                        item("佣金提现", commissionWithdraw, expenseTotal)
                ));
    }

    public static List<FinanceFundPoolIeDetailResult> buildCommissionDetails(List<FinanceRoleFlow> flows,
                                                                             Map<String, String> userNameMap,
                                                                             Map<String, String> identityMap) {
        List<FinanceFundPoolIeDetailResult> rows = new ArrayList<>();
        if (flows == null) {
            return rows;
        }
        for (FinanceRoleFlow flow : flows) {
            if (flow == null || flow.getAmount() == null) {
                continue;
            }
            String scene = flow.getScene();
            BigDecimal amount = flow.getAmount();
            int cmp = amount.compareTo(BigDecimal.ZERO);
            String category = null;
            String flowType = null;
            if (cmp > 0) {
                if (FinanceRoleFlowSceneEnum.SETTLE.getValue().equals(scene)) {
                    category = "订单分润";
                    flowType = "收入";
                } else if (FinanceRoleFlowSceneEnum.BIZ_ALLOC.getValue().equals(scene)
                        || FinanceRoleFlowSceneEnum.BIZ_PAYMENT.getValue().equals(scene)) {
                    category = "招商奖励";
                    flowType = "收入";
                } else if (FinanceRoleFlowSceneEnum.ADJUST.getValue().equals(scene)
                        && "COMMISSION_ADJUST".equals(flow.getBizType())) {
                    category = "补佣金";
                    flowType = "收入";
                } else if (FinanceRoleFlowSceneEnum.ADJUST.getValue().equals(scene)
                        || FinanceRoleFlowSceneEnum.TRANSFER_IN.getValue().equals(scene)) {
                    category = "其他分配";
                    flowType = "收入";
                }
            } else if (cmp < 0) {
                if (FinanceRoleFlowSceneEnum.TRANSFER_OUT.getValue().equals(scene)) {
                    category = "转入余额";
                    flowType = "支出";
                } else if (FinanceRoleFlowSceneEnum.ADJUST.getValue().equals(scene)
                        && "COMMISSION_ADJUST".equals(flow.getBizType())) {
                    category = "扣佣金";
                    flowType = "支出";
                } else if (FinanceRoleFlowSceneEnum.WITHDRAW.getValue().equals(scene)) {
                    category = "佣金提现";
                    flowType = "支出";
                } else if (FinanceRoleFlowSceneEnum.SETTLE.getValue().equals(scene)
                        || FinanceRoleFlowSceneEnum.BIZ_ALLOC.getValue().equals(scene)
                        || FinanceRoleFlowSceneEnum.BIZ_PAYMENT.getValue().equals(scene)) {
                    category = "退款扣回";
                    flowType = "支出";
                }
            }
            if (category == null) {
                continue;
            }
            FinanceFundPoolIeDetailResult row = detailRow(flowType, category, StrUtil.blankToDefault(flow.getBizId(), ""),
                    flow.getUserId(), userNameMap, identityMap, amount.abs(), flow.getCreateTime());
            if ("佣金提现".equals(category)) {
                row.setAccountName(StrUtil.blankToDefault(flow.getPayeeAccountName(), accountNameFromRemark(flow.getRemark())));
            }
            rows.add(row);
        }
        return rows;
    }

    public static FinanceFundPoolIeSummaryResult buildBalanceSummary(List<MemberBalanceLogView> logs,
                                                                     String periodType,
                                                                     String periodLabel) {
        BigDecimal transferIn = sumLogs(logs, MemberBalanceSceneEnum.TRANSFER_IN.getValue(), true, false);
        BigDecimal recharge = sumLogs(logs, MemberBalanceSceneEnum.RECHARGE.getValue(), true, false);
        BigDecimal reward = sumLogs(logs, MemberBalanceSceneEnum.REWARD.getValue(), true, false);
        BigDecimal other = sumLogs(logs, MemberBalanceSceneEnum.ADJUST.getValue(), true, false);
        BigDecimal adjustDown = sumLogs(logs, MemberBalanceSceneEnum.ADJUST.getValue(), false, true);
        BigDecimal withdraw = sumLogsAbs(logs, MemberBalanceSceneEnum.WITHDRAW.getValue());
        BigDecimal transferOut = sumLogsAbs(logs, MemberBalanceSceneEnum.TRANSFER_OUT.getValue());
        BigDecimal consume = sumLogsAbs(logs, MemberBalanceSceneEnum.CONSUME.getValue());
        BigDecimal incomeTotal = transferIn.add(recharge).add(reward).add(other);
        BigDecimal expenseTotal = withdraw.add(transferOut).add(consume).add(adjustDown);
        return summary("balance", periodType, periodLabel, incomeTotal, expenseTotal,
                List.of(
                        item("佣金转入", transferIn, incomeTotal),
                        item("余额充值", recharge, incomeTotal),
                        item("红包收入", reward, incomeTotal),
                        item("其他收入", other, incomeTotal)
                ),
                List.of(
                        item("提现支出", withdraw, expenseTotal),
                        item("转账支出", transferOut, expenseTotal),
                        item("消费支出", consume, expenseTotal),
                        item("调账减少", adjustDown, expenseTotal),
                        item("冻结转入", BigDecimal.ZERO, expenseTotal)
                ));
    }

    public static List<FinanceFundPoolIeDetailResult> buildBalanceDetails(List<MemberBalanceLogView> logs,
                                                                          Map<String, String> userNameMap,
                                                                          Map<String, String> identityMap) {
        List<FinanceFundPoolIeDetailResult> rows = new ArrayList<>();
        if (logs == null) {
            return rows;
        }
        for (MemberBalanceLogView log : logs) {
            if (log == null || log.getAmount() == null || StrUtil.isBlank(log.getScene())) {
                continue;
            }
            // REFUND 不计入余额池 IE
            if (MemberBalanceSceneEnum.REFUND.getValue().equals(log.getScene())) {
                continue;
            }
            String category = balanceCategory(log.getScene(), log.getAmount());
            if (category == null) {
                continue;
            }
            boolean income = log.getAmount().compareTo(BigDecimal.ZERO) > 0
                    && (MemberBalanceSceneEnum.TRANSFER_IN.getValue().equals(log.getScene())
                    || MemberBalanceSceneEnum.RECHARGE.getValue().equals(log.getScene())
                    || MemberBalanceSceneEnum.REWARD.getValue().equals(log.getScene())
                    || MemberBalanceSceneEnum.ADJUST.getValue().equals(log.getScene()));
            rows.add(detailRow(income ? "收入" : "支出", category,
                    resolveOrderNo(log.getOrderNo(), log.getOrderId()),
                    log.getUserId(), userNameMap, identityMap, log.getAmount().abs(), log.getCreateTime()));
        }
        return rows;
    }

    public static FinanceFundPoolIeSummaryResult buildPendingSummary(List<ShopOrderAllocDetail> details,
                                                                     String periodType,
                                                                     String periodLabel) {
        BigDecimal delivery = BigDecimal.ZERO;
        BigDecimal reward = BigDecimal.ZERO;
        BigDecimal share = BigDecimal.ZERO;
        if (details != null) {
            for (ShopOrderAllocDetail d : details) {
                if (d == null) {
                    continue;
                }
                BigDecimal amt = nullToZero(d.getAllocAmount());
                String bucket = pendingIncomeBucket(d);
                if ("待入账配送费".equals(bucket)) {
                    delivery = delivery.add(amt);
                } else if ("待入账奖励".equals(bucket)) {
                    reward = reward.add(amt);
                } else {
                    share = share.add(amt);
                }
            }
        }
        BigDecimal incomeTotal = delivery.add(reward).add(share);
        return summary("pending", periodType, periodLabel, incomeTotal, BigDecimal.ZERO,
                List.of(
                        item("待入账分润", share, incomeTotal),
                        item("待入账奖励", reward, incomeTotal),
                        item("待入账配送费", delivery, incomeTotal)
                ),
                List.of(
                        item("入账确认", BigDecimal.ZERO, BigDecimal.ZERO),
                        item("转入余额", BigDecimal.ZERO, BigDecimal.ZERO),
                        item("退回撤销", BigDecimal.ZERO, BigDecimal.ZERO)
                ));
    }

    public static List<FinanceFundPoolIeDetailResult> buildPendingDetails(List<ShopOrderAllocDetail> details,
                                                                          Map<String, String> userNameMap,
                                                                          Map<String, String> identityMap) {
        List<FinanceFundPoolIeDetailResult> rows = new ArrayList<>();
        if (details == null) {
            return rows;
        }
        for (ShopOrderAllocDetail d : details) {
            if (d == null) {
                continue;
            }
            rows.add(detailRow("收入", pendingIncomeBucket(d),
                    StrUtil.blankToDefault(d.getOrderNo(), d.getOrderId() == null ? null : String.valueOf(d.getOrderId())),
                    d.getBeneficiaryUserId(), userNameMap, identityMap,
                    nullToZero(d.getAllocAmount()), d.getCreateTime()));
        }
        return rows;
    }

    public static FinanceFundPoolIeSummaryResult buildDebtSummary(List<FinanceDebt> createdInRange,
                                                                  List<FinanceDebt> paidInRange,
                                                                  String periodType,
                                                                  String periodLabel) {
        BigDecimal register = sumDebts(createdInRange);
        BigDecimal repaid = sumDebts(paidInRange);
        return summary("debt", periodType, periodLabel, register, repaid,
                List.of(
                        item("欠款登记", register, register),
                        item("逾期追加", BigDecimal.ZERO, register)
                ),
                List.of(
                        item("还款收回", repaid, repaid),
                        item("核销处理", BigDecimal.ZERO, repaid),
                        item("调账", BigDecimal.ZERO, repaid)
                ));
    }

    public static List<FinanceFundPoolIeDetailResult> buildDebtDetails(List<FinanceDebt> createdInRange,
                                                                       List<FinanceDebt> paidInRange,
                                                                       Map<String, String> userNameMap,
                                                                       Map<String, String> identityMap) {
        List<FinanceFundPoolIeDetailResult> rows = new ArrayList<>();
        if (createdInRange != null) {
            for (FinanceDebt debt : createdInRange) {
                if (debt == null) {
                    continue;
                }
                rows.add(detailRow("收入", "欠款登记",
                        StrUtil.blankToDefault(debt.getSourceId() == null ? null : String.valueOf(debt.getSourceId()), debt.getId() == null ? null : String.valueOf(debt.getId())),
                        debt.getUserId(), userNameMap, identityMap,
                        nullToZero(debt.getDebtAmount()), debt.getCreateTime()));
            }
        }
        if (paidInRange != null) {
            for (FinanceDebt debt : paidInRange) {
                if (debt == null) {
                    continue;
                }
                Date bizTime = debt.getUpdateTime() != null ? debt.getUpdateTime() : debt.getCreateTime();
                rows.add(detailRow("支出", "还款收回",
                        StrUtil.blankToDefault(debt.getSourceId() == null ? null : String.valueOf(debt.getSourceId()), debt.getId() == null ? null : String.valueOf(debt.getId())),
                        debt.getUserId(), userNameMap, identityMap,
                        nullToZero(debt.getDebtAmount()), bizTime));
            }
        }
        return rows;
    }

    public static FinanceFundPoolIeSummaryResult buildPlatformSummary(BigDecimal serviceFee,
                                                                      BigDecimal transferServiceFee,
                                                                      List<FinanceRechargeOrder> paidRecharges,
                                                                      String periodType,
                                                                      String periodLabel) {
        BigDecimal fee = nullToZero(serviceFee);
        BigDecimal transferFee = nullToZero(transferServiceFee);
        BigDecimal recharge = BigDecimal.ZERO;
        if (paidRecharges != null) {
            for (FinanceRechargeOrder order : paidRecharges) {
                if (order != null && order.getAmount() != null) {
                    recharge = recharge.add(order.getAmount());
                }
            }
        }
        BigDecimal incomeTotal = fee.add(transferFee).add(recharge);
        return summary("platform", periodType, periodLabel, incomeTotal, BigDecimal.ZERO,
                List.of(
                        item("平台服务费", fee, incomeTotal),
                        item("平台手续费", transferFee, incomeTotal),
                        item("其他平台收入", recharge, incomeTotal)
                ),
                List.of(
                        item("运营支出", BigDecimal.ZERO, BigDecimal.ZERO),
                        item("技术支出", BigDecimal.ZERO, BigDecimal.ZERO),
                        item("市场支出", BigDecimal.ZERO, BigDecimal.ZERO),
                        item("行政支出", BigDecimal.ZERO, BigDecimal.ZERO)
                ));
    }

    public static List<FinanceFundPoolIeDetailResult> buildPlatformDetails(List<FinanceRechargeOrder> paidRecharges,
                                                                           Map<String, String> userNameMap,
                                                                           Map<String, String> identityMap) {
        List<FinanceFundPoolIeDetailResult> rows = new ArrayList<>();
        if (paidRecharges == null) {
            return rows;
        }
        for (FinanceRechargeOrder order : paidRecharges) {
            if (order == null) {
                continue;
            }
            rows.add(detailRow("收入", "其他平台收入",
                    StrUtil.blankToDefault(order.getOrderNo(), order.getId() == null ? null : String.valueOf(order.getId())),
                    order.getUserId(), userNameMap, identityMap,
                    nullToZero(order.getAmount()), order.getCreateTime()));
        }
        return rows;
    }

    public static FinanceFundPoolIeSummaryResult buildFrozenSummary(String periodType, String periodLabel) {
        return emptySkeleton("frozen", periodType, periodLabel);
    }

    public static List<FinanceFundPoolIeDetailResult> buildFrozenDetails() {
        return List.of();
    }

    private static FinanceFundPoolIeSummaryResult summary(String poolType,
                                                          String periodType,
                                                          String periodLabel,
                                                          BigDecimal incomeTotal,
                                                          BigDecimal expenseTotal,
                                                          List<FinanceIncomeExpenseItemResult> incomeItems,
                                                          List<FinanceIncomeExpenseItemResult> expenseItems) {
        FinanceFundPoolIeSummaryResult result = new FinanceFundPoolIeSummaryResult();
        result.setPoolType(poolType);
        result.setPoolName(poolName(poolType));
        result.setPeriodType(periodType);
        result.setPeriodLabel(periodLabel);
        result.setIncomeTotal(incomeTotal);
        result.setExpenseTotal(expenseTotal);
        result.setBalance(incomeTotal.subtract(expenseTotal));
        result.setIncomeItems(incomeItems);
        result.setExpenseItems(expenseItems);
        return result;
    }

    private static String pendingIncomeBucket(ShopOrderAllocDetail d) {
        String revenueType = StrUtil.blankToDefault(d.getRevenueType(), "").toUpperCase(Locale.ROOT);
        String roleCode = StrUtil.blankToDefault(d.getRoleCode(), "").toUpperCase(Locale.ROOT);
        if (revenueType.contains("DELIVERY")) {
            return "待入账配送费";
        }
        if ("PROMOTION_COMMISSION".equals(revenueType) || roleCode.contains("INVESTMENT")) {
            return "待入账奖励";
        }
        return "待入账分润";
    }

    private static String balanceCategory(String scene, BigDecimal amount) {
        if (MemberBalanceSceneEnum.TRANSFER_IN.getValue().equals(scene) && amount.compareTo(BigDecimal.ZERO) > 0) {
            return "佣金转入";
        }
        if (MemberBalanceSceneEnum.RECHARGE.getValue().equals(scene) && amount.compareTo(BigDecimal.ZERO) > 0) {
            return "余额充值";
        }
        if (MemberBalanceSceneEnum.REWARD.getValue().equals(scene) && amount.compareTo(BigDecimal.ZERO) > 0) {
            return "红包收入";
        }
        if (MemberBalanceSceneEnum.ADJUST.getValue().equals(scene) && amount.compareTo(BigDecimal.ZERO) > 0) {
            return "其他收入";
        }
        if (MemberBalanceSceneEnum.ADJUST.getValue().equals(scene) && amount.compareTo(BigDecimal.ZERO) < 0) {
            return "调账减少";
        }
        if (MemberBalanceSceneEnum.WITHDRAW.getValue().equals(scene)) {
            return "提现支出";
        }
        if (MemberBalanceSceneEnum.TRANSFER_OUT.getValue().equals(scene)) {
            return "转账支出";
        }
        if (MemberBalanceSceneEnum.CONSUME.getValue().equals(scene)) {
            return "消费支出";
        }
        return null;
    }

    private static BigDecimal sumRoleFlows(List<FinanceRoleFlow> flows, Set<String> scenes,
                                           boolean positiveOnly, boolean negativeAbs) {
        BigDecimal sum = BigDecimal.ZERO;
        if (flows == null) {
            return sum;
        }
        for (FinanceRoleFlow flow : flows) {
            if (flow == null || flow.getAmount() == null || !scenes.contains(flow.getScene())) {
                continue;
            }
            int cmp = flow.getAmount().compareTo(BigDecimal.ZERO);
            if (positiveOnly && cmp > 0) {
                sum = sum.add(flow.getAmount());
            } else if (negativeAbs && cmp < 0) {
                sum = sum.add(flow.getAmount().abs());
            }
        }
        return sum;
    }

    /** ADJUST + COMMISSION_ADJUST：positiveOnly=true 取正金额，false 取负金额绝对值 */
    private static BigDecimal sumCommissionAdjust(List<FinanceRoleFlow> flows, boolean positiveOnly) {
        BigDecimal sum = BigDecimal.ZERO;
        if (flows == null) {
            return sum;
        }
        for (FinanceRoleFlow flow : flows) {
            if (flow == null || flow.getAmount() == null
                    || !FinanceRoleFlowSceneEnum.ADJUST.getValue().equals(flow.getScene())
                    || !"COMMISSION_ADJUST".equals(flow.getBizType())) {
                continue;
            }
            int cmp = flow.getAmount().compareTo(BigDecimal.ZERO);
            if (positiveOnly && cmp > 0) {
                sum = sum.add(flow.getAmount());
            } else if (!positiveOnly && cmp < 0) {
                sum = sum.add(flow.getAmount().abs());
            }
        }
        return sum;
    }

    /** 正向 ADJUST（非 COMMISSION_ADJUST）+ TRANSFER_IN */
    private static BigDecimal sumOtherAlloc(List<FinanceRoleFlow> flows) {
        BigDecimal sum = BigDecimal.ZERO;
        if (flows == null) {
            return sum;
        }
        for (FinanceRoleFlow flow : flows) {
            if (flow == null || flow.getAmount() == null
                    || flow.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            String scene = flow.getScene();
            if (FinanceRoleFlowSceneEnum.TRANSFER_IN.getValue().equals(scene)) {
                sum = sum.add(flow.getAmount());
            } else if (FinanceRoleFlowSceneEnum.ADJUST.getValue().equals(scene)
                    && !"COMMISSION_ADJUST".equals(flow.getBizType())) {
                sum = sum.add(flow.getAmount());
            }
        }
        return sum;
    }

    private static BigDecimal sumLogsAbs(List<MemberBalanceLogView> logs, String scene) {
        BigDecimal sum = BigDecimal.ZERO;
        if (logs == null) {
            return sum;
        }
        for (MemberBalanceLogView log : logs) {
            if (log == null || log.getAmount() == null || !scene.equals(log.getScene())) {
                continue;
            }
            sum = sum.add(log.getAmount().abs());
        }
        return sum;
    }

    private static BigDecimal sumDebts(List<FinanceDebt> debts) {
        BigDecimal sum = BigDecimal.ZERO;
        if (debts == null) {
            return sum;
        }
        for (FinanceDebt debt : debts) {
            if (debt != null && debt.getDebtAmount() != null) {
                sum = sum.add(debt.getDebtAmount());
            }
        }
        return sum;
    }

    private static List<FinanceIncomeExpenseItemResult> zeroItems(List<String> types) {
        List<FinanceIncomeExpenseItemResult> items = new ArrayList<>();
        for (String type : types) {
            items.add(item(type, BigDecimal.ZERO, BigDecimal.ZERO));
        }
        return items;
    }

    private static FinanceIncomeExpenseItemResult item(String type, BigDecimal amount, BigDecimal total) {
        FinanceIncomeExpenseItemResult i = new FinanceIncomeExpenseItemResult();
        i.setType(type);
        BigDecimal amt = amount == null ? BigDecimal.ZERO : amount;
        i.setAmount(amt);
        i.setRatio(total == null || total.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : amt.multiply(new BigDecimal("100")).divide(total, 1, RoundingMode.HALF_UP));
        return i;
    }

    private static FinanceFundPoolIeDetailResult detailRow(String flowType,
                                                           String category,
                                                           String orderNo,
                                                           Long userId,
                                                           Map<String, String> userNameMap,
                                                           Map<String, String> identityMap,
                                                           BigDecimal amount,
                                                           Date bizTime) {
        FinanceFundPoolIeDetailResult row = new FinanceFundPoolIeDetailResult();
        row.setFlowType(flowType);
        row.setCategory(category);
        row.setOrderNo(orderNo);
        row.setUserId(userId);
        row.setUserName(mapOrDash(userNameMap, userId));
        row.setIdentity(mapOrDash(identityMap, userId));
        row.setAmount(amount == null ? BigDecimal.ZERO : amount);
        row.setBizTime(bizTime);
        row.setStatus("已完成");
        return row;
    }

    private static String accountNameFromRemark(String remark) {
        if (!StrUtil.startWith(remark, "佣金提现")) {
            return "";
        }
        return StrUtil.trim(StrUtil.removePrefix(remark, "佣金提现"));
    }

    private static String mapOrDash(Map<String, String> map, Long userId) {
        if (map == null || userId == null) {
            return "-";
        }
        String value = map.get(String.valueOf(userId));
        return StrUtil.isBlank(value) ? "-" : value;
    }

    private static String resolveOrderNo(String orderNo, Long orderId) {
        if (StrUtil.isNotBlank(orderNo)) {
            return orderNo;
        }
        return orderId == null ? "" : String.valueOf(orderId);
    }

    /**
     * @param positiveOnly true=amount&gt;0；negativeAbs true=amount&lt;0 取绝对值
     */
    private static BigDecimal sumLogs(List<MemberBalanceLogView> logs, String scene, boolean positiveOnly, boolean negativeAbs) {
        BigDecimal sum = BigDecimal.ZERO;
        if (logs == null) {
            return sum;
        }
        for (MemberBalanceLogView log : logs) {
            if (log == null || log.getAmount() == null || !scene.equals(log.getScene())) {
                continue;
            }
            int cmp = log.getAmount().compareTo(BigDecimal.ZERO);
            if (positiveOnly && cmp > 0) {
                sum = sum.add(log.getAmount());
            } else if (negativeAbs && cmp < 0) {
                sum = sum.add(log.getAmount().abs());
            }
        }
        return sum;
    }

    private static BigDecimal nullToZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
