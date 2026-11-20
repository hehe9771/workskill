/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.audit.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.math.BigDecimal;

/**
 * 财务审计日志视图
 */
@Getter
@Setter
public class FinanceAuditView {

    @Schema(description = "主键")
    private String id;

    @Schema(description = "操作时间")
    private Date opTime;

    @Schema(description = "操作类型")
    private String opType;

    @Schema(description = "操作人")
    private String opUser;

    @Schema(description = "操作对象")
    private String target;

    @Schema(description = "操作详情")
    private String detail;

    @Schema(description = "请求地址")
    private String reqUrl;

    @Schema(description = "IP地址")
    private String opIp;

    @Schema(description = "执行状态")
    private String exeStatus;

    @Schema(description = "执行消息")
    private String exeMessage;

    @Schema(description = "涉及金额")
    private BigDecimal amount;
}
