/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.voucher.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.member.modular.voucher.entity.MemberVoucherLog;

import java.math.BigDecimal;
import java.util.Date;

/**
 * C端抵扣券流水结果。
 */
@Getter
@Setter
public class MemberVoucherLogClientResult {

    @Schema(description = "主键")
    private Long id;
    @Schema(description = "创建时间")
    private Date createTime;
    @Schema(description = "变动金额")
    private BigDecimal amount;
    @Schema(description = "变动后抵扣券余额")
    private BigDecimal afterVoucherBalance;
    @Schema(description = "场景")
    private String scene;
    @Schema(description = "订单号")
    private String orderNo;
    @Schema(description = "备注")
    private String remark;

    public static MemberVoucherLogClientResult from(MemberVoucherLog source) {
        MemberVoucherLogClientResult result = new MemberVoucherLogClientResult();
        result.setId(source.getId());
        result.setCreateTime(source.getCreateTime());
        result.setAmount(source.getAmount());
        result.setAfterVoucherBalance(source.getAfterVoucherBalance());
        result.setScene(source.getScene());
        result.setOrderNo(source.getOrderNo());
        result.setRemark(source.getRemark());
        return result;
    }
}
