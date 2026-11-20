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
 * 财务Dividend资金池转赠
 */
@Getter
@Setter
@TableName("finance_dividend_pool_transfer")
public class FinanceDividendPoolTransfer extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "划拨单号")
    private String transferNo;

    @Schema(description = "所属月份 YYYY-MM")
    private String periodMonth;

    @Schema(description = "源池类型")
    private String fromPoolType;

    @Schema(description = "源池ID")
    private Long fromPoolId;

    @Schema(description = "目标池类型")
    private String toPoolType;

    @Schema(description = "目标池ID")
    private Long toPoolId;

    @Schema(description = "划拨金额")
    private BigDecimal amount;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "操作人ID")
    private String operatorId;

    @Schema(description = "操作人姓名")
    private String operatorName;
}
