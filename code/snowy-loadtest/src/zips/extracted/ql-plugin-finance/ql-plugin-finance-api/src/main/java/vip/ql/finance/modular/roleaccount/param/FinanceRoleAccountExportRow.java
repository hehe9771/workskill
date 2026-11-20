/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.roleaccount.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 角色资金账户导出行
 *
 * @author lyq
 */
@Getter
@Setter
public class FinanceRoleAccountExportRow {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("用户ID")
    private Long userId;

    @ExcelProperty("用户编号")
    private Integer cid;

    @ExcelProperty("角色ID")
    private Long roleId;

    @ExcelProperty("角色编码")
    private String beneficiaryCode;

    @ExcelProperty("层级分类")
    private String roleCategory;

    @ExcelProperty("可用余额")
    private BigDecimal balance;

    @ExcelProperty("冻结余额")
    private BigDecimal frozenBalance;

    @ExcelProperty("累计收入")
    private BigDecimal totalEarned;

    @ExcelProperty("状态")
    private String status;

    @ExcelProperty("最后交易时间")
    private Date lastTradeTime;

    @ExcelProperty("创建时间")
    private Date createTime;
}
