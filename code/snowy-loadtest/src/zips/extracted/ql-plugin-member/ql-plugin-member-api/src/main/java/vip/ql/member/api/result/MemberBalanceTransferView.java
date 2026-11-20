/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.result;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
public class MemberBalanceTransferView {
    private Long id;
    private String tenantId;
    private String transferNo;
    private String clientRequestId;
    private String clientIp;
    private String deviceId;
    private Long fromUserId;
    private Long fromRoleId;
    private Long toUserId;
    private Long toRoleId;
    private String relationType;
    private BigDecimal amount;
    private BigDecimal serviceFee;
    private String feeMode;
    private String transferType;
    private BigDecimal arriveAmount;
    private BigDecimal fromBeforeBalance;
    private BigDecimal fromAfterBalance;
    private BigDecimal toBeforeBalance;
    private BigDecimal toAfterBalance;
    private String status;
    private Integer retryCount;
    private Date nextRetryAt;
    private String failReason;
    private Date processTime;
    private Date finishTime;
    private String riskFlag;
    private String riskCode;
    private String riskReason;
    private String remark;
    private String fromAccount;
    private Integer fromCid;
    private String fromUserName;
    private String toAccount;
    private Integer toCid;
    private String toUserName;
    private Date createTime;
    private Date updateTime;
}
