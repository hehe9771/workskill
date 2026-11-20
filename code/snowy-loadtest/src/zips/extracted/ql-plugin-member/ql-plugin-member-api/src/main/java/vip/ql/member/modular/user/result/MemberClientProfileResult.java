/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * C端会员资料
 */
@Getter
@Setter
public class MemberClientProfileResult {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户编码")
    private Integer cid;

    @Schema(description = "账号")
    private String account;

    @Schema(description = "昵称")
    private String name;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "余额")
    private BigDecimal balance;

    @Schema(description = "抵扣券余额（合计）")
    private BigDecimal voucherBalance;

    @Schema(description = "补贴券余额")
    private BigDecimal subsidyBalance;

    @Schema(description = "体检抵用券余额（仅复购可用）")
    private BigDecimal healthVoucherBalance;

    @Schema(description = "退款金")
    private BigDecimal refundCredit;

    @Schema(description = "充值金")
    private BigDecimal rechargeCredit;

    @Schema(description = "积分")
    private Integer points;

    @Schema(description = "青元宝")
    private BigDecimal yuanbao;

    @Schema(description = "现金收益")
    private BigDecimal cashIncome;

    @Schema(description = "会员等级编码")
    private String benefitLevel;

    @Schema(description = "会员等级名称")
    private String levelName;

    @Schema(description = "会员等级图片")
    private String levelImage;

    @Schema(description = "会员折扣百分比")
    private BigDecimal discountRate;

    @Schema(description = "推荐人用户ID，空表示未绑定")
    private Long referrerUserId;

    @Schema(description = "推荐人用户编码")
    private Integer referrerCid;

    @Schema(description = "推荐人变更状态，PENDING 表示审核中")
    private String referrerChangeStatus;

    @Schema(description = "是否允许更改推荐人")
    private Boolean allowChangeReferrer;
}
