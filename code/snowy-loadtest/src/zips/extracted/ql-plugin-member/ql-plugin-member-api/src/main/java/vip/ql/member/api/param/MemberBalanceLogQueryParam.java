/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.param;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class MemberBalanceLogQueryParam {
    private Long userId;
    private String scene;
    private List<String> scenes;
    private Long orderId;
    private String orderNo;
    private Boolean orderIdOrNo;
    private Long signPackageId;
    private Long startMillis;
    private Long endMillis;
    private Boolean amountGtZero;
    private Boolean positiveAmountOnly;
    private Integer limit;
    private Boolean lastOne;
}
