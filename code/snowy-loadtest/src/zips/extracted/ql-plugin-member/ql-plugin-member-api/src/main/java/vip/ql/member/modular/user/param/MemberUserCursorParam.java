/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

/**
 * 会员列表游标分页参数。
 */
@Getter
@Setter
public class MemberUserCursorParam {

    @Min(1)
    @Max(50)
    @Schema(description = "每页条数，默认20，最大50")
    private Integer size;

    @Schema(description = "上页返回的不透明游标；首页不传")
    private String cursor;

    @Schema(description = "用户编码，按用户编号匹配，未命中再按内部ID")
    private String userId;

    @Schema(description = "关键字")
    private String searchKey;

    @Schema(description = "昵称")
    private String name;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "手机号匹配 EXACT/LIKE")
    private String phoneMatchType;

    @Schema(description = "会员特殊身份（历史，现存角色编码）")
    private String specialIdentity;

    @Schema(description = "身份标签")
    private String identityTag;

    @Schema(description = "角色编码筛选")
    private String beneficiaryCode;

    @Schema(description = "注册开始时间")
    private String startCreateTime;

    @Schema(description = "注册结束时间")
    private String endCreateTime;

    @Schema(description = "推荐人编码（筛选其直接推广的下级会员）")
    private String referrerUserId;

    public MemberUserPageParam toPageParam() {
        MemberUserPageParam pageParam = new MemberUserPageParam();
        pageParam.setUserId(userId);
        pageParam.setSearchKey(searchKey);
        pageParam.setName(name);
        pageParam.setPhone(phone);
        pageParam.setPhoneMatchType(phoneMatchType);
        pageParam.setSpecialIdentity(specialIdentity);
        pageParam.setIdentityTag(identityTag);
        pageParam.setBeneficiaryCode(beneficiaryCode);
        pageParam.setStartCreateTime(startCreateTime);
        pageParam.setEndCreateTime(endCreateTime);
        pageParam.setReferrerUserId(referrerUserId);
        return pageParam;
    }
}
