/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import vip.ql.member.modular.user.entity.MemberUserExt;

import java.math.BigDecimal;

/**
 * 会员扩展Mapper接口
 */
public interface MemberUserExtMapper extends BaseMapper<MemberUserExt> {

    @Select("SELECT * FROM member_user_ext WHERE id = #{userId} " +
            "AND delete_flag = 'NOT_DELETE' LIMIT 1 FOR UPDATE")
    MemberUserExt selectByIdForUpdate(@Param("userId") Long userId);

    @Update("UPDATE member_user_ext SET balance = IFNULL(balance, 0) - #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE' AND IFNULL(balance, 0) >= #{amount}")
    int debitBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET balance = IFNULL(balance, 0) + #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE'")
    int creditBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET balance = IFNULL(balance,0) - #{amount}, " +
            "balance_frozen = IFNULL(balance_frozen,0) + #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE' AND IFNULL(balance,0) >= #{amount}")
    int freezeBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET balance = IFNULL(balance,0) + #{amount}, " +
            "balance_frozen = IFNULL(balance_frozen,0) - #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE' AND IFNULL(balance_frozen,0) >= #{amount}")
    int unfreezeBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET balance_frozen = IFNULL(balance_frozen,0) - #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE' AND IFNULL(balance_frozen,0) >= #{amount}")
    int confirmFrozenBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET voucher_balance = IFNULL(voucher_balance, 0) + #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE'")
    int creditVoucherBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET voucher_balance = IFNULL(voucher_balance, 0) - #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE' AND IFNULL(voucher_balance, 0) >= #{amount}")
    int debitVoucherBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET voucher_balance = IFNULL(voucher_balance,0) - #{amount}, " +
            "voucher_frozen = IFNULL(voucher_frozen,0) + #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE' AND IFNULL(voucher_balance,0) >= #{amount}")
    int freezeVoucherBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET voucher_balance = IFNULL(voucher_balance,0) + #{amount}, " +
            "voucher_frozen = IFNULL(voucher_frozen,0) - #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE' AND IFNULL(voucher_frozen,0) >= #{amount}")
    int unfreezeVoucherBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET voucher_frozen = IFNULL(voucher_frozen,0) - #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE' AND IFNULL(voucher_frozen,0) >= #{amount}")
    int confirmFrozenVoucher(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET subsidy_balance = IFNULL(subsidy_balance, 0) + #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE'")
    int creditSubsidyBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET subsidy_balance = IFNULL(subsidy_balance, 0) - #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE' AND IFNULL(subsidy_balance, 0) >= #{amount}")
    int debitSubsidyBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET subsidy_balance = IFNULL(subsidy_balance,0) - #{amount}, " +
            "subsidy_frozen = IFNULL(subsidy_frozen,0) + #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE' AND IFNULL(subsidy_balance,0) >= #{amount}")
    int freezeSubsidyBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET subsidy_balance = IFNULL(subsidy_balance,0) + #{amount}, " +
            "subsidy_frozen = IFNULL(subsidy_frozen,0) - #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE' AND IFNULL(subsidy_frozen,0) >= #{amount}")
    int unfreezeSubsidyBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET subsidy_frozen = IFNULL(subsidy_frozen,0) - #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE' AND IFNULL(subsidy_frozen,0) >= #{amount}")
    int confirmFrozenSubsidy(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET health_voucher_balance = IFNULL(health_voucher_balance, 0) + #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE'")
    int creditHealthVoucherBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET health_voucher_balance = IFNULL(health_voucher_balance, 0) - #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE' AND IFNULL(health_voucher_balance, 0) >= #{amount}")
    int debitHealthVoucherBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET points = IFNULL(points, 0) + #{change}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE' AND IFNULL(points, 0) + #{change} >= 0")
    int adjustPoints(@Param("userId") Long userId, @Param("change") int change);

    @Update("UPDATE member_user_ext SET commission_amount=IFNULL(commission_amount,0)+#{amount},update_time=NOW() " +
            "WHERE id=#{userId} AND delete_flag='NOT_DELETE'")
    int creditCommission(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET refund_credit = IFNULL(refund_credit, 0) + #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE'")
    int creditRefundCredit(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET refund_credit = IFNULL(refund_credit, 0) - #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE' AND IFNULL(refund_credit, 0) >= #{amount}")
    int debitRefundCredit(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET refund_credit = IFNULL(refund_credit,0) - #{amount}, " +
            "refund_credit_frozen = IFNULL(refund_credit_frozen,0) + #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE' AND IFNULL(refund_credit,0) >= #{amount}")
    int freezeRefundCredit(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET refund_credit = IFNULL(refund_credit,0) + #{amount}, " +
            "refund_credit_frozen = IFNULL(refund_credit_frozen,0) - #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE' AND IFNULL(refund_credit_frozen,0) >= #{amount}")
    int unfreezeRefundCredit(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET refund_credit_frozen = IFNULL(refund_credit_frozen,0) - #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE' AND IFNULL(refund_credit_frozen,0) >= #{amount}")
    int confirmFrozenRefundCredit(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET recharge_credit = IFNULL(recharge_credit, 0) + #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE'")
    int creditRechargeCredit(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET recharge_credit = IFNULL(recharge_credit, 0) - #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE' AND IFNULL(recharge_credit, 0) >= #{amount}")
    int debitRechargeCredit(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET recharge_credit = IFNULL(recharge_credit,0) - #{amount}, " +
            "recharge_credit_frozen = IFNULL(recharge_credit_frozen,0) + #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE' AND IFNULL(recharge_credit,0) >= #{amount}")
    int freezeRechargeCredit(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET recharge_credit = IFNULL(recharge_credit,0) + #{amount}, " +
            "recharge_credit_frozen = IFNULL(recharge_credit_frozen,0) - #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE' AND IFNULL(recharge_credit_frozen,0) >= #{amount}")
    int unfreezeRechargeCredit(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE member_user_ext SET recharge_credit_frozen = IFNULL(recharge_credit_frozen,0) - #{amount}, update_time = NOW() " +
            "WHERE id = #{userId} AND delete_flag = 'NOT_DELETE' AND IFNULL(recharge_credit_frozen,0) >= #{amount}")
    int confirmFrozenRechargeCredit(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

}
