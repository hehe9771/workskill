/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.clientmethod.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * C端支付方式管理矩阵。
 */
@Getter
@Setter
public class PayClientMethodMatrixResult {

    private List<Row> rows;
    private List<Column> columns;
    private List<Cell> cells;

    @Getter
    @Setter
    public static class Row {
        @Schema(description = "支付方式编码")
        private String value;
        @Schema(description = "支付方式名称")
        private String label;
        @Schema(description = "支付方式分组")
        private String group;
        @Schema(description = "是否允许配置")
        private Boolean configurable;
    }

    @Getter
    @Setter
    public static class Column {
        @Schema(description = "支付场景编码")
        private String value;
        @Schema(description = "支付场景名称")
        private String label;
    }

    @Getter
    @Setter
    public static class Cell {
        private String payMethod;
        private String payScene;
        private Boolean enabled;
    }
}
