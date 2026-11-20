/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.settled.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单结算快照ExportRow
 */
@Getter
@Setter
public class FinanceOrderSettledExportRow {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("订单号")
    private String orderNo;

    @ExcelProperty("供应商名称")
    private String supplierNames;

    @ExcelProperty("买家用户编号")
    private Integer cid;

    @ExcelProperty("买家账号")
    private String account;

    @ExcelProperty("买家昵称")
    private String userName;

    @ExcelProperty("商品总额")
    private BigDecimal orderMoney;

    @ExcelProperty("实付金额")
    private BigDecimal payMoney;

    @ExcelProperty("运费")
    private BigDecimal expressMoney;

    @ExcelProperty("平台应结")
    private BigDecimal sysMoney;

    @ExcelProperty("供应商应结")
    private BigDecimal supplierMoney;

    @ExcelProperty("分销佣金")
    private BigDecimal agentMoney;

    @ExcelProperty("结算状态")
    private String settleStatusLabel;

    @ExcelProperty("计划结算时间")
    private Date settleAt;

    @ExcelProperty("实际结算时间")
    private Date settleTime;

    @ExcelProperty("创建时间")
    private Date createTime;
}
