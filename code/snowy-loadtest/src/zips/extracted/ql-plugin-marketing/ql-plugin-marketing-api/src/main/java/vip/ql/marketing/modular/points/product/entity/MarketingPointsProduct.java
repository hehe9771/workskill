/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.product.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 积分兑换商品实体（简易独立模式：自带名称/主图/详情）
 */
@Getter
@Setter
@TableName("marketing_points_product")
public class MarketingPointsProduct extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "商城商品ID（兼容旧数据，新数据可空）")
    private Long productId;

    @Schema(description = "商城SKU ID（兼容旧数据，新数据可空）")
    private Long skuId;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "主图")
    private String mainImage;

    @Schema(description = "商品详情")
    private String detailContent;

    @Schema(description = "兑换积分，0=不扣积分")
    private Integer exchangePoints;

    @Schema(description = "现金金额（积分+现金模式）：支付时可用充值金或支付渠道组合支付，0=纯积分兑换")
    private BigDecimal exchangeAmount;

    @Schema(description = "充值金金额（旧配置，存量独立商品兼容；引用模式新数据固定为0）")
    private BigDecimal rechargeCreditAmount;

    @Schema(description = "是否允许余额兑换 Y/N（旧配置，存量独立商品兼容；引用模式新数据固定为N，余额不参与兑换支付）")
    private String allowBalanceExchange;

    @Schema(description = "余额最大抵扣比例%(0-100)，已停用")
    private Integer maxBalanceDeductRatio;

    @Schema(description = "充值金最大抵扣比例%(0-100)，已停用")
    private Integer maxRechargeCreditDeductRatio;

    @Schema(description = "兑换库存")
    private Integer stock;

    @Schema(description = "已兑数量")
    private Integer sold;

    @Schema(description = "每人限兑，0=不限")
    private Integer limitPerUser;

    @Schema(description = "上架状态 ON/OFF")
    private String listingStatus;

    @Schema(description = "排序")
    private Integer sortCode;
}
