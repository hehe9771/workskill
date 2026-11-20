/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.group.param;

import lombok.Getter;
import lombok.Setter;

/**
 * 营销拼团活动分页查询参数
 */
@Getter
@Setter
public class MarketingGroupActivityPageParam {

    private Integer current;

    private Integer size;

    private String activityStatus;

    private String listingStatus;

    private String searchKey;

    private String sortField;

    private String sortOrder;
}
