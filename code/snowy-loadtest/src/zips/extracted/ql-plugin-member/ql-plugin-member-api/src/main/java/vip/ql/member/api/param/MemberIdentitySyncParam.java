/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.param;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MemberIdentitySyncParam {
    private Long userId;
    private String roleCodesJson;
    private String identityTag;
    private String specialIdentity;
    private String province;
    private String city;
    private String district;
    private String commissionCalcEnabled;
    private boolean clearIdentity;
}
