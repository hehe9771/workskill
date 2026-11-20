/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.physicalcoupon.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 商城实物券转赠分享Qrcode出参
 */
@Getter
@Setter
public class ShopPhysicalCouponTransferShareQrcodeResult {

    @Schema(description = "分享码")
    private String shareCode;

    @Schema(description = "分享链接")
    private String shareUrl;

    @Schema(description = "二维码图片URL（可空）")
    private String qrImageUrl;
}
