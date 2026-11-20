/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 会员余额转账导出行
 *
 * @author lyq
 */
@Getter
@Setter
public class MemberBalanceTransferExportRow {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("转账单号")
    private String transferNo;

    @ExcelProperty("转账类型")
    private String transferType;

    @ExcelProperty("转出方编号")
    private Integer fromCid;

    @ExcelProperty("转出方账号")
    private String fromAccount;

    @ExcelProperty("转出方昵称")
    private String fromUserName;

    @ExcelProperty("转入方编号")
    private Integer toCid;

    @ExcelProperty("转入方账号")
    private String toAccount;

    @ExcelProperty("转入方昵称")
    private String toUserName;

    @ExcelProperty("转账金额")
    private BigDecimal amount;

    @ExcelProperty("手续费")
    private BigDecimal serviceFee;

    @ExcelProperty("手续费模式")
    private String feeMode;

    @ExcelProperty("转出前余额")
    private BigDecimal fromBeforeBalance;

    @ExcelProperty("转出后余额")
    private BigDecimal fromAfterBalance;

    @ExcelProperty("转入前余额")
    private BigDecimal toBeforeBalance;

    @ExcelProperty("转入后余额")
    private BigDecimal toAfterBalance;

    @ExcelProperty("状态")
    private String status;

    @ExcelProperty("失败原因")
    private String failReason;

    @ExcelProperty("是否风控")
    private String riskFlag;

    @ExcelProperty("风控类型")
    private String riskCode;

    @ExcelProperty("风控原因")
    private String riskReason;

    @ExcelProperty("备注")
    private String remark;

    @ExcelProperty("创建时间")
    private Date createTime;

    @ExcelProperty("完成时间")
    private Date finishTime;
}
