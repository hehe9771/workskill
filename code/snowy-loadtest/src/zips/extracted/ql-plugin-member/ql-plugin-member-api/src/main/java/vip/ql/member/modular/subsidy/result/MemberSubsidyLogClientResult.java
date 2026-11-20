/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.subsidy.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.member.modular.subsidy.entity.MemberSubsidyLog;

import java.math.BigDecimal;
import java.util.Date;

/**
 * C端补贴券流水结果
 */
@Getter
@Setter
public class MemberSubsidyLogClientResult {

    @Schema(description = "主键")
    private Long id;
    @Schema(description = "创建时间")
    private Date createTime;
    @Schema(description = "变动金额")
    private BigDecimal amount;
    @Schema(description = "变动后补贴券余额")
    private BigDecimal afterSubsidyBalance;
    @Schema(description = "场景")
    private String scene;
    @Schema(description = "订单号")
    private String orderNo;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "描述")
    private String description;

    public static MemberSubsidyLogClientResult from(MemberSubsidyLog source) {
        MemberSubsidyLogClientResult result = new MemberSubsidyLogClientResult();
        result.setId(source.getId());
        result.setCreateTime(source.getCreateTime());
        result.setAmount(source.getAmount());
        result.setAfterSubsidyBalance(source.getAfterSubsidyBalance());
        result.setScene(source.getScene());
        result.setOrderNo(source.getOrderNo());
        result.setRemark(source.getRemark());
        result.setDescription(source.getDescription());
        return result;
    }
}
