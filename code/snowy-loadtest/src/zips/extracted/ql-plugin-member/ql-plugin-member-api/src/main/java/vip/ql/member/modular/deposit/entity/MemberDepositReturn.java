/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.deposit.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 会员押金退还
 */
@Getter
@Setter
@TableName("member_deposit_return")
public class MemberDepositReturn extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户编号（展示用）")
    @TableField(exist = false)
    private Integer cid;

    @Schema(description = "押金商品ID")
    private Long productId;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "退桶数量")
    private Integer returnCount;

    @Schema(description = "退桶金额")
    private BigDecimal returnAmount;

    @Schema(description = "审核状态 10待审/20通过/30拒绝")
    private String auditStatus;

    @Schema(description = "审核备注")
    private String auditRemark;

    @Schema(description = "审核时间")
    private Date auditTime;
}
