/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.producttag.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;
import vip.ql.shop.modular.producttag.param.ShopProductTagMemberParam;

import java.util.List;

/**
 * 商品功能标签
 **/
@Getter
@Setter
@TableName("shop_product_tag")
public class ShopProductTag extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "标签名称")
    private String tagName;

    @Schema(description = "排序")
    private Integer sortCode;

    @Schema(description = "状态 ENABLE/DISABLE")
    private String status;

    @TableField(exist = false)
    @Schema(description = "未指定会员时的标签级身份码；指定会员后以每行身份为准")
    private List<String> identityCodes;

    @TableField(exist = false)
    @Schema(description = "指定会员可见规则")
    private List<ShopProductTagMemberParam> members;
}
