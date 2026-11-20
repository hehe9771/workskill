/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.points.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 会员积分流水
 */
@Getter
@Setter
@TableName("member_points_log")
public class MemberPointsLog extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "场景")
    private String scene;

    @Schema(description = "变动积分")
    private Integer pointsChange;

    @Schema(description = "变动后积分")
    private Integer afterPoints;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "支付方式 PAY_METHOD")
    private String payMethod;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "业务幂等键")
    private String bizId;

    @Schema(description = "用户编号（cid）")
    @TableField(exist = false)
    private Integer cid;

    @Schema(description = "账号")
    @TableField(exist = false)
    private String account;

    @Schema(description = "昵称")
    @TableField(exist = false)
    private String userName;
}
