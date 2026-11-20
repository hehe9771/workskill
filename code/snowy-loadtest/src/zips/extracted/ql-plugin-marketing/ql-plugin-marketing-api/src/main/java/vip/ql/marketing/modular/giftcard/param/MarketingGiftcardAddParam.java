/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.param;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 礼品卡添加参数
 **/
@Getter
@Setter
public class MarketingGiftcardAddParam {

    @NotBlank(message = "礼品卡名称不能为空")
    private String giftcardName;

    private String giftcardType;

    private Long batchId;

    private Integer totalCount;

    private String coverImage;

    private String instructions;

    private String validType;

    private Date validStartTime;

    private Date validEndTime;

    private BigDecimal balanceAmount;

    private String exchangeMode;

    private Integer pickCount;

    private String status;

    private Integer sortCode;

    private List<MarketingGiftcardProductParam> productList;
}
