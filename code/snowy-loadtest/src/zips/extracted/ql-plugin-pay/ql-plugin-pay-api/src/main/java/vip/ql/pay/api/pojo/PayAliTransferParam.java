/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.api.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 支付宝单笔转账到登录号
 */
@Getter
@Setter
public class PayAliTransferParam {

    @Schema(description = "商家侧唯一订单号")
    private String outBizNo;

    @Schema(description = "转账金额，单位元")
    private String transAmount;

    @Schema(description = "收款支付宝登录号")
    private String payeeAccount;

    @Schema(description = "收款人真实姓名")
    private String payeeName;

    @Schema(description = "账单标题")
    private String orderTitle;

    @Schema(description = "业务备注")
    private String remark;
}
