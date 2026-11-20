/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.mallmessage.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.util.Date;

/**
 * 商城消息已读
 */
@Getter
@Setter
@TableName("biz_mall_message_read")
public class BizMallMessageRead extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户id")
    private String tenantId;

    @Schema(description = "消息ID")
    private Long messageId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "阅读时间")
    private Date readTime;
}
