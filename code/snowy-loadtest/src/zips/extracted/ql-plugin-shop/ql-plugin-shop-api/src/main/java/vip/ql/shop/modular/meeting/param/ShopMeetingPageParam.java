/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 培训会议分页参数
 **/
@Getter
@Setter
public class ShopMeetingPageParam {

    @Schema(description = "当前页码")
    private Integer current;

    @Schema(description = "每页条数")
    private Integer size;

    @Schema(description = "排序字段，字段驼峰名称，如：startTime")
    private String sortField;

    @Schema(description = "排序方式，升序：ASCEND；降序：DESCEND")
    private String sortOrder;

    @Schema(description = "关键词，按标题模糊匹配")
    private String searchKey;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "ON上架/OFF下架")
    private String status;
}
