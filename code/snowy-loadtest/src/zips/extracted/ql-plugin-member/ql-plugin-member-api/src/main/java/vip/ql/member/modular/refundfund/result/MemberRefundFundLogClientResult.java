/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.refundfund.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.member.modular.refundfund.entity.MemberRefundFundLog;

import java.math.BigDecimal;
import java.util.Date;

/**
 * C端退款金流水结果。
 */
@Getter
@Setter
public class MemberRefundFundLogClientResult {

    @Schema(description = "主键")
    private Long id;
    @Schema(description = "创建时间")
    private Date createTime;
    @Schema(description = "变动金额")
    private BigDecimal amount;
    @Schema(description = "变动后退款金")
    private BigDecimal afterBalance;
    @Schema(description = "场景")
    private String scene;
    @Schema(description = "订单号")
    private String orderNo;
    @Schema(description = "备注")
    private String remark;

    public static MemberRefundFundLogClientResult from(MemberRefundFundLog source) {
        MemberRefundFundLogClientResult result = new MemberRefundFundLogClientResult();
        result.setId(source.getId());
        result.setCreateTime(source.getCreateTime());
        result.setAmount(source.getAmount());
        result.setAfterBalance(source.getAfterRefundCredit());
        result.setScene(source.getScene());
        result.setOrderNo(source.getOrderNo());
        result.setRemark(source.getRemark());
        return result;
    }
}
