/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.account.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 财务账户导出行
 * @author lyq
 */
@Getter
@Setter
public class FinanceAccountExportRow {

    @ExcelProperty("用户ID")
    private Long userId;

    @ExcelProperty("用户编号")
    private Integer cid;

    @ExcelProperty("账号")
    private String account;

    @ExcelProperty("姓名")
    private String userName;

    @ExcelProperty("身份")
    private String identityTagName;

    @ExcelProperty("省份")
    private String regionProvince;

    @ExcelProperty("城市")
    private String regionCity;

    @ExcelProperty("待入账")
    private BigDecimal pendingAmount;

    @ExcelProperty("已入账")
    private BigDecimal settledAmount;

    @ExcelProperty("累计佣金")
    private BigDecimal commissionAmount;

    @ExcelProperty("佣金余额")
    private BigDecimal commissionBalance;

    @ExcelProperty("用户余额")
    private BigDecimal balance;

    @ExcelProperty("已提现")
    private BigDecimal withdrawnAmount;

    @ExcelProperty("冻结")
    private BigDecimal frozenAmount;

    @ExcelProperty("欠款")
    private BigDecimal debtAmount;

    @ExcelProperty("状态")
    private String userStatus;

    @ExcelProperty("创建日期")
    private Date createTime;
}
