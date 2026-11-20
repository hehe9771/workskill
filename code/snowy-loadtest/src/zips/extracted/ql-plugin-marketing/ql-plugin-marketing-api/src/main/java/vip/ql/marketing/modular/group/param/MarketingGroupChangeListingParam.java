/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.group.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 营销拼团ChangeListing入参
 */
@Getter
@Setter
public class MarketingGroupChangeListingParam {

    @NotNull(message = "id不能为空")
    private Long id;

    @NotBlank(message = "上架状态不能为空")
    private String listingStatus;
}
