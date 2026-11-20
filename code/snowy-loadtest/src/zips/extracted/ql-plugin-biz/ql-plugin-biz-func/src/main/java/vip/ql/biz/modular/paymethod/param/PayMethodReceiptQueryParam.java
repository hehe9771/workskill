/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.paymethod.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 支付方式收款汇总查询参数
 */
@Getter
@Setter
public class PayMethodReceiptQueryParam {

    @Schema(description = "周期 daily/weekly/monthly/range")
    private String periodType;

    @Schema(description = "开始日期 yyyy-MM-dd")
    private String startDate;

    @Schema(description = "结束日期 yyyy-MM-dd")
    private String endDate;

    @Schema(description = "是否返回无数据的支付方式（默认 false）")
    private Boolean includeEmpty;
}
