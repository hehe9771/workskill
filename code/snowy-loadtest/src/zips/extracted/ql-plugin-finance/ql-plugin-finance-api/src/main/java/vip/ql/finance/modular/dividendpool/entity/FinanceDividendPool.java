/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 财务Dividend资金池
 */
@Getter
@Setter
@TableName("finance_dividend_pool")
public class FinanceDividendPool extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "分红池编号")
    private String poolNo;

    @Schema(description = "分红池名称")
    private String poolName;

    @Schema(description = "池类型 shareholder/cofounder")
    private String poolType;

    @Schema(description = "周期标签")
    private String periodLabel;

    @Schema(description = "池总额")
    private BigDecimal totalAmount;

    @Schema(description = "已分配")
    private BigDecimal distributedAmount;

    @Schema(description = "划出至基金池累计")
    private BigDecimal transferredOutAmount;

    @Schema(description = "划入累计(基金池)")
    private BigDecimal transferredInAmount;

    @Schema(description = "状态")
    private String status;
}

