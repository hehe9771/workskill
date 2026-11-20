/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.address.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.member.modular.address.entity.MemberUserAddress;

import java.math.BigDecimal;

/**
 * C端收货地址结果。
 */
@Getter
@Setter
public class MemberUserAddressClientResult {

    @Schema(description = "主键")
    private Long id;
    @Schema(description = "上楼方式 ELEVATOR电梯/STAIRS楼梯，空为历史未填写")
    private String accessType;

    @Schema(description = "楼梯配送所在楼层，从1开始")
    private Integer floorNo;

    @Schema(description = "收货人")
    private String receiverName;
    @Schema(description = "手机号")
    private String receiverPhone;
    @Schema(description = "省ID")
    private Long provinceId;
    @Schema(description = "市ID")
    private Long cityId;
    @Schema(description = "区ID")
    private Long districtId;
    @Schema(description = "省")
    private String province;
    @Schema(description = "市")
    private String city;
    @Schema(description = "区")
    private String district;
    @Schema(description = "详细地址")
    private String detailAddress;
    @Schema(description = "纬度，GCJ-02")
    private BigDecimal latitude;
    @Schema(description = "经度，GCJ-02")
    private BigDecimal longitude;
    @Schema(description = "是否默认，Y/N")
    private String isDefault;

    public static MemberUserAddressClientResult from(MemberUserAddress source) {
        MemberUserAddressClientResult result = new MemberUserAddressClientResult();
        result.setId(source.getId());
        result.setAccessType(source.getAccessType());
        result.setFloorNo(source.getFloorNo());
        result.setReceiverName(source.getReceiverName());
        result.setReceiverPhone(source.getReceiverPhone());
        result.setProvinceId(source.getProvinceId());
        result.setCityId(source.getCityId());
        result.setDistrictId(source.getDistrictId());
        result.setProvince(source.getProvince());
        result.setCity(source.getCity());
        result.setDistrict(source.getDistrict());
        result.setDetailAddress(source.getDetailAddress());
        result.setLatitude(source.getLatitude());
        result.setLongitude(source.getLongitude());
        result.setIsDefault(source.getIsDefault());
        return result;
    }
}
