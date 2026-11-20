/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.enterprise.result;

import lombok.Getter;
import lombok.Setter;

/**
 * 会员企业View
 */
@Getter
@Setter
public class MemberEnterpriseView {

    private Long userId;
    private Integer cid;
    private String account;
    private String name;
    private String companyName;
    private String creditCode;
    private String licenseUrl;
    private String status;
    private String statusLabel;
    private String rejectReason;
    private String submitTime;
    private String auditTime;
}
