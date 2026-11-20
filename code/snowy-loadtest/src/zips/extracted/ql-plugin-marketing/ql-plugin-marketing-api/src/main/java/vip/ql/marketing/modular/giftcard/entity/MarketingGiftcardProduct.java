/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 兑换卡商品实体
 **/
@Getter
@Setter
@TableName("marketing_giftcard_product")
public class MarketingGiftcardProduct extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "礼品卡ID")
    private Long giftcardId;

    @Schema(description = "商品ID")
    private Long shopProductId;

    @Schema(description = "SKU ID")
    private Long shopSkuId;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "规格描述")
    private String specDesc;

    @Schema(description = "商品图")
    private String mainImage;

    @Schema(description = "赠送数量")
    private Integer giftQuantity;

    @Schema(description = "排序")
    private Integer sortCode;
}
