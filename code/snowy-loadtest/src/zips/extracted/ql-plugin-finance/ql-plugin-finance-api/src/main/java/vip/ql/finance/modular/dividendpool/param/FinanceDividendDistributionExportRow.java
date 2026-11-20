/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 股东联创分红发放导出行
 * @author lyq
 */
@Getter
@Setter
public class FinanceDividendDistributionExportRow {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("统计月")
    private String periodMonth;

    @ExcelProperty("发放时间")
    private Date payTime;

    @ExcelProperty("分红池")
    private String poolName;

    @ExcelProperty("池类型")
    private String poolTypeName;

    @ExcelProperty("角色")
    private String beneficiaryName;

    @ExcelProperty("角色名称")
    private String roleName;

    @ExcelProperty("用户编号")
    private Integer cid;

    @ExcelProperty("姓名")
    private String userName;

    @ExcelProperty("金额")
    private BigDecimal amount;

    @ExcelProperty("团队加权分")
    private BigDecimal teamWeightScore;

    @ExcelProperty("直推加权分")
    private BigDecimal directWeightScore;

    @ExcelProperty("占比")
    private BigDecimal weightRatio;

    @ExcelProperty("批次号")
    private String batchNo;

    @ExcelProperty("状态")
    private String status;

    @ExcelProperty("备注")
    private String remark;

    @ExcelProperty("创建时间")
    private Date createTime;
}
