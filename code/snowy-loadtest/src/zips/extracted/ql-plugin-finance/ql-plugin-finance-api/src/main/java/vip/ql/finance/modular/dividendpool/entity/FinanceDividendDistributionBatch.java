/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 财务DividendDistribution批量
 */
@Getter
@Setter
@TableName("finance_dividend_distribution_batch")
public class FinanceDividendDistributionBatch extends CommonEntity {

    @TableId
    private Long id;

    private String tenantId;

    private String batchNo;

    private String periodMonth;

    private String poolType;

    private Long poolId;

    private BigDecimal poolAmount;

    private BigDecimal totalWeightScore;

    private Integer roleCount;

    private String status;

    private String remark;

    private Date runTime;
}
