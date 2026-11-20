/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.bankcard.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.ql.finance.modular.bankcard.entity.FinanceUserBankCard;
import vip.ql.finance.modular.bankcard.param.FinanceUserBankCardAuditParam;
import vip.ql.finance.modular.bankcard.param.FinanceUserBankCardPageParam;
import vip.ql.finance.modular.bankcard.param.FinanceUserBankCardSubmitParam;
import vip.ql.finance.modular.bankcard.result.FinanceUserBankCardClientResult;

import java.util.List;

/**
 * 用户银行卡
 */
public interface FinanceUserBankCardService {

    void submit(Long userId, FinanceUserBankCardSubmitParam param);

    /**
     * 是银行卡时处理解绑或撤回绑定申请。
     *
     * @return true 表示该 ID 是银行卡，调用方不要再按普通账户删除
     */
    boolean handleClientRemove(Long userId, String payeeId);

    /**
     * @return true 表示该 ID 是银行卡，默认标记已处理
     */
    boolean markDefaultIfBank(Long userId, String payeeId);

    List<FinanceUserBankCardClientResult> listClient(Long userId);

    Page<FinanceUserBankCard> page(FinanceUserBankCardPageParam pageParam);

    void auditPass(String auditUserId, FinanceUserBankCardAuditParam param);

    void auditReject(String auditUserId, FinanceUserBankCardAuditParam param);

    /**
     * 已绑定银行卡的变更审核通过后，才替换卡号和户名。
     */
    void applyBoundChange(Long userId, String payeeId, String accountName, String bankName, String accountNo,
                          String branchName);
}
