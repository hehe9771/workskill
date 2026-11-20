/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.param;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 发放签到包参数（由订单支付成功上下文组装）。
 */
@Getter
@Setter
public class GrantSignPackageParam {

    private String tenantId;
    /** 买家用户 ID */
    private Long buyerUserId;
    /** 代付人用户 ID，可空 */
    private Long proxyPayerId;
    /** 代付代抽 Y/N */
    private String proxyPayLottery;
    private Long orderId;
    private Long productId;
    private BigDecimal payAmount;
    /** 商品配置；空则用全局默认 */
    private Integer balanceRatio;
    private Integer voucherRatio;
    private Integer signTimes;
    private Integer dailySignTimes;
    /** 本包对应第几次体验 */
    private Integer experienceSeq;
    /** 规则入账账户 BALANCE/SUBSIDY/COMMISSION */
    private String lotteryAccount;
    /** 命中档位 PROVIDER/LEADER/MEMBER */
    private String matchedRole;
    /** 佣金时普通用户回退账户 */
    private String fallbackAccount;
    /** 发包时买家身份 */
    private String identityTag;
}
