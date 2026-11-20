/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.result;

import lombok.Getter;
import lombok.Setter;

/**
 * 客服会员资料快照。
 */
@Getter
@Setter
public class MemberCsSnapshotResult {

    private Long userId;
    /** 用户编号 CID */
    private Integer cid;
    private String account;
    private String nickname;
    private String avatar;
    private String phone;
    /** 身份标签 */
    private String identityTag;
    private String identityTagName;
    /** 主角色编码 */
    private String beneficiaryCode;
    /** 角色 JSON，结构同会员列表 roleCodesJson */
    private String roleCodesJson;
}
