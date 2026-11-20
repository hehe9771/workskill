/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.finance.modular.currency.entity.FinanceCurrencyTradeFlow;
import vip.ql.finance.modular.currency.entity.FinanceUserCurrencyAccount;
import vip.ql.finance.modular.currency.param.FinanceCommissionConvertParam;
import vip.ql.finance.modular.currency.param.FinanceCurrencyAccountAdjustParam;
import vip.ql.finance.modular.currency.param.FinanceCurrencyClientPageParam;
import vip.ql.finance.modular.currency.result.FinanceCommissionClientRulesResult;
import vip.ql.finance.modular.currency.result.FinanceCommissionConvertResult;
import vip.ql.finance.modular.currency.result.FinanceCommissionRecipientResult;
import vip.ql.finance.modular.currency.result.FinanceSubsidyGoldSummaryResult;

import java.math.BigDecimal;
import java.util.List;

/**
 * 财务CurrencyAccount服务
 *
 * @author lyq
 */
public interface FinanceCurrencyAccountService extends IService<FinanceUserCurrencyAccount> {

    FinanceUserCurrencyAccount ensureAccount(Long userId, String currencyCode);

    void adjust(FinanceCurrencyAccountAdjustParam adjustParam);

    BigDecimal deductForOrder(Long userId, String currencyCode, BigDecimal amount, Long orderId, String remark);

    /** 下单先冻结。支付成功前不写消费流水。 */
    void freezeForOrder(Long userId, String currencyCode, BigDecimal amount, Long orderId, String remark);

    /** 支付成功把冻结结转成消费。没有冻结时什么都不做。 */
    void captureForOrder(Long userId, String currencyCode, BigDecimal amount, Long orderId, String remark);

    /** 这单货币已经结转成消费。取消支付只撤冻结、没有消费流水时返回 false。 */
    boolean capturedForOrder(Long userId, String currencyCode, Long orderId);

    /**
     * 未支付取消：有冻结且还没结转时解冻。已经扣成消费的返回 false，交给原回补。
     */
    boolean releaseUnpaidHold(Long userId, String currencyCode, BigDecimal amount, Long orderId, String remark);

    /**
     * 拉起通道失败：解冻并作废这次支付的冻结流水，不写解冻流水，下次点支付可以重新冻结。
     * 已经扣成消费或已解冻的返回 false。
     */
    boolean rollbackUnpaidHold(Long userId, String currencyCode, BigDecimal amount, Long orderId);

    void restoreForOrder(Long userId, String currencyCode, BigDecimal amount, Long orderId, String remark);

    /** 售后按售后单回补货币，同一售后单只回补一次。 */
    void restoreForRefund(Long userId, String currencyCode, BigDecimal amount, Long refundId, String remark);

    List<FinanceUserCurrencyAccount> listByUser(Long userId);

    Page<FinanceCurrencyTradeFlow> flowPage(Long userId, FinanceCurrencyClientPageParam pageParam);

    FinanceCommissionConvertResult convertCommission(Long userId, FinanceCommissionConvertParam param);

    FinanceCommissionClientRulesResult commissionClientRules(String roleCode);

    FinanceCommissionRecipientResult lookupCommissionRecipient(String userCode);

    /** 普通会员签到佣金入补贴金币种。同一业务键只入一次。 */
    void creditSubsidyGold(Long userId, BigDecimal amount, String bizType, String bizId, String remark);

    /** 从普通会员补贴金扣回。 */
    void debitSubsidyGold(Long userId, BigDecimal amount, String bizType, String bizId, String remark);

    BigDecimal subsidyGoldBalance(Long userId);

    FinanceSubsidyGoldSummaryResult subsidyGoldSummary(Long userId);
}
