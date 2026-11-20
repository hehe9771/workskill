/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.roleaccount.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 财务角色Account分页查询参数
 */
@Getter
@Setter
public class FinanceRoleAccountPageParam {

    @Schema(description = "当前页")
    private Integer current;

    @Schema(description = "每页条数")
    private Integer size;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "角色ID")
    private Long roleId;

    @Schema(description = "角色编码")
    private String beneficiaryCode;
}

