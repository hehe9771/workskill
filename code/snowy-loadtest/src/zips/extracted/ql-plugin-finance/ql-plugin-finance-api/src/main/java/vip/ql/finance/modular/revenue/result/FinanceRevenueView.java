/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.revenue.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 入账明细视图
 */
@Getter
@Setter
public class FinanceRevenueView {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "来源单号")
    private String orderNo;

    @Schema(description = "受益人用户ID")
    private Long beneficiaryUserId;

    @Schema(description = "用户编号（CID）")
    private Integer cid;

    @Schema(description = "账号")
    private String account;

    @Schema(description = "姓名")
    private String userName;

    @Schema(description = "身份标签")
    private String identityTag;

    @Schema(description = "身份名称")
    private String identityTagName;

    @Schema(description = "会员全部角色（roleCodesJson）")
    private String roleCodesJson;

    @Schema(description = "主角色编码")
    private String specialIdentity;

    @Schema(description = "角色编码")
    private String roleCode;

    @Schema(description = "角色名称")
    private String roleName;

    @Schema(description = "分账金额")
    private BigDecimal allocAmount;

    @Schema(description = "结算状态")
    private String settleStatus;

    @Schema(description = "是否允许财务手工确认入账；招商分佣为 false，按冷静期自动入账")
    private Boolean manualSettle;

    @Schema(description = "结算状态中文")
    private String settleStatusName;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "失败原因")
    private String failReason;

    @Schema(description = "重试次数")
    private Integer retryCount;

    @Schema(description = "省份")
    private String regionProvince;

    @Schema(description = "城市")
    private String regionCity;

    @Schema(description = "创建时间")
    private Date createTime;

	@Schema(description = "入账时间")
	private Date updateTime;
}
