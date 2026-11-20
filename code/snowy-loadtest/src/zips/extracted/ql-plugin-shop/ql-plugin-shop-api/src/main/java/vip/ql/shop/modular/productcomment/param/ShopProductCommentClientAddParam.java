/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productcomment.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 商城商品评价C端新增参数
 */
@Getter
@Setter
@Schema(description = "C端发表商品评价参数")
public class ShopProductCommentClientAddParam {

    @NotNull(message = "orderId不能为空")
    private Long orderId;

    @NotNull(message = "productId不能为空")
    private Long productId;

    @NotNull(message = "skuId不能为空")
    private Long skuId;

    @NotNull(message = "productScore不能为空")
    @Min(value = 1, message = "productScore最小为1")
    @Max(value = 5, message = "productScore最大为5")
    private Integer productScore;

    @NotNull(message = "logisticsScore不能为空")
    @Min(value = 1, message = "logisticsScore最小为1")
    @Max(value = 5, message = "logisticsScore最大为5")
    private Integer logisticsScore;

    @NotNull(message = "serviceScore不能为空")
    @Min(value = 1, message = "serviceScore最小为1")
    @Max(value = 5, message = "serviceScore最大为5")
    private Integer serviceScore;

    @NotBlank(message = "content不能为空")
    @Size(max = 300, message = "content最多300个字符")
    private String content;

    @Size(max = 9, message = "最多上传9张图片")
    private List<@NotBlank(message = "图片地址不能为空") String> images;

    private Boolean anonymous;
}
