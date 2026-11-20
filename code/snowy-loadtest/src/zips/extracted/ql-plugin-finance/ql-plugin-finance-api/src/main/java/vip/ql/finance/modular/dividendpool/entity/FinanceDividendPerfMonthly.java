/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 财务Dividend业绩Monthly
 */
@Getter
@Setter
@TableName("finance_dividend_perf_monthly")
public class FinanceDividendPerfMonthly extends CommonEntity {

    @TableId
    private Long id;

    private String tenantId;

    private String periodMonth;

    private String poolType;

    private Long roleId;

    private Long userId;

    private String userName;

    private BigDecimal teamOrderAmt;

    private BigDecimal teamBizAmt;

    private BigDecimal directOrderAmt;

    private BigDecimal directBizAmt;

    private BigDecimal teamGross;

    private BigDecimal directGross;

    private BigDecimal teamWeightScore;

    private BigDecimal directWeightScore;

    private BigDecimal totalWeightScore;

    private BigDecimal weightRatio;

    private BigDecimal dividendAmount;

    private Long batchId;
}
