/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户提现申请ExportRow
 */
@Getter
@Setter
public class FinanceUserCashExportRow {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("提现申请编号")
    private String cashNo;

    @ExcelProperty("账号")
    private String account;

    @ExcelProperty("用户编号")
    private Integer cid;

    @ExcelProperty("姓名")
    private String userName;

    @ExcelProperty("身份标签")
    private String identityTagName;

    @ExcelProperty("资产类型")
    private String assetTypeLabel;

    @ExcelProperty("提现金额")
    private BigDecimal money;

    @ExcelProperty("服务费")
    private BigDecimal serviceFee;

    @ExcelProperty("实到金额")
    private BigDecimal actualMoney;

    @ExcelProperty("实际扣款")
    private BigDecimal debitAmount;

    @ExcelProperty("收款类型")
    private String payeeTypeLabel;

    @ExcelProperty("收款银行/渠道名")
    private String payeeBankName;

    @ExcelProperty("收款账号")
    private String payeeAccountNo;

    @ExcelProperty("收款户名")
    private String payeeAccountName;

    @ExcelProperty("审核状态")
    private String applyStatusLabel;

    @ExcelProperty("打款状态")
    private String payStatusLabel;

    @ExcelProperty("打款通道")
    private String payChannel;

    @ExcelProperty("打款通道单号")
    private String payChannelNo;

    @ExcelProperty("打款失败原因")
    private String payFailReason;

    @ExcelProperty("打款完成时间")
    private Date payFinishTime;

    @ExcelProperty("审核人")
    private String auditUser;

    @ExcelProperty("审核备注")
    private String auditRemark;

    @ExcelProperty("申请省份")
    private String regionProvince;

    @ExcelProperty("申请城市")
    private String regionCity;

    @ExcelProperty("创建时间")
    private Date createTime;
}
