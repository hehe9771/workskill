/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.packagesign.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 会员首单订单签到
 */
@Getter
@Setter
@TableName("member_first_order_sign")
public class MemberFirstOrderSign extends CommonEntity {

    @TableId
    private Long id;
    private String tenantId;
    private Long userId;
    private Long orderId;
    private Long productId;
    private Integer totalSignTimes;
    private Integer signedTimes;
    private BigDecimal totalBalanceAmount;
    private BigDecimal grantedBalance;
    /** 源库未抽金额，对应 jjjshop_first_order.unsettle_price */
    private BigDecimal unsettlePrice;
    /** 源库已结算金额。首单取 settle_price，抽奖单取 lottery_price */
    private BigDecimal settlePrice;
    private BigDecimal totalVoucherAmount;
    private BigDecimal grantedVoucher;
    private String status;
    private Integer experienceSeq;
    private Integer signTimesSnapshot;
    private Integer dailySignTimesSnapshot;
    private Integer subsidyRatioSnapshot;
    private String lotteryAccount;
    private String fallbackAccount;
    private String actualAccount;
    /** 命中档位 PROVIDER/LEADER/MEMBER */
    private String matchedRole;
    private BigDecimal unitPayAmount;
    private String ruleSource;
    private String identityTagSnapshot;
    private BigDecimal grantedSubsidy;
    private BigDecimal grantedCommission;
}
