/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 会员详情里的一笔提现
 */
@Getter
@Setter
public class MemberUserCashItemResult {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "申请时间")
    private Date createTime;

    @Schema(description = "申请编号")
    private String cashNo;

    @Schema(description = "资产类型")
    private String assetType;

    @Schema(description = "角色ID。历史佣金提现可能只写了角色，资产类型仍是余额")
    private Long roleId;

    @Schema(description = "资产类型名称。余额与佣金分开显示")
    private String assetTypeLabel;

    @Schema(description = "提现金额")
    private BigDecimal money;

    @Schema(description = "服务费")
    private BigDecimal serviceFee;

    @Schema(description = "实到金额")
    private BigDecimal actualMoney;

    @Schema(description = "收款类型")
    private String payeeType;

    @Schema(description = "开户银行")
    private String payeeBankName;

    @Schema(description = "收款账号")
    private String payeeAccountNo;

    @Schema(description = "收款户名")
    private String payeeAccountName;

    @Schema(description = "审核状态")
    private String applyStatus;

    @Schema(description = "打款状态")
    private String payStatus;
}
