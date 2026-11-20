/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.connector.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConnectorRetryResult {

    @Schema(description = "扫描条数")
    private int scannedCount;

    @Schema(description = "成功条数")
    private int successCount;

    @Schema(description = "失败条数")
    private int failedCount;
}
