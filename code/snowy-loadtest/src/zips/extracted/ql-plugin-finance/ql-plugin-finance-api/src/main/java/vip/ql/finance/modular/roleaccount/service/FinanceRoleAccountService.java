/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.roleaccount.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleAccount;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleFlow;
import vip.ql.finance.modular.roleaccount.param.FinanceRoleFlowPageParam;
import vip.ql.finance.modular.roleaccount.result.FinanceRoleAccountSummaryResult;

import java.math.BigDecimal;

/**
 * 角色资金账户 Service
 * @author lyq
 */
public interface FinanceRoleAccountService extends IService<FinanceRoleAccount> {

    FinanceRoleAccount ensureAccount(BizRole role);

    FinanceRoleAccountSummaryResult summary(Long roleId);

    FinanceRoleAccount getByRoleId(Long roleId);

    void credit(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark);

    /**
     * 按 bizType+bizId 幂等入账：已存在同业务流水则不加款，返回 false；否则入账返回 true。
     */
    boolean creditIfAbsent(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark);

    /**
     * 仅退回余额（不增加 totalEarned）。用于提现拒绝、打款失败等「原路退回」，避免总收入虚增。
     */
    void refundBalance(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark);

    void debit(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark);

    /** 签到佣金同时进入可提现余额和补贴金。流水 legacy_scene=6。已有同业务键则不加，返回 false。 */
    boolean creditSubsidyGoldIfAbsent(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark);

    /** 从补贴金扣回，不计入已转出。 */
    void debitSubsidyGold(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark);

    /** 冲正扣款：余额与累计收益同步回减。仅供已入账分佣的退款冲正使用。 */
    void debitReversal(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark);

    /** 冲正扣补贴金：余额、补贴金、累计收益同步回减。仅供签到/抽奖佣金退款冲正使用。 */
    void debitSubsidyGoldReversal(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark);

    /** 补贴金转出，扣可用并计入已转出。 */
    void convertSubsidyGold(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark);

    Page<FinanceRoleFlow> flowPage(Long roleId, FinanceRoleFlowPageParam pageParam);

    /** 多个角色账户流水按时间倒序分页，供服务商总明细一次查出。 */
    Page<FinanceRoleFlow> flowPageByRoleIds(java.util.List<Long> roleIds, FinanceRoleFlowPageParam pageParam);

    /** 用户下各角色佣金账户列表（按角色隔离） */
    java.util.List<FinanceRoleAccountSummaryResult> listSummaryByUserId(Long userId);

    /** 是否已存在指定业务流水（幂等探测） */
    boolean existsFlow(String bizType, String bizId);
}
