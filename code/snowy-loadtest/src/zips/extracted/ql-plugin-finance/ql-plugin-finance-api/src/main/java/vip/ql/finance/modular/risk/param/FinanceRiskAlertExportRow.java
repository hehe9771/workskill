/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.risk.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 财务风控预警ExportRow
 */
@Getter
@Setter
public class FinanceRiskAlertExportRow {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("预警标题")
    private String title;

    @ExcelProperty("来源类型")
    private String sourceTypeLabel;

    @ExcelProperty("用户编号")
    private Integer cid;

    @ExcelProperty("账号")
    private String account;

    @ExcelProperty("用户名称")
    private String userName;

    @ExcelProperty("用户身份")
    private String identityTagName;

    @ExcelProperty("涉及金额")
    private BigDecimal involvedAmount;

    @ExcelProperty("风险等级")
    private String levelLabel;

    @ExcelProperty("状态")
    private String statusLabel;

    @ExcelProperty("规则编码")
    private String ruleCode;

    @ExcelProperty("创建时间")
    private Date createTime;
}
