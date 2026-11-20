/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.param;

import lombok.Getter;
import lombok.Setter;

/**
 * 秒杀商品分页参数
 **/
@Getter
@Setter
public class MarketingSeckillProductPageParam {

    private Integer current;

    private Integer size;

    private Long activityId;

    private String listingStatus;

    private String searchKey;

    private String sortField;

    private String sortOrder;
}
