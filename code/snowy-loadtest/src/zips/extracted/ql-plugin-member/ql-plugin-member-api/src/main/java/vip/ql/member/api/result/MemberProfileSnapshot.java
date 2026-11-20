/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.result;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class MemberProfileSnapshot {
    private Long userId;
    private Integer cid;
    private String name;
    private Date createTime;
    private String identityTag;
    private String benefitLevel;
    private String roleCodesJson;
    private Long boundServiceProviderId;
    private Long parentUserId;
    private String commissionCalcEnabled;
    private String specialIdentity;
    private String province;
    private String city;
    private String district;
}
