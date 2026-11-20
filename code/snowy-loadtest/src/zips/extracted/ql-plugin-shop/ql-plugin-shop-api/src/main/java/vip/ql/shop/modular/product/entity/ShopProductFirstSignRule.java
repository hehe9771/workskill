/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 商品首单签到规则槽位
 */
@Getter
@Setter
@TableName("shop_product_first_sign_rule")
public class ShopProductFirstSignRule extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "体验序号从1")
    private Integer experienceSeq;

    @Schema(description = "签到次数")
    private Integer signTimes;

    @Schema(description = "每日签到次数")
    private Integer dailySignTimes;

    @Schema(description = "奖池比例%")
    private Integer subsidyRatio;

    @Schema(description = "抵扣券比例%")
    private Integer voucherRatio;

    @Schema(description = "入账账户 BALANCE/SUBSIDY/COMMISSION")
    private String lotteryAccount;

    @Schema(description = "服务商入账 BALANCE/SUBSIDY/COMMISSION")
    private String lotteryAccountProvider;

    @Schema(description = "盟主入账 BALANCE/SUBSIDY/COMMISSION")
    private String lotteryAccountLeader;

    @Schema(description = "普通用户入账 BALANCE/SUBSIDY/COMMISSION")
    private String lotteryAccountMember;

    @Schema(description = "佣金时普通用户回退账户")
    private String fallbackAccount;

    @Schema(description = "排序")
    private Integer sortCode;
}
