/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.member.modular.balance.entity.MemberBalanceLog;

import java.math.BigDecimal;
import java.util.Date;

/**
 * C端余额流水结果。
 */
@Getter
@Setter
public class MemberBalanceLogClientResult {

    @Schema(description = "主键")
    private Long id;
    @Schema(description = "创建时间")
    private Date createTime;
    @Schema(description = "场景")
    private String scene;
    @Schema(description = "变动金额")
    private BigDecimal amount;
    @Schema(description = "变动后余额")
    private BigDecimal afterBalance;
    @Schema(description = "描述")
    private String description;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "订单号")
    private String orderNo;

    public static MemberBalanceLogClientResult from(MemberBalanceLog source) {
        MemberBalanceLogClientResult result = new MemberBalanceLogClientResult();
        result.setId(source.getId());
        result.setCreateTime(source.getCreateTime());
        result.setScene(source.getScene());
        result.setAmount(source.getAmount());
        result.setAfterBalance(source.getAfterBalance());
        result.setDescription(source.getDescription());
        result.setRemark(source.getRemark());
        result.setOrderNo(source.getOrderNo());
        return result;
    }
}
