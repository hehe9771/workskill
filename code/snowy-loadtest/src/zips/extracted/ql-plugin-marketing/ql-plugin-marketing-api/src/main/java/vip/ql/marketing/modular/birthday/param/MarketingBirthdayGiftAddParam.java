/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.birthday.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 生日有礼添加参数
 **/
@Getter
@Setter
public class MarketingBirthdayGiftAddParam {

    @NotBlank(message = "任务名称不能为空")
    @Size(max = 30, message = "任务名称不能超过30字")
    private String taskName;

    private String taskType;

    @NotBlank(message = "任务有效期不能为空")
    private String validityType;

    private Date validStartTime;

    private Date validEndTime;

    private String birthdayRange;

    private String pushTimeType;

    private String pushTimeStart;

    private String pushTimeEnd;

    private Integer pushAdvanceDays;

    private String audienceType;

    private List<Long> audienceScopeIdList;

    private String giftCouponEnabled;

    private List<Long> couponIdList;

    private String giftPointsEnabled;

    private Integer giftPoints;

    private String multiPointsEnabled;

    private BigDecimal multiPointsRate;

    private String giftBalanceEnabled;

    private BigDecimal giftBalance;

    private String freeShippingEnabled;

    private String pushChannelMessage;

    private String pushChannelPopup;

    private String status;

    private Integer sortCode;
}
