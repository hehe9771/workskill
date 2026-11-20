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
 * 财务DividendWeight配置
 */
@Getter
@Setter
@TableName("finance_dividend_weight_config")
public class FinanceDividendWeightConfig extends CommonEntity {

    @TableId
    private Long id;

    private String tenantId;

    @Schema(description = "shareholder/cofounder")
    private String poolType;

    private BigDecimal teamRatio;

    private BigDecimal directRatio;

    private String enabled;

    private String remark;
}
