/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.result;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class MemberAddressSnapshot {
    private Long id;
    private Long userId;
    private String accessType;
    private Integer floorNo;
    private String receiverName;
    private String receiverPhone;
    private Long provinceId;
    private Long cityId;
    private Long districtId;
    private String province;
    private String city;
    private String district;
    private String detailAddress;
    private String isDefault;
    /** 纬度，GCJ-02 */
    private BigDecimal latitude;
    /** 经度，GCJ-02 */
    private BigDecimal longitude;
}
