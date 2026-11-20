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
import java.util.Date;

/**
 * 财务Dividend业绩详情
 */
@Getter
@Setter
@TableName("finance_dividend_perf_detail")
public class FinanceDividendPerfDetail extends CommonEntity {

    @TableId
    private Long id;

    private String tenantId;

    private String periodMonth;

    private String poolType;

    private Long roleId;

    private Long userId;

    @Schema(description = "order_team/order_direct/biz_team/biz_direct")
    private String perfType;

    @Schema(description = "shop_order/biz_role")
    private String sourceType;

    private Long sourceId;

    private BigDecimal amount;

    private Date statTime;

    private String remark;
}
