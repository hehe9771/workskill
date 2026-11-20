/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.points.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.member.modular.points.entity.MemberPointsLog;

import java.util.Date;

/**
 * C端积分流水结果。
 */
@Getter
@Setter
public class MemberPointsLogClientResult {

    @Schema(description = "主键")
    private Long id;
    @Schema(description = "创建时间")
    private Date createTime;
    @Schema(description = "场景")
    private String scene;
    @Schema(description = "变动积分")
    private Integer pointsChange;
    @Schema(description = "变动后积分")
    private Integer afterPoints;
    @Schema(description = "描述")
    private String description;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "订单号")
    private String orderNo;

    public static MemberPointsLogClientResult from(MemberPointsLog source) {
        MemberPointsLogClientResult result = new MemberPointsLogClientResult();
        result.setId(source.getId());
        result.setCreateTime(source.getCreateTime());
        result.setScene(source.getScene());
        result.setPointsChange(source.getPointsChange());
        result.setAfterPoints(source.getAfterPoints());
        result.setDescription(source.getDescription());
        result.setRemark(source.getRemark());
        result.setOrderNo(source.getOrderNo());
        return result;
    }
}
