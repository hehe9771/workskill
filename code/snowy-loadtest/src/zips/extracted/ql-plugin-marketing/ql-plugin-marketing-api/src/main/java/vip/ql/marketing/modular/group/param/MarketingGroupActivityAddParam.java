/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.group.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * 营销拼团活动新增参数
 */
@Getter
@Setter
public class MarketingGroupActivityAddParam {

    @NotBlank(message = "商品来源不能为空")
    private String productSource;

    private Long shopProductId;

    @NotBlank(message = "拼团名称不能为空")
    @Size(max = 50, message = "拼团名称不能超过50字")
    private String groupName;

    private String groupIntro;

    private String unit;

    private String mainImage;

    private List<String> sliderImageList;

    private String description;

    @NotNull(message = "活动开始时间不能为空")
    private Date activityStartTime;

    @NotNull(message = "活动结束时间不能为空")
    private Date activityEndTime;

    @NotNull(message = "拼团时效不能为空")
    private Integer groupTimeLimit;

    @NotNull(message = "拼团人数不能为空")
    private Integer groupPeopleNum;

    private Integer totalBuyLimit;

    private Integer singleBuyLimit;

    private Integer virtualFillNum;

    private Integer virtualFillRate;

    private List<String> deliveryModeList;

    private String listingStatus;

    private Integer sortCode;

    @NotNull(message = "规格列表不能为空")
    private List<MarketingGroupSkuParam> skuList;
}
