/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.group.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 营销拼团记录分页查询参数
 */
@Getter
@Setter
public class MarketingGroupRecordPageParam {

    private Integer current;

    private Integer size;

    @NotNull(message = "活动ID不能为空")
    private Long activityId;

    private String status;

    private String searchKey;
}
