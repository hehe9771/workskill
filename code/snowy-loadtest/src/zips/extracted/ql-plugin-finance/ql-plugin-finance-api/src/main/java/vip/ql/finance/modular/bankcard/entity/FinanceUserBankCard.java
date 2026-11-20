/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.bankcard.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.util.Date;

/**
 * 用户银行卡
 */
@Getter
@Setter
@TableName("finance_user_bank_card")
public class FinanceUserBankCard extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "C端用户ID")
    private Long userId;

    @Schema(description = "收款账户ID")
    private String payeeId;

    @Schema(description = "持卡人")
    private String accountName;

    @Schema(description = "开户银行")
    private String bankName;

    @Schema(description = "银行卡号")
    private String cardNo;

    @Schema(description = "开户支行")
    private String branchName;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "是否默认 Y/N")
    private String isDefault;

    @Schema(description = "驳回原因")
    private String rejectReason;

    @Schema(description = "审核人")
    private String auditUser;

    @Schema(description = "审核时间")
    private Date auditTime;

    @Schema(description = "最近提交时间")
    private Date submitTime;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    @Schema(description = "占用中的卡号")
    private String lockCardNo;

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
