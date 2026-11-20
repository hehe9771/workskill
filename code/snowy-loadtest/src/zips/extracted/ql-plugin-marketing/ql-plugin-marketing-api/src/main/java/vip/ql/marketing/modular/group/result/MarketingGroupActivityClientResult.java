/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.group.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.marketing.modular.group.entity.MarketingGroupActivity;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * 营销拼团活动C端出参
 */
@Getter
@Setter
@Schema(description = "C端拼团活动公开信息")
public class MarketingGroupActivityClientResult {

    private Long id;
    private String productSource;
    private Long shopProductId;
    private String groupName;
    private String groupIntro;
    private String unit;
    private String mainImage;
    private String sliderImages;
    private String description;
    private Date activityStartTime;
    private Date activityEndTime;
    private Integer groupTimeLimit;
    private Integer groupPeopleNum;
    private Integer totalBuyLimit;
    private Integer singleBuyLimit;
    private String deliveryMode;
    private BigDecimal regularPrice;
    private BigDecimal groupPrice;
    private Integer totalLimit;
    private Integer remainLimit;
    private Integer participantCount;
    private Integer successGroupCount;
    private String activityStatus;
    private List<String> sliderImageList;
    private List<String> deliveryModeList;
    private List<MarketingGroupSkuClientResult> skuList;

    public static MarketingGroupActivityClientResult from(MarketingGroupActivity source) {
        MarketingGroupActivityClientResult result = new MarketingGroupActivityClientResult();
        result.setId(source.getId());
        result.setProductSource(source.getProductSource());
        result.setShopProductId(source.getShopProductId());
        result.setGroupName(source.getGroupName());
        result.setGroupIntro(source.getGroupIntro());
        result.setUnit(source.getUnit());
        result.setMainImage(source.getMainImage());
        result.setSliderImages(source.getSliderImages());
        result.setDescription(source.getDescription());
        result.setActivityStartTime(source.getActivityStartTime());
        result.setActivityEndTime(source.getActivityEndTime());
        result.setGroupTimeLimit(source.getGroupTimeLimit());
        result.setGroupPeopleNum(source.getGroupPeopleNum());
        result.setTotalBuyLimit(source.getTotalBuyLimit());
        result.setSingleBuyLimit(source.getSingleBuyLimit());
        result.setDeliveryMode(source.getDeliveryMode());
        result.setRegularPrice(source.getRegularPrice());
        result.setGroupPrice(source.getGroupPrice());
        result.setTotalLimit(source.getTotalLimit());
        result.setRemainLimit(source.getRemainLimit());
        result.setParticipantCount(source.getParticipantCount());
        result.setSuccessGroupCount(source.getSuccessGroupCount());
        result.setActivityStatus(source.getActivityStatus());
        result.setSliderImageList(toList(source.getSliderImageList(), source.getSliderImages()));
        result.setDeliveryModeList(toList(source.getDeliveryModeList(), source.getDeliveryMode()));
        result.setSkuList(source.getSkuList() == null
                ? Collections.emptyList()
                : source.getSkuList().stream()
                        .filter(sku -> "YES".equals(sku.getEnabled()))
                        .map(MarketingGroupSkuClientResult::from)
                        .toList());
        return result;
    }

    private static List<String> toList(List<String> values, String joined) {
        if (values != null) {
            return values;
        }
        if (joined == null || joined.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(joined.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .toList();
    }
}
