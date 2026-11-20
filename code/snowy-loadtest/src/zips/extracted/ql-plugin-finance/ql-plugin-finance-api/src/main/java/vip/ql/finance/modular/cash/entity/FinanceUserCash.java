/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import org.dromara.core.trans.anno.Trans;
import org.dromara.core.trans.constant.TransType;
import vip.ql.common.pojo.CommonEntity;
import vip.ql.finance.modular.cash.support.FinanceCashAssetType;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户提现申请实体
 */
@Getter
@Setter
@TableName("finance_user_cash")
public class FinanceUserCash extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "C端用户ID")
    private Long userId;

    @TableField(exist = false)
    @Schema(description = "用户编号（CID）")
    private Integer cid;

    @Schema(description = "客户端IP")
    private String clientIp;

    @Schema(description = "客户端设备标识")
    private String deviceId;

    @Schema(description = "是否触发风控 Y/N")
    private String riskFlag;

    @Schema(description = "风控原因")
    private String riskReason;

    @Schema(description = "角色ID")
    private Long roleId;

    @Schema(description = "收款账户ID")
    private String payeeId;

    @Schema(description = "收款类型 bank/alipay/wechat")
    private String payeeType;

    @Schema(description = "收款银行/渠道名")
    private String payeeBankName;

    @Schema(description = "收款账号")
    private String payeeAccountNo;

    @Schema(description = "收款户名")
    private String payeeAccountName;

    @Schema(description = "提现申请编号")
    private String cashNo;

    @Schema(description = "资产类型 BALANCE/COMMISSION/REFUND_CREDIT/RECHARGE_CREDIT/CASH_EARNINGS")
    private String assetType;

    @Schema(description = "资产类型名称（兼容历史角色佣金提现）")
    public String getAssetTypeLabel() {
        return FinanceCashAssetType.label(assetType, roleId);
    }

    @Schema(description = "提现金额")
    private BigDecimal money;

    @Schema(description = "服务费")
    private BigDecimal serviceFee;

    @Schema(description = "实到金额")
    private BigDecimal actualMoney;

    @Schema(description = "实际扣款")
    private BigDecimal debitAmount;

    @Schema(description = "INCLUDED/EXTRA")
    private String feeMode;

    @Schema(description = "落单费率百分数")
    private BigDecimal feeRate;

    @Schema(description = "DEBITED直扣/FROZEN冻结")
    private String fundHold;

    @Schema(description = "客户端幂等键")
    private String clientRequestId;

    @Schema(description = "审核状态 PENDING/APPROVED/REJECTED")
    private String applyStatus;

    @Schema(description = "打款状态 WAIT/PROCESSING/COMPLETED/FAILED")
    private String payStatus;

    @Schema(description = "打款尝试序号，从1开始")
    private Integer payAttempt;

    @Schema(description = "打款通道")
    private String payChannel;

    @Schema(description = "打款通道单号")
    private String payChannelNo;

    @Schema(description = "支付宝商户转账单号，同一尝试固定")
    private String alipayOutBizNo;

    @Schema(description = "打款失败原因")
    private String payFailReason;

    @Schema(description = "打款完成时间")
    private Date payFinishTime;

    @Schema(description = "服务费流水号")
    private String serviceFeeFlowNo;

    @Schema(description = "申请时身份标签")
    private String identityTag;

    @Schema(description = "申请时省份")
    private String regionProvince;

    @Schema(description = "申请时城市")
    private String regionCity;

    @Schema(description = "审核人")
    @Trans(type = TransType.RPC, targetClassName = "vip.ql.sys.modular.user.entity.SysUser", fields = "name", alias = "auditUser", ref = "auditUserName", serviceName = "ql-web-app")
    private String auditUser;

    @Schema(description = "操作人")
    @TableField(exist = false)
    private String auditUserName;

    @Schema(description = "审核备注")
    private String auditRemark;

    @Schema(description = "账号")
    @TableField(exist = false)
    private String account;

    @Schema(description = "昵称")
    @TableField(exist = false)
    private String userName;

    @Schema(description = "身份标签名称")
    @TableField(exist = false)
    private String identityTagName;

    @Schema(description = "角色编码")
    @TableField(exist = false)
    private String roleCode;
}
