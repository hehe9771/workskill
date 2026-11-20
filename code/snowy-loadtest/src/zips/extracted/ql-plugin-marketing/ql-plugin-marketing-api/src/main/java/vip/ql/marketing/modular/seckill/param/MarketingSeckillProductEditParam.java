/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 秒杀商品编辑参数
 **/
@Getter
@Setter
public class MarketingSeckillProductEditParam extends MarketingSeckillProductAddParam {

    @NotNull(message = "id不能为空")
    private Long id;
}
