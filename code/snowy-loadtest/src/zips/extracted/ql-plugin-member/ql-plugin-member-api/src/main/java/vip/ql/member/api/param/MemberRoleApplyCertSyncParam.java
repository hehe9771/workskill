/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.param;

import lombok.Getter;
import lombok.Setter;

/**
 * 会员角色申请CertSync入参
 */
@Getter
@Setter
public class MemberRoleApplyCertSyncParam {

    private Long userId;
    private String applyType;
    private String roleStatus;
    private String rejectReason;
    private String realName;
    private String idCardNumber;
    private String idCardImage;
    private String idCardBackImage;
    private String companyName;
    private String creditCode;
    private String licenseUrl;
}
