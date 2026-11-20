/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.mallmessage.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.util.Date;
import java.util.List;

/**
 * 商城消息
 */
@Getter
@Setter
@TableName("biz_mall_message")
public class BizMallMessage extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户id")
    private String tenantId;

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

    @Schema(description = "弹窗停止时间，到期后不再弹窗，消息仍保留")
    private Date popupExpireTime;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "投放对象")
    private Integer targetType;

    @Schema(description = "首页推送参数")
    private String docParam;

    @Schema(description = "接收人数")
    private Integer receiverCount;

    @TableField(exist = false)
    @Schema(description = "已读人数")
    private Integer readCount;

    @TableField(exist = false)
    @Schema(description = "当前用户是否已读")
    private Boolean read;

    @TableField(exist = false)
    @Schema(description = "投放值")
    private List<String> targetIds;
}
