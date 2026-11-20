/*
 * Copyright [2022] [https://www.xiaonuo.vip]
 */
/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.account.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 角色账户数量统计
 */
@Getter
@Setter
public class FinanceAccountRoleCountResult {

    @Schema(description = "身份标签")
    private String identityTag;

    @Schema(description = "账户数量")
    private Long count;
}
