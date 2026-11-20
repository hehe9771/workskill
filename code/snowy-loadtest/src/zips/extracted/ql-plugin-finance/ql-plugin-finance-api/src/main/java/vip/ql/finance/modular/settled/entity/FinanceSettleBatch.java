/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.settled.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 供应商结算批次实体
 */
@Getter
@Setter
@TableName("finance_settle_batch")
public class FinanceSettleBatch extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "结算日期")
    private Date settleDate;

    @Schema(description = "结算订单数")
    private Integer orderCount;

    @Schema(description = "涉及供应商数")
    private Integer supplierCount;

    @Schema(description = "供应商应结总额")
    private BigDecimal supplierMoney;

    @Schema(description = "平台应结总额")
    private BigDecimal sysMoney;

    @Schema(description = "备注")
    private String remark;
}
