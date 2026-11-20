/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 红包签到包分页视图
 */
@Getter
@Setter
public class FinanceRedPacketOrderView {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户编号（CID）")
    private Integer cid;

    @Schema(description = "用户名称")
    private String userName;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "用户身份")
    private String identityTagName;

    @Schema(description = "订单金额")
    private BigDecimal orderAmount;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "总签到次数")
    private Integer totalSignTimes;

    @Schema(description = "已签到次数")
    private Integer signedTimes;

    @Schema(description = "总余额奖励")
    private BigDecimal totalBalanceAmount;

    @Schema(description = "已发放余额")
    private BigDecimal grantedBalance;

    @Schema(description = "已经发出去的金额（余额+补贴券+佣金）")
    private BigDecimal grantedAmount;

    @Schema(description = "剩余余额")
    private BigDecimal remainBalance;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "最后抽奖时间")
    private Date lastDrawTime;

    @Schema(description = "体验序号")
    private Integer experienceSeq;

    @Schema(description = "入账账户 BALANCE/SUBSIDY/COMMISSION")
    private String lotteryAccount;

    @Schema(description = "实际入账账户")
    private String actualAccount;

    @Schema(description = "补贴比例快照%")
    private Integer subsidyRatioSnapshot;

    @Schema(description = "该件实付")
    private BigDecimal unitPayAmount;
}
