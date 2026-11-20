/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.roleaccount.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleFlow;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 财务角色流水C端出参
 */
@Getter
@Setter
@Schema(description = "角色门户资金流水公开信息")
public class FinanceRoleFlowClientResult {

    private Long id;
    private String scene;
    private BigDecimal amount;
    private BigDecimal beforeBalance;
    private BigDecimal afterBalance;
    private String bizType;
    private String remark;
    private Date createTime;
    private String orderNo;
    private String productName;
    private BigDecimal purchasePrice;
    private String sourceRoleName;
    private String payeeAccountName;

    /** 同一次转出/提现操作的归集流水分组键（bizId 去掉冒号后的角色ID后缀）。 */
    @Schema(description = "同一次操作的归集流水分组键")
    private String groupKey;

    public static FinanceRoleFlowClientResult from(FinanceRoleFlow source) {
        FinanceRoleFlowClientResult result = new FinanceRoleFlowClientResult();
        result.setId(source.getId());
        result.setScene(source.getScene());
        result.setAmount(source.getAmount());
        result.setBeforeBalance(source.getBeforeBalance());
        result.setAfterBalance(source.getAfterBalance());
        result.setBizType(source.getBizType());
        result.setRemark(source.getRemark());
        result.setCreateTime(source.getCreateTime());
        result.setOrderNo(source.getOrderNo());
        result.setProductName(source.getProductName());
        result.setPurchasePrice(source.getPurchasePrice());
        result.setSourceRoleName(source.getSourceRoleName());
        result.setPayeeAccountName(source.getPayeeAccountName());
        result.setGroupKey(resolveGroupKey(source.getBizId()));
        return result;
    }

    /** 归集流水 bizId 形如 "bizId:roleId"，取冒号前部分作为分组键；无冒号时原样返回。 */
    private static String resolveGroupKey(String bizId) {
        if (bizId == null) {
            return null;
        }
        int idx = bizId.indexOf(':');
        return idx > 0 ? bizId.substring(0, idx) : bizId;
    }
}
