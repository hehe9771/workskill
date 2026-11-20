/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import vip.ql.shop.modular.product.entity.ShopProductFirstSignRule;

import java.util.List;

/**
 * 商城商品Supplier审核入参
 */
@Getter
@Setter
public class ShopProductSupplierAuditParam {

    @NotNull(message = "id不能为空")
    @Schema(description = "商品ID")
    private Long id;

    @Schema(description = "驳回原因")
    private String rejectReason;

    @Schema(description = "审核通过后是否上架 Y/N")
    private String shelfOn;

    @Schema(description = "购买人群 ALL | SERVICE_ALLIANCE_ONLY(兼容) | beneficiaryCode逗号分隔")
    private String purchaseEligibility;

    @Schema(description = "是否参与分佣 Y/N")
    private String participateCommission;

    @Schema(description = "每件桶数（按桶分佣系数）")
    private Integer barrelsPerItem;

    @Schema(description = "每件箱数（按箱分佣系数）")
    private Integer boxesPerItem;

    @Schema(description = "是否参与首单体验 Y/N")
    private String firstExperienceEnabled;

    @Schema(description = "首单体验次数（用户+商品，默认1）")
    private Integer firstExperienceTimes;

    @Schema(description = "首单现金通道逗号分隔")
    private String firstPayMethods;

    @Schema(description = "体验单现金支付比例% 0-100")
    private Integer firstCashPayRatio;

    @Schema(description = "服务商入账 BALANCE/SUBSIDY/COMMISSION")
    private String lotteryAccountProvider;

    @Schema(description = "盟主入账 BALANCE/SUBSIDY/COMMISSION")
    private String lotteryAccountLeader;

    @Schema(description = "普通用户入账 BALANCE/SUBSIDY/COMMISSION")
    private String lotteryAccountMember;

    @Schema(description = "首单分配原则ID(biz_allocation_rule)")
    private Long firstAllocRuleId;

    @Schema(description = "复购分配原则ID(biz_allocation_rule)")
    private Long repurchaseAllocRuleId;

    @Schema(description = "商品分配规则ID(biz_allocation_rule)")
    private Long defaultAllocRuleId;

    @Schema(description = "首单红包 Y/N")
    private String firstOrderRedPacket;

    @Schema(description = "是否统一签到规则 Y/N")
    private String firstSignUnified;

    @Schema(description = "首单签到规则槽位")
    private List<ShopProductFirstSignRule> firstSignRules;

    @Schema(description = "签到次数")
    private Integer signTimes;

    @Schema(description = "红包余额比例%")
    private Integer balanceRatio;

    @Schema(description = "红包代金券比例%")
    private Integer voucherRatio;

    @Schema(description = "是否允许补贴券抵扣 Y/N")
    private String allowSubsidyDeduct;

    @Schema(description = "最大补贴券抵扣比例%(0-100)")
    private Integer maxSubsidyDeductRatio;
}
