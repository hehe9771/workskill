/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.brand.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 品牌维护实体
 *
 * @author 百花缭乱
 **/
@Getter
@Setter
@TableName("shop_brand")
public class ShopBrand extends CommonEntity {

    /** 主键 */
    @TableId
    @Schema(description = "主键")
    private Long id;

    /** 租户ID */
    @Schema(description = "租户ID")
    private String tenantId;

    /** 品牌名称 */
    @Schema(description = "品牌名称")
    private String brandName;

    /** 品牌logo */
    @Schema(description = "品牌logo")
    private String brandLogo;

    /** 排序 */
    @Schema(description = "排序")
    private Integer sortCode;

    /** 状态 */
    @Schema(description = "状态")
    private String status;

}
