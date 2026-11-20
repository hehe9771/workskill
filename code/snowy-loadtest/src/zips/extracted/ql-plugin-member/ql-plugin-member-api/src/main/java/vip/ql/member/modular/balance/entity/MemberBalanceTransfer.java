/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.entity;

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
 * 会员余额转账记录
 */
@Getter
@Setter
@TableName("member_balance_transfer")
public class MemberBalanceTransfer extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "转账单号")
    private String transferNo;

    @Schema(description = "客户端幂等键")
    private String clientRequestId;

    @Schema(description = "客户端IP")
    private String clientIp;

    @Schema(description = "客户端设备标识")
    private String deviceId;

    @Schema(description = "转出用户ID")
    private Long fromUserId;

    @Schema(description = "转出角色ID")
    private Long fromRoleId;

    @Schema(description = "转入用户ID")
    private Long toUserId;

    @Schema(description = "转入角色ID")
    private Long toRoleId;

    @Schema(description = "关系 DOWNLINE/UPLINE")
    private String relationType;

    @Schema(description = "转账金额")
    private BigDecimal amount;

    @Schema(description = "手续费")
    private BigDecimal serviceFee;

    @Schema(description = "手续费模式 RATE/FIXED")
    private String feeMode;

    @Schema(description = "转账类型 BALANCE/COMMISSION/REFUND_FUND")
    private String transferType;

    @TableField(exist = false)
    @Schema(description = "实际到账金额")
    private BigDecimal arriveAmount;

    @Schema(description = "退款金兑换汇率")
    private BigDecimal exchangeRate;

    @Schema(description = "退款金兑换精度")
    private Integer exchangeScale;

    @Schema(description = "转出前余额")
    private BigDecimal fromBeforeBalance;

    @Schema(description = "转出后余额")
    private BigDecimal fromAfterBalance;

    @Schema(description = "转入前余额")
    private BigDecimal toBeforeBalance;

    @Schema(description = "转入后余额")
    private BigDecimal toAfterBalance;

    @Schema(description = "状态 PENDING/PROCESSING/SUCCESS/REFUNDED/RISK_REJECTED")
    private String status;

    @Schema(description = "重试次数")
    private Integer retryCount;

    @Schema(description = "下次重试时间")
    private Date nextRetryAt;

    @Schema(description = "失败原因")
    private String failReason;

    @Schema(description = "认领处理时间")
    private Date processTime;

    @Schema(description = "完成时间")
    private Date finishTime;

    @Schema(description = "是否触发风控 Y/N")
    private String riskFlag;

    @Schema(description = "风控类型 R1-R5")
    private String riskCode;

    @Schema(description = "风控原因")
    private String riskReason;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "转出账号")
    @TableField(exist = false)
    private String fromAccount;

    @Schema(description = "转出用户编号")
    @TableField(exist = false)
    private Integer fromCid;

    @Schema(description = "转出昵称")
    @TableField(exist = false)
    private String fromUserName;

    @Schema(description = "转入账号")
    @TableField(exist = false)
    private String toAccount;

    @Schema(description = "转入用户编号")
    @TableField(exist = false)
    private Integer toCid;

    @Schema(description = "转入昵称")
    @TableField(exist = false)
    private String toUserName;
}
