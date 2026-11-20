/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 会员余额流水
 */
@Getter
@Setter
@TableName("member_balance_log")
public class MemberBalanceLog extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "场景")
    private String scene;

    @Schema(description = "变动金额")
    private BigDecimal amount;

    @Schema(description = "变动前余额")
    @TableField(exist = false)
    private BigDecimal beforeBalance;

    @Schema(description = "变动后余额")
    private BigDecimal afterBalance;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "业务幂等键")
    private String bizId;

    @Schema(description = "签到包ID")
    private Long signPackageId;

    @Schema(description = "账号")
    @TableField(exist = false)
    private String account;

    @Schema(description = "用户编号")
    @TableField(exist = false)
    private Integer cid;

    @Schema(description = "昵称")
    @TableField(exist = false)
    private String userName;

    @Schema(description = "用户身份")
    @TableField(exist = false)
    private String identityTagName;
}
