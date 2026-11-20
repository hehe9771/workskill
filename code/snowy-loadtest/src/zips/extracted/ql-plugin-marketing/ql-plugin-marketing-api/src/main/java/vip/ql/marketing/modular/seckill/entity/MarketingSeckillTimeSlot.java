/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 秒杀时间段实体
 **/
@Getter
@Setter
@TableName("marketing_seckill_time_slot")
public class MarketingSeckillTimeSlot extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "场次名称")
    private String slotName;

    @Schema(description = "展示图")
    private String slotImage;

    @Schema(description = "描述")
    private String slotDesc;

    @Schema(description = "开始时间 HH:mm:ss")
    private String startTime;

    @Schema(description = "结束时间 HH:mm:ss")
    private String endTime;

    @Schema(description = "状态 ENABLED/DISABLED")
    private String status;

    @Schema(description = "排序")
    private Integer sortCode;

    @TableField(exist = false)
    @Schema(description = "时段状态 进行中/未开始/已结束")
    private String slotStatus;
}
