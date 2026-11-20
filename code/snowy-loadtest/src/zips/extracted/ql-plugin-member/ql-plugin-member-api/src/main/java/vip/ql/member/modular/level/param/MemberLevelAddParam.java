/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.level.param;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 会员等级新增参数
 */
@Getter
@Setter
public class MemberLevelAddParam {

    @NotBlank(message = "等级编码不能为空")
    private String levelCode;

    @NotBlank(message = "等级名称不能为空")
    private String levelName;

    private String levelImage;

    @NotNull(message = "等级序号不能为空")
    private Integer levelWeight;

    @DecimalMin(value = "0", message = "招商业绩不能小于0")
    private BigDecimal investmentPerformance;

    @DecimalMin(value = "0", message = "商城业绩不能小于0")
    private BigDecimal mallPerformance;

    @DecimalMin(value = "0", message = "复购金额不能小于0")
    private BigDecimal repurchaseAmount;

    @NotNull(message = "折扣不能为空")
    @DecimalMin(value = "0.01", message = "折扣必须大于0")
    @DecimalMax(value = "100", message = "折扣不能大于100")
    private BigDecimal discountRate;

    private String status;

    private Integer sortCode;

    private String remark;
}
