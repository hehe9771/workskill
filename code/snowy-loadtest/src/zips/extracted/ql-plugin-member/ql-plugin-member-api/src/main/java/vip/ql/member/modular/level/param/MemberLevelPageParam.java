/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.level.param;

import lombok.Getter;
import lombok.Setter;

/**
 * 会员等级分页查询参数
 */
@Getter
@Setter
public class MemberLevelPageParam {

    private Integer current;

    private Integer size;

    private String searchKey;

    private String status;
}
