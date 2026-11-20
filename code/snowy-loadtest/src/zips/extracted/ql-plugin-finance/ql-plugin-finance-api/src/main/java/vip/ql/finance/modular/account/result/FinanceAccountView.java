/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.account.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 财务账户视图
 */
@Getter
@Setter
public class FinanceAccountView {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户编号（CID）")
    private Integer cid;

    @Schema(description = "账号")
    private String account;

    @Schema(description = "姓名")
    private String userName;

    @Schema(description = "身份标签")
    private String identityTag;

    @Schema(description = "身份名称")
    private String identityTagName;

    @Schema(description = "省份")
    private String regionProvince;

    @Schema(description = "城市")
    private String regionCity;

    @Schema(description = "待入账")
    private BigDecimal pendingAmount;

    @Schema(description = "已入账")
    private BigDecimal settledAmount;

    @Schema(description = "佣金（已入账，不含待入账）")
    private BigDecimal commissionAmount;

    @Schema(description = "余额")
    private BigDecimal balance;

    @Schema(description = "已提现")
    private BigDecimal withdrawnAmount;

    @Schema(description = "冻结")
    private BigDecimal frozenAmount;

    @Schema(description = "欠款")
    private BigDecimal debtAmount;

    @Schema(description = "角色账户可用佣金余额合计")
    private BigDecimal commissionBalance;

    @Schema(description = "用户状态")
    private String userStatus;

    @Schema(description = "创建时间")
    private Date createTime;
}
