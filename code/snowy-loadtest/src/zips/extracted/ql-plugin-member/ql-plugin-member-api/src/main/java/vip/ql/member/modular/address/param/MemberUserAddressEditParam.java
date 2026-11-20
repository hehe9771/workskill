/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.address.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

/**
 * 会员收货地址编辑参数
 */
@Getter
@Setter
public class MemberUserAddressEditParam {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "id不能为空")
    private Long id;

    @Schema(description = "上楼方式 ELEVATOR电梯/STAIRS楼梯，空为历史未填写")
    private String accessType;

    @Schema(description = "楼梯配送所在楼层，从1开始")
    private Integer floorNo;

    @Schema(description = "收货人")
    @NotBlank(message = "receiverName不能为空")
    @Size(max = 50, message = "receiverName最多50个字符")
    private String receiverName;

    @Schema(description = "手机号")
    @NotBlank(message = "receiverPhone不能为空")
    @Pattern(regexp = "^1\\d{10}$", message = "receiverPhone格式错误")
    private String receiverPhone;

    @Schema(description = "省ID")
    @NotNull(message = "provinceId不能为空")
    private Long provinceId;

    @Schema(description = "市ID")
    @NotNull(message = "cityId不能为空")
    private Long cityId;

    @Schema(description = "区ID")
    @NotNull(message = "districtId不能为空")
    private Long districtId;

    @Schema(description = "省名称")
    @Size(max = 50, message = "province最多50个字符")
    private String province;

    @Schema(description = "市名称")
    @Size(max = 50, message = "city最多50个字符")
    private String city;

    @Schema(description = "区名称")
    @Size(max = 50, message = "district最多50个字符")
    private String district;

    @Schema(description = "详细地址")
    @NotBlank(message = "detailAddress不能为空")
    @Size(max = 200, message = "detailAddress最多200个字符")
    private String detailAddress;

    @Schema(description = "默认 Y/N")
    @NotBlank(message = "isDefault不能为空")
    @Pattern(regexp = "^[YNyn]$", message = "isDefault仅支持Y或N")
    private String isDefault;

    @Schema(description = "经度，GCJ-02")
    @DecimalMin(value = "-180", message = "longitude超出范围")
    @DecimalMax(value = "180", message = "longitude超出范围")
    @Digits(integer = 3, fraction = 6, message = "longitude最多6位小数")
    private BigDecimal longitude;

    @Schema(description = "纬度，GCJ-02")
    @DecimalMin(value = "-90", message = "latitude超出范围")
    @DecimalMax(value = "90", message = "latitude超出范围")
    @Digits(integer = 2, fraction = 6, message = "latitude最多6位小数")
    private BigDecimal latitude;
}
