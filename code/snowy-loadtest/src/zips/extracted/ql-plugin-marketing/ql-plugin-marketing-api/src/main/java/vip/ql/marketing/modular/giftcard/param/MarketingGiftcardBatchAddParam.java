/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.param;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 礼品卡卡次添加参数
 **/
@Getter
@Setter
public class MarketingGiftcardBatchAddParam {

    @NotBlank(message = "卡次名称不能为空")
    private String batchName;

    private String cardPrefix;

    private String cardSuffix;
}
