/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.mallmessage.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * 商城消息草稿与发布参数
 */
@Getter
@Setter
public class BizMallMessageSaveParam {

    @Schema(description = "主键，编辑时传入")
    private Long id;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "摘要")
    private String summary;

    @Schema(description = "正文")
    private String content;

    @Schema(description = "消息类型")
    private String messageType;

    @Schema(description = "优先级")
    private Integer priority;

    @Schema(description = "跳转类型")
    private String jumpType;

    @Schema(description = "跳转地址")
    private String jumpUrl;

    @Schema(description = "发送方式")
    private String sendMode;

    @Schema(description = "发送时间")
    private Date sendTime;

    @Schema(description = "失效时间")
    private Date expireTime;

    @Schema(description = "弹窗停止时间")
    private Date popupExpireTime;

    @Schema(description = "投放对象")
    private Integer targetType;

    @Schema(description = "投放值")
    private List<String> targetIds;

    @Schema(description = "首页显示方式")
    private Integer homePushDisplayType;

    @Schema(description = "首页推送方式")
    private Integer homePushMode;
}
