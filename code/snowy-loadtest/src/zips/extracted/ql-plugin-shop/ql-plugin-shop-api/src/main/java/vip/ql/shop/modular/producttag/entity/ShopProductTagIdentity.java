/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.producttag.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 标签可见身份
 **/
@Getter
@Setter
@TableName("shop_product_tag_identity")
public class ShopProductTagIdentity extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "标签ID")
    private Long tagId;

    @Schema(description = "指定会员用户ID，空表示未挂会员的标签级身份")
    private Long userId;

    @Schema(description = "可见用户身份码")
    private String identityCode;
}
