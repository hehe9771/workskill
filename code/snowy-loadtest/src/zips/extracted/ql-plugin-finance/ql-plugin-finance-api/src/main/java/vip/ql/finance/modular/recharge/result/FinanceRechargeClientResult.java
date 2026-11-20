/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recharge.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.finance.modular.recharge.entity.FinanceRechargeOrder;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 财务充值C端出参
 */
@Getter
@Setter
@Schema(description = "C端充值单公开信息")
public class FinanceRechargeClientResult {

    private Long id;
    private String orderNo;
    private BigDecimal amount;
    private String payStatus;
    private Date createTime;

    public static FinanceRechargeClientResult from(FinanceRechargeOrder source) {
        FinanceRechargeClientResult result = new FinanceRechargeClientResult();
        result.setId(source.getId());
        result.setOrderNo(source.getOrderNo());
        result.setAmount(source.getAmount());
        result.setPayStatus(source.getPayStatus());
        result.setCreateTime(source.getCreateTime());
        return result;
    }
}
