/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.level.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 会员等级
 */
@Getter
@Setter
@TableName("member_level")
@Schema(description = "会员等级")
public class MemberLevel extends CommonEntity {

    @TableId
    private Long id;

    private String tenantId;

    @Schema(description = "稳定等级编码，如V1")
    private String levelCode;

    @Schema(description = "等级名称")
    private String levelName;

    @Schema(description = "等级图片")
    private String levelImage;

    @Schema(description = "等级序号，越大等级越高")
    private Integer levelWeight;

    @Schema(description = "招商业绩达成金额")
    private BigDecimal investmentPerformance;

    @Schema(description = "商城业绩达成金额")
    private BigDecimal mallPerformance;

    @Schema(description = "复购达成金额")
    private BigDecimal repurchaseAmount;

    @Schema(description = "会员折扣百分比，100为不打折，95为95折")
    private BigDecimal discountRate;

    @Schema(description = "是否启用 ENABLE/DISABLE")
    private String status;

    @Schema(description = "排序码")
    private Integer sortCode;

    private String remark;
}
