/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.roleaccount.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleAccount;

import java.math.BigDecimal;

/**
 * 角色资金账户 Mapper
 */
public interface FinanceRoleAccountMapper extends BaseMapper<FinanceRoleAccount> {

    @Select("SELECT * FROM finance_role_account WHERE role_id = #{roleId} " +
            "AND delete_flag = 'NOT_DELETE' LIMIT 1 FOR UPDATE")
    FinanceRoleAccount selectByRoleIdForUpdate(@Param("roleId") Long roleId);

    @Update("UPDATE finance_role_account SET balance = IFNULL(balance, 0) + #{amount}, " +
            "total_earned = IFNULL(total_earned, 0) + #{amount}, last_trade_time = NOW(), update_time = NOW() " +
            "WHERE role_id = #{roleId} AND delete_flag = 'NOT_DELETE'")
    int creditBalance(@Param("roleId") Long roleId, @Param("amount") BigDecimal amount);

    @Update("UPDATE finance_role_account SET balance = IFNULL(balance, 0) + #{amount}, " +
            "last_trade_time = NOW(), update_time = NOW() " +
            "WHERE role_id = #{roleId} AND delete_flag = 'NOT_DELETE'")
    int refundBalance(@Param("roleId") Long roleId, @Param("amount") BigDecimal amount);

    @Update("UPDATE finance_role_account SET balance = IFNULL(balance, 0) - #{amount}, " +
            "last_trade_time = NOW(), update_time = NOW() " +
            "WHERE role_id = #{roleId} AND delete_flag = 'NOT_DELETE' " +
            "AND IFNULL(balance, 0) >= #{amount}")
    int debitBalance(@Param("roleId") Long roleId, @Param("amount") BigDecimal amount);

    /** 冲正扣款：余额与累计收益同步回减，仅用于已入账分佣的退款冲正，不得用于提现/转出。 */
    @Update("UPDATE finance_role_account SET balance = IFNULL(balance, 0) - #{amount}, " +
            "total_earned = GREATEST(IFNULL(total_earned, 0) - #{amount}, 0), " +
            "last_trade_time = NOW(), update_time = NOW() " +
            "WHERE role_id = #{roleId} AND delete_flag = 'NOT_DELETE' " +
            "AND IFNULL(balance, 0) >= #{amount}")
    int reversalDebitBalance(@Param("roleId") Long roleId, @Param("amount") BigDecimal amount);

    @Update("UPDATE finance_role_account SET balance = IFNULL(balance, 0) + #{amount}, " +
            "subsidy_gold = IFNULL(subsidy_gold, 0) + #{amount}, " +
            "total_earned = IFNULL(total_earned, 0) + #{amount}, " +
            "last_trade_time = NOW(), update_time = NOW() " +
            "WHERE role_id = #{roleId} AND delete_flag = 'NOT_DELETE'")
    int creditSubsidyGold(@Param("roleId") Long roleId, @Param("amount") BigDecimal amount);

    @Update("UPDATE finance_role_account SET balance = IFNULL(balance, 0) - #{amount}, " +
            "subsidy_gold = IFNULL(subsidy_gold, 0) - #{amount}, " +
            "subsidy_gold_converted = IFNULL(subsidy_gold_converted, 0) + #{converted}, " +
            "last_trade_time = NOW(), update_time = NOW() " +
            "WHERE role_id = #{roleId} AND delete_flag = 'NOT_DELETE' " +
            "AND IFNULL(balance, 0) >= #{amount} AND IFNULL(subsidy_gold, 0) >= #{amount}")
    int debitSubsidyGold(@Param("roleId") Long roleId, @Param("amount") BigDecimal amount,
                         @Param("converted") BigDecimal converted);

    /** 冲正扣补贴金：余额、补贴金、累计收益同步回减，不动 subsidy_gold_converted。 */
    @Update("UPDATE finance_role_account SET balance = IFNULL(balance, 0) - #{amount}, " +
            "subsidy_gold = IFNULL(subsidy_gold, 0) - #{amount}, " +
            "total_earned = GREATEST(IFNULL(total_earned, 0) - #{amount}, 0), " +
            "last_trade_time = NOW(), update_time = NOW() " +
            "WHERE role_id = #{roleId} AND delete_flag = 'NOT_DELETE' " +
            "AND IFNULL(balance, 0) >= #{amount} AND IFNULL(subsidy_gold, 0) >= #{amount}")
    int reversalDebitSubsidyGold(@Param("roleId") Long roleId, @Param("amount") BigDecimal amount);

    @Update("UPDATE finance_role_account SET subsidy_gold = LEAST(IFNULL(subsidy_gold, 0), IFNULL(balance, 0)), " +
            "update_time = NOW() WHERE role_id = #{roleId} AND delete_flag = 'NOT_DELETE'")
    int capSubsidyGoldToBalance(@Param("roleId") Long roleId);
}
