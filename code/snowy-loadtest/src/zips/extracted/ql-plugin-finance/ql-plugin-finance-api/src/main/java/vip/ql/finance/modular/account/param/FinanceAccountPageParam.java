/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.account.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 财务账户分页参数
 */
@Getter
@Setter
public class FinanceAccountPageParam {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "姓名关键字")
    private String userName;

    @Schema(description = "身份标签")
    private String identityTag;

    @Schema(description = "省份")
    private String regionProvince;

    @Schema(description = "城市")
    private String regionCity;

    @Schema(description = "区县")
    private String regionDistrict;

    @Schema(description = "创建开始时间")
    private String createTimeStart;

    @Schema(description = "创建结束时间")
    private String createTimeEnd;
}
