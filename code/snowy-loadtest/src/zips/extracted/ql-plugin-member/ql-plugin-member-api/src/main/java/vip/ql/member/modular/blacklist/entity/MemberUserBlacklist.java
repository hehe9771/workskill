/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.blacklist.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 会员黑名单实体
 */
@Getter
@Setter
@TableName("member_user_blacklist")
public class MemberUserBlacklist extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "C端用户ID")
    private Long userId;

    @Schema(description = "是否能支付 Y/N")
    private String canPay;

    @Schema(description = "是否能积分兑换 Y/N")
    private String canPointsExchange;

    @Schema(description = "是否禁用登录 Y/N")
    private String disabled;

    @Schema(description = "是否能提现 Y/N")
    private String canWithdraw;

    @Schema(description = "是否能转赠 Y/N")
    private String canTransfer;

    @Schema(description = "原因分类")
    private String reasonCategory;

    @Schema(description = "添加原因")
    private String reason;

    @Schema(description = "期限")
    private String duration;

    @Schema(description = "操作人")
    private String operatorName;

    @Schema(description = "用户名称")
    @TableField(exist = false)
    private String userName;

    @Schema(description = "用户编号（展示用，来自 client_user.cid）")
    @TableField(exist = false)
    private Integer cid;

    @Schema(description = "角色类型")
    @TableField(exist = false)
    private String roleType;
}
