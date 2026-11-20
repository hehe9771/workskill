/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.address.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 会员收货地址操作记录
 */
@Getter
@Setter
@TableName("member_user_address_log")
public class MemberUserAddressLog extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "C端用户ID")
    private Long userId;

    @Schema(description = "收货地址ID")
    private Long addressId;

    @Schema(description = "操作类型 ADD/EDIT/DELETE")
    private String actionType;

    @Schema(description = "操作描述")
    private String actionDesc;

    @Schema(description = "变更内容")
    private String remark;

    @Schema(description = "操作人ID")
    private String operatorId;

    @Schema(description = "操作人名称")
    private String operatorName;

    @Schema(description = "ADMIN后台/CLIENT会员")
    private String opSource;
}
