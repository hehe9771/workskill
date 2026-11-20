/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.common.consts.FeignConstant;
import vip.ql.finance.modular.cash.entity.FinanceUserCash;
import vip.ql.finance.modular.cash.result.FinanceUserCashUserPageResult;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleAccount;
import vip.ql.finance.modular.rule.result.FinanceRiskRulesResult;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.finance.modular.rule.result.FinanceTransferLimitRulesResult;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

@FeignClient(name = FeignConstant.BIZ_APP, contextId = "FinanceMemberSupportFeign", primary = false)
public interface FinanceMemberSupportFeign {

    @PostMapping("/feign/finance/memberSupport/getTransferFeeRules")
    FinanceTransferFeeRulesResult getTransferFeeRules();

    @PostMapping("/feign/finance/memberSupport/getTransferLimitRules")
    FinanceTransferLimitRulesResult getTransferLimitRules();

    @PostMapping("/feign/finance/memberSupport/getRiskRules")
    FinanceRiskRulesResult getRiskRules();

    @PostMapping("/feign/finance/memberSupport/requireOwnedActiveRole")
    BizRole requireOwnedActiveRole(@RequestParam("loginUserId") Long loginUserId,
                                   @RequestParam(value = "fromRoleId", required = false) Long fromRoleId);

    @PostMapping("/feign/finance/memberSupport/getByRoleId")
    FinanceRoleAccount getByRoleId(@RequestParam("roleId") Long roleId);

    @PostMapping("/feign/finance/memberSupport/ensureAccount")
    FinanceRoleAccount ensureAccount(@RequestBody BizRole role);

    @PostMapping("/feign/finance/memberSupport/lockByRoleId")
    FinanceRoleAccount lockByRoleId(@RequestParam("roleId") Long roleId);

    @PostMapping("/feign/finance/memberSupport/debit")
    void debit(@RequestParam("roleId") Long roleId,
               @RequestParam("amount") BigDecimal amount,
               @RequestParam(value = "scene", required = false) String scene,
               @RequestParam(value = "bizType", required = false) String bizType,
               @RequestParam(value = "bizId", required = false) String bizId,
               @RequestParam(value = "remark", required = false) String remark);

    @PostMapping("/feign/finance/memberSupport/credit")
    void credit(@RequestParam("roleId") Long roleId,
                @RequestParam("amount") BigDecimal amount,
                @RequestParam(value = "scene", required = false) String scene,
                @RequestParam(value = "bizType", required = false) String bizType,
                @RequestParam(value = "bizId", required = false) String bizId,
                @RequestParam(value = "remark", required = false) String remark);

    @PostMapping("/feign/finance/memberSupport/creditIfAbsent")
    boolean creditIfAbsent(@RequestParam("roleId") Long roleId,
                           @RequestParam("amount") BigDecimal amount,
                           @RequestParam(value = "scene", required = false) String scene,
                           @RequestParam(value = "bizType", required = false) String bizType,
                           @RequestParam(value = "bizId", required = false) String bizId,
                           @RequestParam(value = "remark", required = false) String remark);

    @PostMapping("/feign/finance/memberSupport/collectBizRole")
    void collectBizRole(@RequestBody BizRole role);

    @PostMapping("/feign/finance/memberSupport/triggerAlert")
    void triggerAlert(@RequestParam(value = "sourceType", required = false) String sourceType,
                      @RequestParam("sourceId") Long sourceId,
                      @RequestParam("userId") Long userId,
                      @RequestParam(value = "level", required = false) String level,
                      @RequestParam(value = "title", required = false) String title,
                      @RequestParam(value = "ruleCode", required = false) String ruleCode);

    @PostMapping("/feign/finance/memberSupport/sumUnpaidByUser")
    Map<Long, BigDecimal> sumUnpaidByUser(@RequestBody List<Long> userIds);

    @PostMapping("/feign/finance/memberSupport/listAccountsByUserIds")
    List<FinanceRoleAccount> listAccountsByUserIds(@RequestBody List<Long> userIds);

    @PostMapping("/feign/finance/memberSupport/settleDetail")
    void settleDetail(@RequestParam("detailId") Long detailId,
                      @RequestParam(value = "remark", required = false) String remark,
                      @RequestParam("fromRetry") boolean fromRetry);

    @PostMapping("/feign/finance/memberSupport/listUserCashByClientIpSince")
    List<FinanceUserCash> listUserCashByClientIpSince(@RequestParam(value = "clientIp", required = false) String clientIp,
                                                      @RequestParam(value = "since", required = false) Date since);

    @PostMapping("/feign/finance/memberSupport/getRefundFundRules")
    vip.ql.finance.modular.rule.result.FinanceRefundFundRulesResult getRefundFundRules();

    @PostMapping("/feign/finance/memberSupport/sumCompletedWithdraw")
    BigDecimal sumCompletedWithdraw(@RequestParam("userId") Long userId);

    @PostMapping("/feign/finance/memberSupport/pageUserCash")
    FinanceUserCashUserPageResult pageUserCash(@RequestParam("userId") Long userId,
                                               @RequestParam("current") long current,
                                               @RequestParam("size") long size,
                                               @RequestParam(value = "assetType", required = false) String assetType,
                                               @RequestParam(value = "applyStatus", required = false) String applyStatus,
                                               @RequestParam(value = "payStatus", required = false) String payStatus,
                                               @RequestParam(value = "createTimeStart", required = false) String createTimeStart,
                                               @RequestParam(value = "createTimeEnd", required = false) String createTimeEnd);
}
