/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import vip.ql.finance.modular.cash.entity.FinanceUserCash;
import vip.ql.finance.modular.cash.param.FinanceUserCashAuditParam;
import vip.ql.finance.modular.cash.param.FinanceUserCashBatchAuditParam;
import vip.ql.finance.modular.cash.param.FinanceUserCashClientApplyParam;
import vip.ql.finance.modular.cash.param.FinanceUserCashPageParam;
import vip.ql.finance.modular.cash.param.FinanceUserCashPayFailParam;
import vip.ql.finance.modular.cash.param.FinanceUserCashPayParam;
import vip.ql.finance.modular.cash.param.FinanceWithdrawRuleSaveParam;
import vip.ql.finance.modular.cash.result.FinanceUserCashSummaryResult;
import vip.ql.finance.modular.cash.result.FinanceUserCashTrialResult;

import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 用户提现申请Service
 * @author lyq
 */
public interface FinanceUserCashService extends IService<FinanceUserCash> {

    Page<FinanceUserCash> page(FinanceUserCashPageParam pageParam);

    void export(FinanceUserCashPageParam pageParam, HttpServletResponse response) throws IOException;

    Page<FinanceUserCash> clientPage(Long userId, FinanceUserCashPageParam pageParam);

    /** 会员详情提现记录。分页数字由调用方传入，不读当前请求，避免 Feign 丢页码。 */
    Page<FinanceUserCash> pageForMember(Long userId, long current, long size, FinanceUserCashPageParam pageParam);

    FinanceUserCash clientApply(Long userId, FinanceUserCashClientApplyParam applyParam);

    FinanceUserCashTrialResult trial(Long userId, FinanceUserCashClientApplyParam applyParam);

    /**
     * 余额提现关闭时拒绝。充值金提现不走这个开关。
     */
    void assertBalanceWithdrawEnabled();

    /**
     * 角色佣金提现的平台校验：「开启提现」、佣金提现开关、允许星期、不可提现日期、时间段、金额倍率。
     * 不受余额提现开关影响。
     */
    void assertRoleWithdrawAllowed(BigDecimal money);

    /**
     * 佣金手续费覆盖（%）。空表示仍用角色服务费率，0 表示不收手续费。
     */
    BigDecimal commissionServiceRate();

    /** 佣金单笔最高，0 表示不限制。 */
    BigDecimal commissionMaxAmount();

    /** 同一用户当天佣金提现合计上限，0 表示不限制。 */
    BigDecimal commissionUserDailyMax();

    /**
     * 佣金单笔最高、单人当天次数和当天金额。开关在 {@link #assertRoleWithdrawAllowed}。
     */
    void assertCommissionWithdrawLimits(Long userId, BigDecimal money);

    /**
     * 打款成功后三天内，同一用户或同一收款账户不能再申请提现。
     */
    void assertSuccessWithdrawCooldown(Long userId, String payeeType, String payeeAccountNo);

    /**
     * 提现用银行卡必须已审核可用且没有变更待审：绑定待审、解绑完成、变更审核中均拦截。
     * 前端置灰只是交互层，所有提现入口（C 端申请、角色门户申请）都要过这个校验。
     */
    void assertBankCardUsable(Long userId, String payeeId, String accountNo);

    /**
     * 角色佣金提现的最低额：取全局最低额、佣金起提金额，以及角色表最低额（等级提现限制开启时）中较大者。
     */
    BigDecimal roleWithdrawMinAmount(String identityTag);

    void auditPass(String auditUserId, FinanceUserCashAuditParam auditParam);

    void auditReject(String auditUserId, FinanceUserCashAuditParam auditParam);

    void cancel(String auditUserId, FinanceUserCashAuditParam auditParam);

    void batchCancel(String auditUserId, FinanceUserCashBatchAuditParam batchParam);

    void batchAuditPass(String auditUserId, FinanceUserCashBatchAuditParam batchParam);

    void batchAuditReject(String auditUserId, FinanceUserCashBatchAuditParam batchParam);

    void pay(FinanceUserCashPayParam payParam);

    void markPaySuccess(FinanceUserCashPayParam payParam);

    void markPayFail(FinanceUserCashPayFailParam failParam);

    FinanceUserCashSummaryResult summary();

    List<FinanceWithdrawRuleSaveParam.RuleItem> listWithdrawRules();

    void saveWithdrawRules(FinanceWithdrawRuleSaveParam saveParam);

    FinanceUserCash queryEntity(Serializable id);
}
