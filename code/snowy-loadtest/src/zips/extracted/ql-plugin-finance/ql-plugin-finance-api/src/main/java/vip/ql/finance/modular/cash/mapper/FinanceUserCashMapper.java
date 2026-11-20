/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import vip.ql.finance.modular.cash.entity.FinanceUserCash;
import vip.ql.finance.modular.cash.result.FinanceUserCashSummaryResult;

import java.math.BigDecimal;

/**
 * 用户提现申请Mapper
 */
public interface FinanceUserCashMapper extends BaseMapper<FinanceUserCash> {

    FinanceUserCashSummaryResult selectSummary(@Param("todayStart") String todayStart,
                                               @Param("todayEnd") String todayEnd,
                                               @Param("monthStart") String monthStart,
                                               @Param("monthEnd") String monthEnd);

    BigDecimal selectMemberBalanceForUpdate(@Param("userId") Long userId);

    int decreaseMemberBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    int increaseMemberBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    int approvePending(@Param("id") Long id, @Param("auditUser") String auditUser,
                       @Param("auditRemark") String auditRemark);

    int rejectPending(@Param("id") Long id, @Param("auditUser") String auditUser,
                      @Param("auditRemark") String auditRemark);

    int cancelPending(@Param("id") Long id, @Param("auditUser") String auditUser,
                      @Param("auditRemark") String auditRemark);

    int transitionToPayProcessing(@Param("id") Long id, @Param("expectedPayStatus") String expectedPayStatus,
                                  @Param("payChannel") String payChannel,
                                  @Param("payChannelNo") String payChannelNo,
                                  @Param("serviceFeeFlowNo") String serviceFeeFlowNo,
                                  @Param("incrementAttempt") boolean incrementAttempt);

    int updateProcessingPayInfo(@Param("id") Long id, @Param("payChannel") String payChannel,
                                @Param("payChannelNo") String payChannelNo,
                                @Param("serviceFeeFlowNo") String serviceFeeFlowNo);

    int completePay(@Param("id") Long id, @Param("payChannel") String payChannel,
                    @Param("payChannelNo") String payChannelNo,
                    @Param("serviceFeeFlowNo") String serviceFeeFlowNo);

    int failPay(@Param("id") Long id, @Param("payFailReason") String payFailReason);

    int bindAlipayOutBizNo(@Param("id") Long id, @Param("outBizNo") String outBizNo);
}
