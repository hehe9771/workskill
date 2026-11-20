/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.address.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 会员收货地址实体
 */
@Getter
@Setter
@TableName("member_user_address")
public class MemberUserAddress extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "C端用户ID")
    private Long userId;

    @Schema(description = "用户编号（展示用，来自 client_user.cid）")
    @TableField(exist = false)
    private Integer cid;

    @Schema(description = "上楼方式 ELEVATOR电梯/STAIRS楼梯，空为历史未填写")
    private String accessType;

    @Schema(description = "楼梯配送所在楼层，从1开始")
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Integer floorNo;

    @Schema(description = "收货人")
    private String receiverName;

    @Schema(description = "手机号")
    private String receiverPhone;

    @Schema(description = "省")
    private Long provinceId;

    @Schema(description = "市")
    private Long cityId;

    @Schema(description = "区")
    private Long districtId;

    @Schema(description = "省名称")
    private String province;

    @Schema(description = "市名称")
    private String city;

    @Schema(description = "区名称")
    private String district;

    @Schema(description = "详细地址")
    private String detailAddress;

    @Schema(description = "纬度，GCJ-02")
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private BigDecimal latitude;

    @Schema(description = "经度，GCJ-02")
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private BigDecimal longitude;

    @Schema(description = "默认 Y/N")
    private String isDefault;
}
