/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.result;

import lombok.Getter;
import lombok.Setter;
import vip.ql.marketing.modular.seckill.enums.MarketingSeckillHomeZoneStatusEnum;

import java.util.List;

/**
 * 首页秒杀专区结果
 **/
@Getter
@Setter
public class MarketingSeckillHomeZoneResult {

    private String serverTime;

    private MarketingSeckillHomeZoneStatusEnum status;

    private Long activityId;

    private String activityName;

    private Long timeSlotId;

    private String timeSlotName;

    private String startAt;

    private String endAt;

    private List<MarketingSeckillProductClientResult> products = List.of();

    public static MarketingSeckillHomeZoneResult empty(String serverTime) {
        MarketingSeckillHomeZoneResult result = new MarketingSeckillHomeZoneResult();
        result.setServerTime(serverTime);
        result.setStatus(MarketingSeckillHomeZoneStatusEnum.EMPTY);
        return result;
    }
}
