/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recharge.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 余额充值单ExportRow
 */
@Getter
@Setter
public class FinanceRechargeOrderExportRow {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("充值单号")
    private String orderNo;

    @ExcelProperty("支付商户单号")
    private String payTradeNo;

    @ExcelProperty("用户编号")
    private Integer cid;

    @ExcelProperty("姓名")
    private String userName;

    @ExcelProperty("充值金额")
    private BigDecimal amount;

    @ExcelProperty("资产类型")
    private String assetTypeLabel;

    @ExcelProperty("方向")
    private String directionLabel;

    @ExcelProperty("充值后金额")
    private BigDecimal balanceAfter;

    @ExcelProperty("支付方式")
    private String payMethod;

    @ExcelProperty("支付状态")
    private String payStatusLabel;

    @ExcelProperty("备注")
    private String remark;

    @ExcelProperty("创建时间")
    private Date createTime;
}
