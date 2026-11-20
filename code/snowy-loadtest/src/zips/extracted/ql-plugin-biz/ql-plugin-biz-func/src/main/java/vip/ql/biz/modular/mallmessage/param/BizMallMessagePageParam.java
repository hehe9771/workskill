/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.mallmessage.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 商城消息分页参数
 */
@Getter
@Setter
public class BizMallMessagePageParam {

    @Schema(description = "当前页码")
    private Integer current;

    @Schema(description = "每页条数")
    private Integer size;

    @Schema(description = "排序字段")
    private String sortField;

    @Schema(description = "排序方式")
    private String sortOrder;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "消息类型")
    private String messageType;

    @Schema(description = "优先级")
    private Integer priority;

    @Schema(description = "投放对象")
    private Integer targetType;

    @Schema(description = "标题关键字")
    private String title;

    @Schema(description = "创建时间开始")
    private String startCreateTime;

    @Schema(description = "创建时间结束")
    private String endCreateTime;
}
