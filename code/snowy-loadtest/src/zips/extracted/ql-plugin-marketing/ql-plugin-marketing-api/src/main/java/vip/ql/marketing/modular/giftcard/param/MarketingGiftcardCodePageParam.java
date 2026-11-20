/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.param;

import lombok.Getter;
import lombok.Setter;

/**
 * 礼品卡卡密分页参数
 **/
@Getter
@Setter
public class MarketingGiftcardCodePageParam {

    private Integer current;

    private Integer size;

    private Long batchId;

    private Long giftcardId;

    private String codeStatus;

    private String searchKey;

    private String sortField;

    private String sortOrder;
}
