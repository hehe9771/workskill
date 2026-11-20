/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.rechargefund.result;

import cn.hutool.core.util.StrUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.member.modular.rechargefund.entity.MemberRechargeFundLog;

import java.math.BigDecimal;
import java.util.Date;

/**
 * C端充值金流水
 */
@Getter
@Setter
public class MemberRechargeFundRecordResult {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "变动金额，入账为正、支出为负")
    private BigDecimal amount;

    @Schema(description = "变动后充值金")
    private BigDecimal afterRechargeCredit;

    @Schema(description = "场景")
    private String scene;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "互转对方用户编码")
    private String counterpartyCode;

    public static MemberRechargeFundRecordResult from(MemberRechargeFundLog source) {
        MemberRechargeFundRecordResult result = new MemberRechargeFundRecordResult();
        result.setId(source.getId());
        result.setCreateTime(source.getCreateTime());
        result.setAmount(source.getAmount());
        result.setAfterRechargeCredit(source.getAfterRechargeCredit());
        result.setScene(source.getScene());
        result.setOrderNo(source.getOrderNo());
        result.setRemark(StrUtil.blankToDefault(source.getRemark(), source.getDescription()));
        return result;
    }
}
