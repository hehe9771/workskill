/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import vip.ql.finance.modular.currency.entity.FinanceUserCurrencyAccount;

import java.math.BigDecimal;

/**
 * 财务用户CurrencyAccount数据访问
 */
public interface FinanceUserCurrencyAccountMapper extends BaseMapper<FinanceUserCurrencyAccount> {

    @Select("SELECT * FROM finance_user_currency_account WHERE user_id = #{userId} " +
            "AND currency_code = #{currencyCode} AND delete_flag = 'NOT_DELETE' LIMIT 1 FOR UPDATE")
    FinanceUserCurrencyAccount selectForUpdate(@Param("userId") Long userId,
                                               @Param("currencyCode") String currencyCode);

    @Update("UPDATE finance_user_currency_account " +
            "SET balance = IFNULL(balance, 0) + #{changeAmount}, last_trade_time = NOW(), update_time = NOW() " +
            "WHERE id = #{id} AND delete_flag = 'NOT_DELETE' AND status = 'NORMAL' " +
            "AND (#{allowOverdraft} = TRUE OR IFNULL(balance, 0) + #{changeAmount} >= 0)")
    int changeBalance(@Param("id") Long id, @Param("changeAmount") BigDecimal changeAmount,
                      @Param("allowOverdraft") boolean allowOverdraft);

    @Update("UPDATE finance_user_currency_account " +
            "SET balance = IFNULL(balance,0) - #{amount}, frozen_balance = IFNULL(frozen_balance,0) + #{amount}, " +
            "last_trade_time = NOW(), update_time = NOW() " +
            "WHERE id = #{id} AND delete_flag = 'NOT_DELETE' AND status = 'NORMAL' " +
            "AND IFNULL(balance,0) >= #{amount}")
    int freezeBalance(@Param("id") Long id, @Param("amount") BigDecimal amount);

    @Update("UPDATE finance_user_currency_account " +
            "SET balance = IFNULL(balance,0) + #{amount}, frozen_balance = IFNULL(frozen_balance,0) - #{amount}, " +
            "last_trade_time = NOW(), update_time = NOW() " +
            "WHERE id = #{id} AND delete_flag = 'NOT_DELETE' AND status = 'NORMAL' " +
            "AND IFNULL(frozen_balance,0) >= #{amount}")
    int unfreezeBalance(@Param("id") Long id, @Param("amount") BigDecimal amount);

    @Update("UPDATE finance_user_currency_account " +
            "SET frozen_balance = IFNULL(frozen_balance,0) - #{amount}, last_trade_time = NOW(), update_time = NOW() " +
            "WHERE id = #{id} AND delete_flag = 'NOT_DELETE' AND status = 'NORMAL' " +
            "AND IFNULL(frozen_balance,0) >= #{amount}")
    int confirmFrozenBalance(@Param("id") Long id, @Param("amount") BigDecimal amount);
}
