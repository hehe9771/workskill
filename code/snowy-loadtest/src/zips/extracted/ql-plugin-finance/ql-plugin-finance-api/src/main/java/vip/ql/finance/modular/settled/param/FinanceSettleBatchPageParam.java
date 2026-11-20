/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.settled.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 结算批次分页参数
 */
@Getter
@Setter
public class FinanceSettleBatchPageParam {

    @Schema(description = "当前页码")
    private Integer current;

    @Schema(description = "每页条数")
    private Integer size;

    @Schema(description = "结算日期起")
    private Date settleDateStart;

    @Schema(description = "结算日期止")
    private Date settleDateEnd;
}
