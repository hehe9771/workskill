/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillTimeSlot;

/**
 * 营销秒杀时间场次C端出参
 */
@Getter
@Setter
@Schema(description = "C端秒杀场次公开信息")
public class MarketingSeckillTimeSlotClientResult {

    private Long id;
    private String slotName;
    private String slotImage;
    private String slotDesc;
    private String startTime;
    private String endTime;
    private String slotStatus;

    public static MarketingSeckillTimeSlotClientResult from(MarketingSeckillTimeSlot source) {
        MarketingSeckillTimeSlotClientResult result = new MarketingSeckillTimeSlotClientResult();
        result.setId(source.getId());
        result.setSlotName(source.getSlotName());
        result.setSlotImage(source.getSlotImage());
        result.setSlotDesc(source.getSlotDesc());
        result.setStartTime(source.getStartTime());
        result.setEndTime(source.getEndTime());
        result.setSlotStatus(source.getSlotStatus());
        return result;
    }
}
