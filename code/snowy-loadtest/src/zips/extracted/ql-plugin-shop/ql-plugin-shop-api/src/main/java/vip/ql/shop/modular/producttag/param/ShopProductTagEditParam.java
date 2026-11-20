/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.producttag.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 商品功能标签编辑参数
 **/
@Getter
@Setter
public class ShopProductTagEditParam {

    @NotNull(message = "id不能为空")
    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "标签名称")
    private String tagName;

    @Schema(description = "排序")
    private Integer sortCode;

    @Schema(description = "状态 ENABLE/DISABLE")
    private String status;

    @Schema(description = "未指定会员时的身份码；有指定会员时忽略，以每行可见用户身份为准")
    private List<String> identityCodes;

    @Schema(description = "指定会员可见规则")
    private List<ShopProductTagMemberParam> members;
}
