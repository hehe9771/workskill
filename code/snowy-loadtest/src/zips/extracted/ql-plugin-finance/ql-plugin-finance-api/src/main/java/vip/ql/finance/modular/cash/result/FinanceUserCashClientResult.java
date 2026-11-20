/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.finance.modular.cash.entity.FinanceUserCash;

import java.math.BigDecimal;
import java.util.Date;

/**
 * C端提现安全结果。
 */
@Getter
@Setter
public class FinanceUserCashClientResult {

    @Schema(description = "主键")
    private Long id;
    @Schema(description = "提现申请编号")
    private String cashNo;
    @Schema(description = "提现金额")
    private BigDecimal money;
    @Schema(description = "服务费")
    private BigDecimal serviceFee;
    @Schema(description = "实到金额")
    private BigDecimal actualMoney;
    @Schema(description = "审核状态")
    private String applyStatus;
    @Schema(description = "打款状态")
    private String payStatus;
    @Schema(description = "资产类型")
    private String assetType;
    @Schema(description = "收款类型")
    private String payeeType;
    @Schema(description = "收款账号")
    private String payeeAccountNo;
    @Schema(description = "收款人姓名")
    private String payeeAccountName;
    @Schema(description = "开户银行")
    private String payeeBankName;
    @Schema(description = "财务备注")
    private String auditRemark;
    @Schema(description = "申请时间")
    private Date createTime;

    public static FinanceUserCashClientResult from(FinanceUserCash source) {
        FinanceUserCashClientResult result = new FinanceUserCashClientResult();
        result.setId(source.getId());
        result.setCashNo(source.getCashNo());
        result.setMoney(source.getMoney());
        result.setServiceFee(source.getServiceFee());
        result.setActualMoney(source.getActualMoney());
        result.setApplyStatus(source.getApplyStatus());
        result.setPayStatus(source.getPayStatus());
        result.setAssetType(source.getAssetType());
        result.setPayeeType(source.getPayeeType());
        result.setPayeeAccountNo(source.getPayeeAccountNo());
        result.setPayeeAccountName(source.getPayeeAccountName());
        result.setPayeeBankName(source.getPayeeBankName());
        result.setAuditRemark(source.getAuditRemark());
        result.setCreateTime(source.getCreateTime());
        return result;
    }
}
