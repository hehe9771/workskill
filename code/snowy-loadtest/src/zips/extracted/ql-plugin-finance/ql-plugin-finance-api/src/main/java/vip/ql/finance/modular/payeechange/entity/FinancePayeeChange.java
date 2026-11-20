/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.payeechange.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.util.Date;

/**
 * 收款账户变更。通过前不改正在使用的账号。
 */
@Getter
@Setter
@TableName("finance_payee_change")
public class FinancePayeeChange extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "C端用户ID")
    private Long userId;

    @Schema(description = "账户类型")
    private String payeeType;

    @Schema(description = "收款账户ID")
    private String payeeId;

    @Schema(description = "原户名")
    private String oldAccountName;

    @Schema(description = "原账号")
    private String oldAccountNo;

    @Schema(description = "原开户银行")
    private String oldBankName;

    @Schema(description = "新户名")
    private String accountName;

    @Schema(description = "新账号")
    private String accountNo;

    @Schema(description = "新开户银行")
    private String bankName;

    @Schema(description = "新开户支行")
    private String branchName;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "驳回原因")
    private String rejectReason;

    @Schema(description = "审核人")
    private String auditUser;

    @Schema(description = "审核时间")
    private Date auditTime;

    @TableField(exist = false)
    @Schema(description = "用户编号")
    private Integer cid;

    @TableField(exist = false)
    @Schema(description = "用户姓名")
    private String userName;

    @TableField(exist = false)
    @Schema(description = "手机号")
    private String phone;
}
