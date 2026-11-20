/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.connector.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConnectorRetryParam {

    @Schema(description = "单条记录，空则按到期批量重试")
    private Long id;

    @Schema(description = "批量条数，默认20")
    private Integer limit;
}
