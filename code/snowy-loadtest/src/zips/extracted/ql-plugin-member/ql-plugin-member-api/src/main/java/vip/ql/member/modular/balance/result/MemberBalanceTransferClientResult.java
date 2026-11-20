/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.member.api.result.MemberBalanceTransferView;
import vip.ql.member.modular.balance.entity.MemberBalanceTransfer;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

/**
 * C端余额转账安全结果。
 */
@Getter
@Setter
public class MemberBalanceTransferClientResult {

    @Schema(description = "主键")
    private Long id;
    @Schema(description = "转账单号")
    private String transferNo;
    @Schema(description = "方向 OUT/IN")
    private String direction;
    @Schema(description = "转账金额")
    private BigDecimal amount;
    @Schema(description = "手续费")
    private BigDecimal serviceFee;
    @Schema(description = "到账金额")
    private BigDecimal arriveAmount;
    @Schema(description = "变动前余额")
    private BigDecimal beforeBalance;
    @Schema(description = "变动后余额")
    private BigDecimal afterBalance;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "创建时间")
    private Date createTime;

    public static MemberBalanceTransferClientResult from(MemberBalanceTransfer source, Long currentUserId) {
        BigDecimal arriveAmount = source.getArriveAmount();
        if (arriveAmount == null
                && "EXCHANGE".equals(source.getFeeMode())
                && source.getAmount() != null
                && source.getExchangeRate() != null
                && source.getExchangeScale() != null) {
            arriveAmount = source.getAmount().multiply(source.getExchangeRate())
                    .setScale(source.getExchangeScale(), RoundingMode.DOWN);
        }
        return from(source.getFromUserId(), source.getId(), source.getTransferNo(), source.getAmount(),
                source.getServiceFee(), arriveAmount, source.getFromBeforeBalance(),
                source.getToBeforeBalance(), source.getFromAfterBalance(), source.getToAfterBalance(),
                source.getStatus(), source.getRemark(), source.getCreateTime(), currentUserId);
    }

    public static MemberBalanceTransferClientResult from(MemberBalanceTransferView source, Long currentUserId) {
        return from(source.getFromUserId(), source.getId(), source.getTransferNo(), source.getAmount(),
                source.getServiceFee(), source.getArriveAmount(), source.getFromBeforeBalance(),
                source.getToBeforeBalance(), source.getFromAfterBalance(), source.getToAfterBalance(),
                source.getStatus(), source.getRemark(), source.getCreateTime(), currentUserId);
    }

    private static MemberBalanceTransferClientResult from(Long fromUserId, Long id, String transferNo, BigDecimal amount,
            BigDecimal serviceFee, BigDecimal arriveAmount, BigDecimal fromBeforeBalance, BigDecimal toBeforeBalance,
            BigDecimal fromAfterBalance, BigDecimal toAfterBalance, String status, String remark, Date createTime,
            Long currentUserId) {
        boolean outgoing = java.util.Objects.equals(currentUserId, fromUserId);
        MemberBalanceTransferClientResult result = new MemberBalanceTransferClientResult();
        result.setId(id);
        result.setTransferNo(transferNo);
        result.setDirection(outgoing ? "OUT" : "IN");
        result.setAmount(amount);
        result.setServiceFee(serviceFee);
        result.setArriveAmount(arriveAmount != null
                ? arriveAmount
                : amount == null || serviceFee == null
                ? amount
                : amount.subtract(serviceFee));
        result.setBeforeBalance(outgoing ? fromBeforeBalance : toBeforeBalance);
        result.setAfterBalance(outgoing ? fromAfterBalance : toAfterBalance);
        result.setStatus(status);
        result.setRemark(remark);
        result.setCreateTime(createTime);
        return result;
    }
}
