/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.revenue.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 入账明细导出行
 * @author lyq
 */
@Getter
@Setter
public class FinanceRevenueExportRow {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("来源单号")
    private String orderNo;

    @ExcelProperty("用户编号")
    private Integer cid;

    @ExcelProperty("账号")
    private String account;

    @ExcelProperty("姓名")
    private String userName;

    @ExcelProperty("身份")
    private String identityTagName;

    @ExcelProperty("角色")
    private String roleName;

    @ExcelProperty("分账金额")
    private BigDecimal allocAmount;

    @ExcelProperty("结算状态")
    private String settleStatusName;

    @ExcelProperty("失败原因")
    private String failReason;

    @ExcelProperty("重试次数")
    private Integer retryCount;

    @ExcelProperty("省份")
    private String regionProvince;

    @ExcelProperty("城市")
    private String regionCity;

    @ExcelProperty("创建时间")
    private Date createTime;

    @ExcelProperty("入账时间")
    private Date updateTime;
}
