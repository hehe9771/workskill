/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 秒杀活动分页参数
 **/
@Getter
@Setter
public class MarketingSeckillActivityPageParam {

    @Schema(description = "当前页")
    private Integer current;

    @Schema(description = "每页条数")
    private Integer size;

    @Schema(description = "上架状态")
    private String listingStatus;

    @Schema(description = "搜索关键词")
    private String searchKey;

    @Schema(description = "排序字段")
    private String sortField;

    @Schema(description = "排序方式")
    private String sortOrder;
}
