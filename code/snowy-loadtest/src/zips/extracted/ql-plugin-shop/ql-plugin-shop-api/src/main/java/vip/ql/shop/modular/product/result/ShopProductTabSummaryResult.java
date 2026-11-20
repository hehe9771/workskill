/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 商品维护 Tab 数量统计
 */
@Getter
@Setter
public class ShopProductTabSummaryResult {

    @Schema(description = "全部（未删除，不含待审核）")
    private Long allCount;

    @Schema(description = "已上架")
    private Long onShelfCount;

    @Schema(description = "已下架")
    private Long offShelfCount;

    @Schema(description = "草稿")
    private Long draftCount;

    @Schema(description = "已删除（回收站）")
    private Long deletedCount;

    @Schema(description = "待审核（商品审核页）")
    private Long auditPendingCount;
}
