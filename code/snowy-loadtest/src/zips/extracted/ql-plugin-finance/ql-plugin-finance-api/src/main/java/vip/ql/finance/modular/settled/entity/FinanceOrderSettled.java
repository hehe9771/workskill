/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.settled.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 订单结算快照实体
 */
@Getter
@Setter
@TableName("finance_order_settled")
public class FinanceOrderSettled extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "商品总额")
    private BigDecimal orderMoney;

    @Schema(description = "实付金额")
    private BigDecimal payMoney;

    @Schema(description = "运费")
    private BigDecimal expressMoney;

    @Schema(description = "平台应结")
    private BigDecimal sysMoney;

    @Schema(description = "供应商应结")
    private BigDecimal supplierMoney;

    @Schema(description = "分销佣金")
    private BigDecimal agentMoney;

    @Schema(description = "结算状态 PENDING待结算/SETTLED已结算/REFUNDED已冲销(预留)")
    private String settleStatus;

    @Schema(description = "计划结算时间(确认收货+账期)")
    private Date settleAt;

    @Schema(description = "实际结算时间")
    private Date settleTime;

    @TableField(exist = false)
    @Schema(description = "供应商拆分明细")
    private List<FinanceOrderSettledItem> items;

    @TableField(exist = false)
    @Schema(description = "供应商名称（多个以、分隔）")
    private String supplierNames;

    @TableField(exist = false)
    @Schema(description = "买家用户ID")
    private Long userId;

    @TableField(exist = false)
    @Schema(description = "用户编号（CID）")
    private Integer cid;

    @TableField(exist = false)
    @Schema(description = "账号")
    private String account;

    @TableField(exist = false)
    @Schema(description = "昵称")
    private String userName;
}
