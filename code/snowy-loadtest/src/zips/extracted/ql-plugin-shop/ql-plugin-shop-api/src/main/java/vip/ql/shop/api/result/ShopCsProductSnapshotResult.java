/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.api.result;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 客服商品卡片快照。
 */
@Getter
@Setter
public class ShopCsProductSnapshotResult {

    private Long id;
    private String productName;
    private String mainImage;
    private BigDecimal price;
    private Integer stock;
    private Integer sales;
    private String status;
}
