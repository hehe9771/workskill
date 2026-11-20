/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 财务DividendDistributionView
 */
@Getter
@Setter
public class FinanceDividendDistributionView {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "分红池ID")
    private Long poolId;

    @Schema(description = "分红池名称")
    private String poolName;

    @Schema(description = "池类型")
    private String poolType;

    @Schema(description = "池类型名称")
    private String poolTypeName;

    @Schema(description = "角色ID")
    private Long roleId;

    @Schema(description = "角色名称")
    private String roleName;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户编号（CID）")
    private Integer cid;

    @Schema(description = "用户姓名")
    private String userName;

    @Schema(description = "角色编码")
    private String beneficiaryCode;

    @Schema(description = "角色名称")
    private String beneficiaryName;

    @Schema(description = "发放金额")
    private BigDecimal amount;

    @Schema(description = "统计月")
    private String periodMonth;

    @Schema(description = "团队加权分")
    private BigDecimal teamWeightScore;

    @Schema(description = "直推加权分")
    private BigDecimal directWeightScore;

    @Schema(description = "占比")
    private BigDecimal weightRatio;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "发放批次号")
    private String batchNo;

    @Schema(description = "发放时间")
    private Date payTime;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private Date createTime;
}
