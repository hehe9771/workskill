/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * 培训会议添加参数
 **/
@Getter
@Setter
public class ShopMeetingAddParam {

    @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "标题不能为空")
    @Size(max = 128, message = "标题最长128字")
    private String title;

    @Schema(description = "介绍图", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "介绍图不能为空")
    @Size(max = 512, message = "介绍图地址最长512字")
    private String coverUrl;

    @Schema(description = "会议开始", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "会议开始时间不能为空")
    private Date startTime;

    @Schema(description = "会议结束", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "会议结束时间不能为空")
    private Date endTime;

    @Schema(description = "地点", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "地点不能为空")
    @Size(max = 255, message = "地点最长255字")
    private String location;

    @Schema(description = "富文本介绍")
    private String content;

    @Schema(description = "是否必须选套餐 Y/N", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "是否必须选套餐不能为空")
    private String productRequired;

    @Schema(description = "人数上限，空表示不限制")
    private Integer capacity;

    @Schema(description = "报名区间开始")
    private Date signupStart;

    @Schema(description = "报名区间结束")
    private Date signupEnd;

    @Schema(description = "绑定规格")
    @Valid
    private List<ShopMeetingProductItemParam> productList;
}
