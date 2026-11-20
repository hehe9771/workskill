/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcard;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * C端礼品卡校验安全结果。
 */
@Getter
@Setter
public class MarketingGiftcardClientVerifyResult {

    @Schema(description = "礼品卡ID")
    private Long id;
    @Schema(description = "礼品卡名称")
    private String giftcardName;
    @Schema(description = "礼品卡类型：BALANCE储值 EXCHANGE兑换")
    private String giftcardType;
    @Schema(description = "封面图")
    private String coverImage;
    @Schema(description = "使用须知")
    private String instructions;
    @Schema(description = "有效期类型")
    private String validType;
    @Schema(description = "有效开始时间")
    private Date validStartTime;
    @Schema(description = "有效结束时间")
    private Date validEndTime;
    @Schema(description = "储值金额")
    private BigDecimal balanceAmount;
    @Schema(description = "兑换模式")
    private String exchangeMode;
    @Schema(description = "任选件数")
    private Integer pickCount;
    @Schema(description = "卡号")
    private String cardNumber;
    @Schema(description = "兑换商品列表")
    private List<MarketingGiftcardClientProductResult> productList;

    public static MarketingGiftcardClientVerifyResult from(MarketingGiftcard source) {
        MarketingGiftcardClientVerifyResult result = new MarketingGiftcardClientVerifyResult();
        result.setId(source.getId());
        result.setGiftcardName(source.getGiftcardName());
        result.setGiftcardType(source.getGiftcardType());
        result.setCoverImage(source.getCoverImage());
        result.setInstructions(source.getInstructions());
        result.setValidType(source.getValidType());
        result.setValidStartTime(source.getValidStartTime());
        result.setValidEndTime(source.getValidEndTime());
        result.setBalanceAmount(source.getBalanceAmount());
        result.setExchangeMode(source.getExchangeMode());
        result.setPickCount(source.getPickCount());
        result.setCardNumber(source.getCardNumber());
        result.setProductList(source.getProductList() == null ? List.of()
                : source.getProductList().stream().map(MarketingGiftcardClientProductResult::from).toList());
        return result;
    }
}
