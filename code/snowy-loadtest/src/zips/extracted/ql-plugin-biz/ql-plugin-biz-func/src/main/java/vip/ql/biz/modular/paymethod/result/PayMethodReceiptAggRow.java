/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.paymethod.result;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 支付方式聚合行（Mapper 查询结果）
 */
@Getter
@Setter
public class PayMethodReceiptAggRow {

    private String code;

    private BigDecimal amount;

    private Long count;
}
