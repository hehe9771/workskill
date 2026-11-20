/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.group.result;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 营销拼团Statistics出参
 */
@Getter
@Setter
public class MarketingGroupStatisticsResult {

    private Long activityId;

    private String groupName;

    private Integer participantCount;

    private Integer promoterCount;

    private Integer initiatedGroupCount;

    private Integer successGroupCount;

    private BigDecimal paidOrderAmount;

    private Integer payingUserCount;
}
