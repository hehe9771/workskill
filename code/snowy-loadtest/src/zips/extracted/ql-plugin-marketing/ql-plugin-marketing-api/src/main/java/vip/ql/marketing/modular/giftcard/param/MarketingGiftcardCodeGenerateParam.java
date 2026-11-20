/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.param;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 礼品卡卡密生成参数
 **/
@Getter
@Setter
public class MarketingGiftcardCodeGenerateParam {

    @NotNull(message = "卡次ID不能为空")
    private Long batchId;

    @NotNull(message = "生成数量不能为空")
    @Min(value = 1, message = "生成数量至少为1")
    @Max(value = 10000, message = "单次生成数量不能超过10000")
    private Integer totalCount;

    private Integer pwdLength = 10;
}
