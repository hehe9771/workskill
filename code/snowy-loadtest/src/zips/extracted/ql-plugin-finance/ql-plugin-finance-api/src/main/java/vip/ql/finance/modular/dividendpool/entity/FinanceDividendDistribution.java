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
 * 财务DividendDistribution
 */
@Getter
@Setter
@TableName("finance_dividend_distribution")
public class FinanceDividendDistribution extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "分红池ID")
    private Long poolId;

    @Schema(description = "统计月 YYYY-MM")
    private String periodMonth;

    @Schema(description = "发放批次ID")
    private Long batchId;

    @Schema(description = "角色ID")
    private Long roleId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "角色编码")
    private String beneficiaryCode;

    @Schema(description = "角色名称")
    private String roleName;

    @Schema(description = "用户姓名")
    private String userName;

    @Schema(description = "发放批次号")
    private String batchNo;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "分红金额")
    private BigDecimal amount;

    @Schema(description = "团队加权分")
    private BigDecimal teamWeightScore;

    @Schema(description = "直推加权分")
    private BigDecimal directWeightScore;

    @Schema(description = "占比")
    private BigDecimal weightRatio;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "发放时间")
    private Date payTime;
}

