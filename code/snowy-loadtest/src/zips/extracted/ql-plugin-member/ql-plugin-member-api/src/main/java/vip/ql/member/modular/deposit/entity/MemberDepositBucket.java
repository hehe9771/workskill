/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.deposit.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 会员押金桶
 */
@Getter
@Setter
@TableName("member_deposit_bucket")
public class MemberDepositBucket extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "押金商品ID")
    private Long productId;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "持有桶数")
    private Integer bucketCount;

    @Schema(description = "状态 NORMAL/FROZEN")
    private String status;
}
