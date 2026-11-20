/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * 培训会议编辑参数
 **/
@Getter
@Setter
public class ShopMeetingEditParam {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "id不能为空")
    private Long id;

    @Schema(description = "标题")
    @Size(max = 128, message = "标题最长128字")
    private String title;

    @Schema(description = "介绍图")
    @Size(max = 512, message = "介绍图地址最长512字")
    private String coverUrl;

    @Schema(description = "会议开始")
    private Date startTime;

    @Schema(description = "会议结束")
    private Date endTime;

    @Schema(description = "地点")
    @Size(max = 255, message = "地点最长255字")
    private String location;

    @Schema(description = "富文本介绍")
    private String content;

    @Schema(description = "是否必须选套餐 Y/N")
    private String productRequired;

    @Schema(description = "人数上限，空表示不限制")
    private Integer capacity;

    @Schema(description = "报名区间开始")
    private Date signupStart;

    @Schema(description = "报名区间结束")
    private Date signupEnd;

    @Schema(description = "ON上架/OFF下架。只传 id 和 status 时仅改上下架，不改占座")
    private String status;

    @Schema(description = "绑定规格。不传则保持原绑定，空数组表示清空")
    @Valid
    private List<ShopMeetingProductItemParam> productList;
}
