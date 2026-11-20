/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.realname.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 会员实名View
 */
@Getter
@Setter
public class MemberRealnameView {

    private Long userId;
    private Integer cid;
    private String account;
    private String name;
    private String idCardNumber;
    private String idCardNumberMasked;
    private String idCardFrontUrl;
    private String idCardBackUrl;
    private String status;
    private String statusLabel;
    private String rejectReason;
    private Date submitTime;
    private Date auditTime;
}
