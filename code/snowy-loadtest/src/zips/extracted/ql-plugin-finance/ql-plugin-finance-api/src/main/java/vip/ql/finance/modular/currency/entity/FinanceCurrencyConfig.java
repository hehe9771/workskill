/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 财务Currency配置
 */
@Getter
@Setter
@TableName("finance_currency_config")
public class FinanceCurrencyConfig extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "货币编码")
    private String currencyCode;

    @Schema(description = "货币名称")
    private String currencyName;

    @Schema(description = "货币符号")
    private String currencySymbol;

    @Schema(description = "换算比例")
    private BigDecimal conversionRate;

    @Schema(description = "小数精度")
    private Integer docPrecision;

    @Schema(description = "允许透支 Y/N")
    private String allowOverdraft;

    @Schema(description = "分类")
    private String category;

    @Schema(description = "是否现金 Y/N")
    private String isCash;

    @Schema(description = "排序")
    private Integer sortCode;

    @Schema(description = "状态 ENABLE/DISABLE")
    private String status;
}
