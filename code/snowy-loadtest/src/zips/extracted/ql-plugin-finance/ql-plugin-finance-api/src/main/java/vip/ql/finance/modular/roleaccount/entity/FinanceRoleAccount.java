/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.roleaccount.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 角色资金账户
 */
@Getter
@Setter
@TableName("finance_role_account")
public class FinanceRoleAccount extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "用户ID")
    private Long userId;

    @TableField(exist = false)
    @Schema(description = "用户编号（CID）")
    private Integer cid;

    @Schema(description = "角色ID")
    private Long roleId;

    @Schema(description = "角色编码")
    private String beneficiaryCode;

    @Schema(description = "层级分类")
    private String roleCategory;

    @Schema(description = "可用余额")
    private BigDecimal balance;

    @Schema(description = "冻结余额")
    private BigDecimal frozenBalance;

    @Schema(description = "补贴金可用，仅签到佣金")
    private BigDecimal subsidyGold;

    @Schema(description = "补贴金冻结")
    private BigDecimal subsidyGoldFrozen;

    @Schema(description = "补贴金已转出")
    private BigDecimal subsidyGoldConverted;

    @Schema(description = "历史场景6是否已划入补贴金 Y/N")
    private String subsidyMigrated;

    @Schema(description = "累计收入")
    private BigDecimal totalEarned;

    @Schema(description = "状态 NORMAL/FROZEN")
    private String status;

    @Schema(description = "最后交易时间")
    private Date lastTradeTime;
}
