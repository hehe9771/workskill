/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.param;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class MemberClientUserExtParam {
    private Long userId;
    private String realnameStatus;
    private String realnameRejectReason;
    private String idCardFrontUrl;
    private String idCardBackUrl;
    private Date realnameSubmitTime;
    private Date realnameAuditTime;
    private String realnameAuditUser;
    private String payeeAccountsJson;
    private String enterpriseJson;
    private String contractsJson;
}
