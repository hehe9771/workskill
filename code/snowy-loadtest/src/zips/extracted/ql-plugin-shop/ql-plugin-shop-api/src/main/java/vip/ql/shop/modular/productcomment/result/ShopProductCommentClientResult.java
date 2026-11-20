/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productcomment.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * 商城商品评价C端出参
 */
@Getter
@Setter
@Schema(description = "C端商品评价结果")
public class ShopProductCommentClientResult {

    private Long id;

    private Long productId;

    private Long skuId;

    private Integer productScore;

    private Integer logisticsScore;

    private Integer serviceScore;

    private String content;

    private List<String> images;

    private Integer likeCount;

    private String replyContent;

    private Date replyTime;

    private String status;

    private Date createTime;
}
