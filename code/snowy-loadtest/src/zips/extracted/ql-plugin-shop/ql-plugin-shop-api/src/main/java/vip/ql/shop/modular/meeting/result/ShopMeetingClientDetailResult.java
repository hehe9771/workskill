/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * C 端会议详情。剩余名额为空表示不限制。不可报名时 rejectReason 有文案。
 */
@Getter
@Setter
public class ShopMeetingClientDetailResult {

    @Schema(description = "会议ID")
    private Long id;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "封面")
    private String coverUrl;

    @Schema(description = "富文本")
    private String content;

    @Schema(description = "会议开始")
    private Date startTime;

    @Schema(description = "会议结束")
    private Date endTime;

    @Schema(description = "地点")
    private String location;

    @Schema(description = "剩余名额，空表示不限制")
    private Integer remaining;

    @Schema(description = "是否必须选套餐 Y/N")
    private String productRequired;

    @Schema(description = "仍可报名的套餐")
    private List<PackageItem> packages = new ArrayList<>();

    @Schema(description = "不可报名原因，可报时为空")
    private String rejectReason;

    @Getter
    @Setter
    public static class PackageItem {

        @Schema(description = "商品ID")
        private Long productId;

        @Schema(description = "规格ID")
        private Long skuId;

        @Schema(description = "套餐名称")
        private String productName;

        @Schema(description = "规格名")
        private String skuName;

        @Schema(description = "现价")
        private BigDecimal price;
    }
}
