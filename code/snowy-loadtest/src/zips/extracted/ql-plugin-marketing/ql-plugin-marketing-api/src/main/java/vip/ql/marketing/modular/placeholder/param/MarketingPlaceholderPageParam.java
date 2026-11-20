/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.placeholder.param;

import lombok.Getter;
import lombok.Setter;

/**
 * 营销占位功能分页参数
 **/
@Getter
@Setter
public class MarketingPlaceholderPageParam {

    private Integer current;

    private Integer size;

    private String searchKey;

    private String status;
}
