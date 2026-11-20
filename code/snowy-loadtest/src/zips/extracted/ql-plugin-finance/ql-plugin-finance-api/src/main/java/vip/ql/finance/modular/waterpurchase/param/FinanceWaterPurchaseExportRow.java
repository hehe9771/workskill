/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.waterpurchase.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 财务Water购买ExportRow
 */
@Getter
@Setter
public class FinanceWaterPurchaseExportRow {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("采购单号")
    private String orderNo;

    @ExcelProperty("承运商")
    private String carrierName;

    @ExcelProperty("司机")
    private String driverName;

    @ExcelProperty("仓储中心")
    private String warehouseName;

    @ExcelProperty("水厂")
    private String plantName;

    @ExcelProperty("总数量")
    private Integer totalQuantity;

    @ExcelProperty("采购金额")
    private BigDecimal amount;

    @ExcelProperty("运费")
    private BigDecimal freightAmount;

    @ExcelProperty("运费备注")
    private String freightRemark;

    @ExcelProperty("运费登记时间")
    private Date freightTime;

    @ExcelProperty("结算状态")
    private String freightSettledLabel;

    @ExcelProperty("结算时间")
    private Date freightSettleTime;

    @ExcelProperty("结算人")
    private String freightSettleUser;

    @ExcelProperty("订单状态")
    private String statusLabel;

    @ExcelProperty("审核时间")
    private Date approveTime;

    @ExcelProperty("发货时间")
    private Date shippingTime;

    @ExcelProperty("完成时间")
    private Date receiveTime;

    @ExcelProperty("备注")
    private String remark;

    @ExcelProperty("创建时间")
    private Date createTime;
}
