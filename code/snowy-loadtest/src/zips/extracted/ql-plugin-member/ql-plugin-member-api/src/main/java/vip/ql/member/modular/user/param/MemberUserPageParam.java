/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 会员用户分页查询参数
 */
@Getter
@Setter
public class MemberUserPageParam {

    @Schema(description = "当前页码")
    private Integer current;

    @Schema(description = "每页条数")
    private Integer size;

    @Schema(description = "排序字段")
    private String sortField;

    @Schema(description = "排序方式")
    private String sortOrder;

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

    @Schema(description = "团队祖先用户内部ID。传入后只查其伞下")
    private Long teamAncestorUserId;

    @Schema(description = "团队关系 DIRECT直推 INDIRECT间推，空为全部伞下")
    private String teamRelation;

    @Schema(description = "是否购买拓客套餐 Y/N，空为不限")
    private String acquisitionPackage;
}
